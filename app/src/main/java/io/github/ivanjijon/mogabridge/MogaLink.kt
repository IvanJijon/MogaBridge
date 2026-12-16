package io.github.ivanjijon.mogabridge

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Bluetooth discovery / bond / RFCOMM channel 1 / Mode A session.
 * Emits [MogaUiState] for the Activity (and later IME) — no Compose here.
 */
class MogaLink(
    context: Context,
    private val scope: CoroutineScope,
) {
    companion object {
        private const val TAG = "MogaBridge"
        private const val CMD_INIT = 67
        private const val CMD_POLL = 65
        private const val CMD_LISTEN = 68
        private const val PREFS_NAME = "mogabridge"
        private const val PREF_MOGA_MAC = "moga_mac"
        private const val MAX_CONSECUTIVE_FAILURES = 6
        private const val BACKOFF_BASE_MS = 2_000L
        private const val BACKOFF_CAP_MS = 4_000L
        private const val MOGA_OUI = "00:1E:B5"
    }

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val bluetoothAdapter: BluetoothAdapter? =
        (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter

    private val _ui = MutableStateFlow(MogaUiState())
    val uiState: StateFlow<MogaUiState> = _ui.asStateFlow()

    private var mogaFound = false
    private var pendingDevice: BluetoothDevice? = null
    private var mogaSocket: BluetoothSocket? = null
    private var consecutiveFailures = 0
    private var linkStopped = false
    private var retryEpoch = 0
    private var receiverRegistered = false

    private val discoveryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    @Suppress("DEPRECATION")
                    val device: BluetoothDevice =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(
                                BluetoothDevice.EXTRA_DEVICE,
                                BluetoothDevice::class.java
                            )
                        } else {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        } ?: return

                    val mac = device.address
                    Log.i(TAG, "Found device: $mac")
                    val saved = savedMogaMac()
                    val isSavedMoga = saved != null && mac.equals(saved, ignoreCase = true)
                    val isMogaOui = mac.startsWith(MOGA_OUI, ignoreCase = true)
                    if (isSavedMoga || isMogaOui) {
                        Log.i(
                            TAG,
                            "MOGA Pocket found: $mac savedMatch=$isSavedMoga — cancelling discovery"
                        )
                        mogaFound = true
                        pendingDevice = device
                        saveMogaMac(mac)
                        setStatus("MOGA Pocket found — stopping scan…", LinkPhase.Connecting)
                        bluetoothAdapter?.cancelDiscovery()
                    }
                }

                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    val device = pendingDevice
                    if (device != null) {
                        Log.i(
                            TAG,
                            "Discovery stopped, device: ${device.address} bondState=${device.bondState}"
                        )
                        if (device.bondState == BluetoothDevice.BOND_BONDED) {
                            pendingDevice = null
                            setStatus("MOGA Pocket found — connecting…", LinkPhase.Connecting)
                            connectToMoga(device)
                        } else {
                            setStatus("MOGA Pocket found — pairing…", LinkPhase.Pairing)
                            Log.i(TAG, "Initiating bond with ${device.address}")
                            device.createBond()
                        }
                    } else if (!mogaFound && !linkStopped) {
                        Log.i(TAG, "Scan finished, MOGA not found yet — restarting…")
                        setStatus(
                            "Looking for MOGA Pocket…\n\nIf the LED is off, press PowerA so it blinks blue.",
                            LinkPhase.Searching
                        )
                        bluetoothAdapter?.startDiscovery()
                    } else if (!mogaFound) {
                        Log.d(TAG, "Scan finished — not restarting (linkStopped)")
                    }
                }

                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    @Suppress("DEPRECATION")
                    val device: BluetoothDevice =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(
                                BluetoothDevice.EXTRA_DEVICE,
                                BluetoothDevice::class.java
                            )
                        } else {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        } ?: return

                    if (!device.address.startsWith(MOGA_OUI, ignoreCase = true)) return

                    val bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, -1)
                    Log.d(TAG, "Bond state changed: ${device.address} → $bondState")

                    when (bondState) {
                        BluetoothDevice.BOND_BONDED -> {
                            pendingDevice = null
                            saveMogaMac(device.address)
                            setStatus("Paired! Connecting…", LinkPhase.Connecting)
                            connectToMoga(device)
                        }

                        BluetoothDevice.BOND_NONE -> {
                            Log.w(TAG, "Bond state → NONE for ${device.address}")
                            pendingDevice = null
                            mogaFound = false
                            if (linkStopped) return
                            setStatus(
                                "Pairing failed.\n\nKeep the controller close and try again.\n" +
                                        "If the LED is off, press PowerA so it blinks blue.",
                                LinkPhase.Retrying
                            )
                            scope.launch { scheduleRetryOrStop("BOND_NONE") }
                        }
                    }
                }
            }
        }
    }

    fun registerReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        }
        // Android 14+ / HyperOS require an export flag for context-registered receivers
        // when targetSdk ≥ 34. NOT_EXPORTED is fine — the system still delivers BT broadcasts.
        ContextCompat.registerReceiver(
            appContext,
            discoveryReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        receiverRegistered = true
    }

    fun unregisterReceiver() {
        if (!receiverRegistered) return
        try {
            appContext.unregisterReceiver(discoveryReceiver)
        } catch (_: IllegalArgumentException) {
        }
        receiverRegistered = false
        bluetoothAdapter?.cancelDiscovery()
    }

    fun close() {
        unregisterReceiver()
        try {
            mogaSocket?.close()
        } catch (_: Exception) {
        }
        mogaSocket = null
    }

    fun start() = beginLink()

    fun reportPermissionsDenied() {
        setStatus(
            "Bluetooth permissions denied.\n\nPlease grant Bluetooth permissions and reopen the app.",
            LinkPhase.NeedsAttention
        )
    }

    fun userRequestedRetry() {
        Log.i(TAG, "RETRY user Try again — clearing fail counter")
        retryEpoch++
        consecutiveFailures = 0
        linkStopped = false
        mogaFound = false
        beginLink()
    }

    private fun setStatus(message: String, phase: LinkPhase) {
        Log.i(TAG, "STATUS: ${message.replace('\n', '|')}")
        _ui.update { it.copy(statusText = message, phase = phase) }
    }

    private fun setController(state: MogaState) {
        _ui.update { it.copy(controller = state) }
    }

    private fun savedMogaMac(): String? = prefs.getString(PREF_MOGA_MAC, null)

    private fun saveMogaMac(address: String) {
        val normalized = address.uppercase()
        if (savedMogaMac()?.uppercase() == normalized) return
        prefs.edit().putString(PREF_MOGA_MAC, normalized).apply()
        Log.i(TAG, "saved MAC $normalized (known device)")
    }

    private fun backoffMsAfterFailure(failureNumber: Int): Long {
        val shift = (failureNumber - 1).coerceAtLeast(0).coerceAtMost(16)
        return (BACKOFF_BASE_MS shl shift).coerceAtMost(BACKOFF_CAP_MS)
    }

    private fun resolveKnownMoga(): BluetoothDevice? {
        val adapter = bluetoothAdapter ?: return null
        savedMogaMac()?.let { mac ->
            return try {
                adapter.getRemoteDevice(mac)
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "invalid saved MAC $mac: ${e.message}")
                null
            }
        }
        return adapter.bondedDevices
            .firstOrNull { it.address.startsWith(MOGA_OUI, ignoreCase = true) }
            ?.also { saveMogaMac(it.address) }
    }

    private suspend fun scheduleRetryOrStop(outcome: String) {
        consecutiveFailures++
        val n = consecutiveFailures
        val epoch = retryEpoch
        if (n >= MAX_CONSECUTIVE_FAILURES) {
            linkStopped = true
            Log.w(
                TAG,
                "RETRY_STOPPED after n=$n/$MAX_CONSECUTIVE_FAILURES outcome=$outcome " +
                        "mac=${savedMogaMac()} — waiting for Try again"
            )
            withContext(Dispatchers.Main) {
                setStatus(
                    "Couldn’t connect after $MAX_CONSECUTIVE_FAILURES tries.\n\n" +
                            "1. Fresh AAA if PowerA flashes red\n" +
                            "2. If the LED is off, press PowerA (blue blink)\n" +
                            "3. Tap Try again",
                    LinkPhase.NeedsAttention
                )
            }
            return
        }

        val waitMs = backoffMsAfterFailure(n)
        Log.i(
            TAG,
            "RETRY n=$n/$MAX_CONSECUTIVE_FAILURES backoffMs=$waitMs outcome=$outcome " +
                    "mac=${savedMogaMac()}"
        )
        withContext(Dispatchers.Main) {
            setStatus(
                "Retry $n/$MAX_CONSECUTIVE_FAILURES in ${waitMs / 1000}s…",
                LinkPhase.Retrying
            )
        }
        delay(waitMs)
        if (linkStopped || epoch != retryEpoch) return
        withContext(Dispatchers.Main) { beginLink() }
    }

    private fun beginLink() {
        if (linkStopped) {
            Log.d(TAG, "beginLink skipped — linkStopped (use Try again)")
            return
        }

        registerReceiver()

        val adapter = bluetoothAdapter
        if (adapter == null) {
            setStatus("This device does not support Bluetooth.", LinkPhase.NeedsAttention)
            return
        }
        if (!adapter.isEnabled) {
            setStatus("Please enable Bluetooth and reopen the app.", LinkPhase.NeedsAttention)
            return
        }

        val known = resolveKnownMoga()
        if (known != null && known.bondState == BluetoothDevice.BOND_BONDED) {
            Log.i(TAG, "beginLink known bonded device ${known.address} — skip discovery")
            mogaFound = true
            saveMogaMac(known.address)
            setStatus(
                "Connecting to saved MOGA…",
                LinkPhase.Connecting
            )
            connectToMoga(known)
            return
        }

        if (known != null) {
            Log.i(
                TAG,
                "saved MAC ${known.address} not bonded (bondState=${known.bondState}) — discovery to pair"
            )
        } else {
            Log.d(TAG, "Starting Bluetooth discovery (no saved MAC)…")
        }
        mogaFound = false
        pendingDevice = null
        setStatus(
            "Looking for MOGA Pocket to pair…\n\nIf the LED is off, press PowerA so it blinks blue.",
            LinkPhase.Searching
        )
        adapter.startDiscovery()
    }

    private fun connectToMoga(device: BluetoothDevice) {
        if (linkStopped) {
            Log.d(TAG, "connectToMoga skipped — linkStopped")
            return
        }
        saveMogaMac(device.address)
        scope.launch(Dispatchers.IO) {
            var socket: BluetoothSocket? = null
            var silentWatchdog: Job? = null
            var rfcommConnected = false
            var receivedAnyPacket = false
            var sessionActive = false
            var sawCode100 = false
            var connectMs = -1L
            val attemptStart = System.currentTimeMillis()

            try {
                withContext(Dispatchers.Main) {
                    setStatus("Connecting to MOGA…", LinkPhase.Connecting)
                }

                bluetoothAdapter?.cancelDiscovery()

                Log.i(
                    TAG,
                    "ATTEMPT start RFCOMM_CH1 mac=${device.address} bondState=${device.bondState} " +
                            "(10=NONE 11=BONDING 12=BONDED) failsSoFar=$consecutiveFailures"
                )
                Log.d(TAG, "socket: createRfcommSocket(1) — RFCOMM channel 1, no SDP")
                val createRfcomm = device.javaClass.getMethod(
                    "createRfcommSocket",
                    Int::class.javaPrimitiveType
                )
                socket = createRfcomm.invoke(device, 1) as BluetoothSocket
                mogaSocket = socket

                val connectStart = System.currentTimeMillis()
                socket.connect()
                rfcommConnected = true
                connectMs = System.currentTimeMillis() - connectStart
                Log.i(
                    TAG,
                    "RFCOMM connected in ${connectMs}ms via RFCOMM_CH1 " +
                            "(bondState=${device.bondState})"
                )
                withContext(Dispatchers.Main) {
                    setStatus("Connected — sending init…", LinkPhase.Linking)
                }

                val out: OutputStream = socket.outputStream
                val input = socket.inputStream
                val packet = ByteArray(PacketParser.PACKET_SIZE)

                fun writeCmd(command: Int) {
                    out.write(mogaMessage(command))
                    out.flush()
                }

                writeCmd(CMD_INIT)
                writeCmd(CMD_POLL)
                Log.i(
                    TAG,
                    "session: Mode A loop armed (67+65 once, then write 68 → blocking read; no 65 nudge)"
                )

                withContext(Dispatchers.Main) {
                    setStatus("MOGA active!\n\nReading packets…", LinkPhase.Linking)
                }

                silentWatchdog = launch(Dispatchers.IO) {
                    delay(5_000)
                    if (!receivedAnyPacket) {
                        Log.w(
                            TAG,
                            "watchdog: SILENT_RFCOMM — no packets 5s after RFCOMM_CH1 connect " +
                                    "(connectMs=$connectMs) — closing"
                        )
                        try {
                            socket.close()
                        } catch (_: Exception) {
                        }
                    }
                }

                suspend fun handlePacket() {
                    val responseCode = packet[2].toInt() and 0xFF
                    if (!receivedAnyPacket || responseCode == PacketParser.CODE_STATE) {
                        Log.i(TAG, "Packet (code=$responseCode): ${packet.toHexString()}")
                    } else {
                        Log.d(TAG, "Packet (code=$responseCode): ${packet.toHexString()}")
                    }
                    val state = PacketParser.parse(packet, 0) ?: return
                    if (!receivedAnyPacket) {
                        receivedAnyPacket = true
                        silentWatchdog.cancel()
                        Log.i(TAG, "first packet via RFCOMM_CH1 (code=$responseCode)")
                    }
                    if (!sessionActive) {
                        sessionActive = true
                        consecutiveFailures = 0
                        saveMogaMac(device.address)
                        val sinceConnect = System.currentTimeMillis() - connectStart
                        Log.i(
                            TAG,
                            "OUTCOME SESSION_ACTIVE code=$responseCode connectMs=$connectMs " +
                                    "msSinceConnect=$sinceConnect bondState=${device.bondState}"
                        )
                        withContext(Dispatchers.Main) {
                            setStatus("MOGA active!\n\nPress game buttons.", LinkPhase.GameMode)
                        }
                    }
                    if (responseCode == PacketParser.CODE_STATE && !sawCode100) {
                        sawCode100 = true
                        val sinceConnect = System.currentTimeMillis() - connectStart
                        Log.i(
                            TAG,
                            "OUTCOME CODE_100 connectMs=$connectMs " +
                                    "msSinceConnect=$sinceConnect bondState=${device.bondState} " +
                                    "(idle heartbeat may follow; not required for input)"
                        )
                    }
                    withContext(Dispatchers.Main) { setController(state) }
                }

                while (isActive) {
                    writeCmd(CMD_LISTEN)
                    readMogaPacket(input, packet)
                    handlePacket()
                }
            } catch (e: Exception) {
                val elapsed = System.currentTimeMillis() - attemptStart
                val outcome = when {
                    !rfcommConnected -> "AUTH_FAIL"
                    !receivedAnyPacket -> "SILENT_RFCOMM"
                    else -> "SESSION_DROP"
                }
                Log.e(
                    TAG,
                    "OUTCOME $outcome connectMs=$connectMs elapsedMs=$elapsed " +
                            "bondState=${device.bondState} " +
                            "rfcomm=$rfcommConnected session=$sessionActive code100=$sawCode100 " +
                            "err=${e.message}"
                )
                scheduleRetryOrStop(outcome)
            } finally {
                silentWatchdog?.cancel()
                socket?.close()
                mogaSocket = null
            }
        }
    }

    private fun readMogaPacket(input: InputStream, dest: ByteArray) {
        require(dest.size >= PacketParser.PACKET_SIZE)
        var got = 0
        while (got < PacketParser.PACKET_SIZE) {
            val n = input.read(dest, got, PacketParser.PACKET_SIZE - got)
            if (n < 0) throw IOException("MOGA stream closed")
            got += n
        }
    }

    private fun mogaMessage(command: Int): ByteArray {
        val msg = byteArrayOf(0x5A, 0x05, command.toByte(), 0x01, 0x00)
        for (i in 0 until msg.size - 1) msg[4] = (msg[4].toInt() xor msg[i].toInt()).toByte()
        Log.d(TAG, "cmd$command: ${msg.toHexString()}")
        return msg
    }

    private fun ByteArray.toHexString() = joinToString(" ") { "%02X".format(it) }
}
