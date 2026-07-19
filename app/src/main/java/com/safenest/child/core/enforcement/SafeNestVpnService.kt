package com.safenest.child.core.enforcement

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import javax.inject.Inject

@AndroidEntryPoint
class SafeNestVpnService : VpnService() {

    @Inject lateinit var rulesManager: RulesManager
    @Inject lateinit var dataStore: DataStoreManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var vpnInterface: ParcelFileDescriptor? = null
    private var isRunning = false
    private var vpnThread: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.getStringExtra("action")

        val notification = androidx.core.app.NotificationCompat.Builder(this, com.safenest.child.core.SafeNestChildApp.CHANNEL_MONITORING)
            .setContentTitle("SafeNest Network Filter")
            .setContentText("SafeNest is monitoring network safety.")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
        startForeground(2002, notification)

        when (action) {
            "block_internet" -> {
                isRunning = true
                startVpn()
            }
            "allow_internet" -> {
                isRunning = false
                stopVpn()
            }
        }

        return START_STICKY
    }

    private fun startVpn() {
        try {
            val builder = Builder()
                .setSession("SafeNest Web Filter")
                .addAddress("10.0.0.2", 32)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("10.0.0.1")
                .setMtu(1500)

            vpnInterface = builder.establish()
            if (vpnInterface == null) {
                Log.e(TAG, "Failed to establish VPN interface")
                return
            }

            vpnThread = Thread({ runDnsFilter() }, "SafeNestVPN").apply {
                isDaemon = true
                start()
            }

            Log.d(TAG, "VPN started for DNS filtering")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start VPN", e)
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    private fun runDnsFilter() {
        val fd = vpnInterface ?: return
        val inputStream = FileInputStream(fd.fileDescriptor)
        val outputStream = FileOutputStream(fd.fileDescriptor)
        val packet = ByteArray(32767)

        while (isRunning && !Thread.currentThread().isInterrupted) {
            try {
                val length = inputStream.read(packet)
                if (length <= 0) continue

                val isDns = isDnsPacket(packet, length)
                if (!isDns) {
                    outputStream.write(packet, 0, length)
                    continue
                }

                val domain = extractDomainFromDnsQuery(packet, length)
                val isBlocked = domain.isNotEmpty() && rulesManager.isDomainBlocked(domain)

                if (isBlocked) {
                    val response = buildNxDomainResponse(packet, length)
                    outputStream.write(response)
                    Log.d(TAG, "Blocked domain: $domain")
                } else {
                    val response = forwardDnsQuery(packet, length)
                    if (response != null) {
                        outputStream.write(response)
                    } else {
                        outputStream.write(packet, 0, length)
                    }
                }
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                break
            } catch (e: Exception) {
                if (isRunning) {
                    Log.e(TAG, "DNS filter error", e)
                }
            }
        }
    }

    private fun isDnsPacket(packet: ByteArray, length: Int): Boolean {
        if (length < 12) return false
        val flags = ((packet[2].toInt() and 0xFF) shl 8) or (packet[3].toInt() and 0xFF)
        val qr = flags shr 15
        val opcode = (flags shr 11) and 0xF
        if (qr != 0 || opcode != 0) return false
        val qdcount = ((packet[4].toInt() and 0xFF) shl 8) or (packet[5].toInt() and 0xFF)
        val ancount = ((packet[6].toInt() and 0xFF) shl 8) or (packet[7].toInt() and 0xFF)
        return qdcount > 0 && ancount == 0 && length in 12..512
    }

    private fun extractDomainFromDnsQuery(packet: ByteArray, length: Int): String {
        try {
            val domain = StringBuilder()
            var i = 12
            while (i < length) {
                val labelLen = packet[i].toInt() and 0xFF
                if (labelLen == 0) break
                if (i + labelLen + 1 > length) break
                if (domain.isNotEmpty()) domain.append(".")
                domain.append(String(packet, i + 1, labelLen))
                i += labelLen + 1
            }
            return domain.toString().lowercase()
        } catch (e: Exception) {
            return ""
        }
    }

    private fun buildNxDomainResponse(query: ByteArray, length: Int): ByteArray {
        val response = query.copyOf(length)
        response[2] = ((response[2].toInt() and 0xFF) or 0x80).toByte()
        response[3] = ((response[3].toInt() and 0xFF) and 0x0F or 0x03).toByte()
        response[6] = 0
        response[7] = 0
        response[8] = 0
        response[9] = 0
        return response
    }

    private fun forwardDnsQuery(query: ByteArray, length: Int): ByteArray? {
        return try {
            val socket = DatagramSocket()
            socket.soTimeout = 3000

            protect(socket)

            val address = InetAddress.getByName("8.8.8.8")
            val sendPacket = DatagramPacket(query, length, address, 53)
            socket.send(sendPacket)

            val buffer = ByteArray(1024)
            val recvPacket = DatagramPacket(buffer, buffer.size)
            socket.receive(recvPacket)
            socket.close()

            buffer.copyOf(recvPacket.length)
        } catch (e: Exception) {
            Log.e(TAG, "DNS forward failed", e)
            null
        }
    }

    private fun stopVpn() {
        try {
            vpnThread?.interrupt()
            vpnThread = null
            vpnInterface?.close()
            vpnInterface = null
            stopSelf()
            Log.d(TAG, "VPN stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop VPN", e)
        }
    }

    override fun onRevoke() {
        isRunning = false
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        isRunning = false
        stopVpn()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "SafeNestVPN"
    }
}
