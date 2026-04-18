/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.app.*
import android.content.*
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import android.telephony.PhoneStateListener
import android.telephony.ServiceState
import android.telephony.TelephonyDisplayInfo
import android.telephony.TelephonyManager
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DragonWatchdogService : Service() {
    
    private lateinit var telephonyManager: TelephonyManager

    private val CHANNEL_ID = "DragonWatchdogChannel"
    private val THREAT_CHANNEL_ID = "DragonThreatAlerts"
    private val NOTIFICATION_ID = 1337
    private var threatNotificationCount = 2000
    
    private val heuristicsEngine = ThreatHeuristics()

    private var sensitiveFileObserver: FileObserver? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        
        setupFileWatchers()
        registerPackageReceiver()
        registerTelemetryReceiver()
        setupBasebandMonitoring()
    }

    private fun setupBasebandMonitoring() {
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        
        // Use PhoneStateListener for broader compatibility (API 31+ has TelephonyCallback but we use this for now)
        val phoneStateListener = object : PhoneStateListener() {
            override fun onServiceStateChanged(serviceState: ServiceState?) {
                super.onServiceStateChanged(serviceState)
                // In a real implementation, we would deeply inspect serviceState
                // Looking for forced 2G/EDGE downgrades or lost encryption
                // For demonstration, we log changes.
                Log.d("DragonWatchdog", "Service State Changed: ${serviceState?.state}")
            }
            
            override fun onDisplayInfoChanged(telephonyDisplayInfo: TelephonyDisplayInfo) {
                super.onDisplayInfoChanged(telephonyDisplayInfo)
                Log.d("DragonWatchdog", "Telephony Display Info Changed: ${telephonyDisplayInfo.networkType}")
                
                // Example check: if network drops to 2G unexpectedly, it might be a stingray attack
                if (telephonyDisplayInfo.networkType == TelephonyManager.NETWORK_TYPE_GSM ||
                    telephonyDisplayInfo.networkType == TelephonyManager.NETWORK_TYPE_EDGE ||
                    telephonyDisplayInfo.networkType == TelephonyManager.NETWORK_TYPE_GPRS) {
                    
                    Log.e("DragonWatchdog", "CRITICAL: Suspicious Baseband Downgrade Detected (2G/EDGE)!")
                    triggerTarpitProtocol()
                }
            }
        }
        
        try {
            telephonyManager.listen(
                phoneStateListener,
                PhoneStateListener.LISTEN_SERVICE_STATE or PhoneStateListener.LISTEN_DISPLAY_INFO_CHANGED
            )
            Log.d("DragonWatchdog", "Baseband monitoring initialized")
        } catch (e: SecurityException) {
            Log.e("DragonWatchdog", "Missing READ_PHONE_STATE permission for baseband monitoring", e)
        }
    }
    
    private fun triggerTarpitProtocol() {
        Log.w("DragonWatchdog", "ACTIVATING TARPIT PROTOCOL")
        
        // Broadcast an intent that MainActivity can listen for to show the "Princess" screen
        val intent = Intent("com.dragonmdm.ACTION_TARPIT_TRIGGERED")
        sendBroadcast(intent)
        
        // Launch data tarpit generation
        generateDataTarpit()
    }
    
    private fun generateDataTarpit() {
        Thread {
            try {
                Log.d("DragonWatchdog", "Generating cryptographic noise for Data Tarpit...")
                val tarpitDir = File(filesDir, "tarpit_data")
                if (!tarpitDir.exists()) tarpitDir.mkdirs()
                
                // Simulate generating gigabytes of fake data
                val fakeKeys = File(tarpitDir, "rsa_keys.dat")
                FileOutputStream(fakeKeys, true).use { fos ->
                    // Write 10MB of random bytes as a simple simulation
                    val randomBytes = ByteArray(1024 * 1024) 
                    for (i in 0..10) {
                        java.util.Random().nextBytes(randomBytes)
                        fos.write(randomBytes)
                    }
                }
                Log.d("DragonWatchdog", "Data Tarpit populated with noise.")
            } catch (e: Exception) {
                Log.e("DragonWatchdog", "Failed to generate Data Tarpit", e)
            }
        }.start()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Dragon Watchdog Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val threatChannel = NotificationChannel(
                THREAT_CHANNEL_ID,
                "Threat Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical MDM Security Alerts"
                enableVibration(true)
            }
            
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
            manager.createNotificationChannel(threatChannel)
        }
    }

    private fun fireThreatNotification(threatDetails: String) {
        val notification = NotificationCompat.Builder(this, THREAT_CHANNEL_ID)
            .setContentTitle("DragonMDM THREAT DETECTED")
            .setContentText(threatDetails)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
            
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(threatNotificationCount++, notification)
        
        // Broadcast to UI
        val uiIntent = Intent("com.dragonmdm.ACTION_UI_THREAT")
        uiIntent.putExtra("THREAT_DETAIL", threatDetails)
        sendBroadcast(uiIntent)
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Dragon Watchdog Active")
            .setContentText("Monitoring system integrity...")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .build()
    }

    private fun setupFileWatchers() {
        // In a real MDM/Security app, we'd watch /etc/hosts, cert stores, etc.
        // Note: FileObserver for system dirs may require root for some events, 
        // but we monitor what we can within the profile owner context.
        val path = "/etc/" 
        sensitiveFileObserver = object : FileObserver(path, MODIFY or ATTRIB or CREATE or DELETE) {
            override fun onEvent(event: Int, path: String?) {
                if (path != null) {
                    Log.w("DragonWatchdog", "Sensitive file change detected: $path (event: $event)")
                    // Alert logic here
                }
            }
        }
        sensitiveFileObserver?.startWatching()
        Log.d("DragonWatchdog", "File watchers initialized for $path")
    }

    private fun registerPackageReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, filter)
    }

    private fun registerTelemetryReceiver() {
        val filter = IntentFilter(DragonDeviceAdminReceiver.ACTION_TELEMETRY_LOGS)
        registerReceiver(telemetryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
    }

    private val telemetryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val logType = intent.getStringExtra(DragonDeviceAdminReceiver.EXTRA_LOG_TYPE) ?: "UNKNOWN"
            val logData = intent.getStringExtra(DragonDeviceAdminReceiver.EXTRA_LOG_DATA) ?: return
            
            Thread {
                // Pass through Heuristics Engine first
                val detectedThreats = heuristicsEngine.analyzeLog(logType, logData)
                for (threat in detectedThreats) {
                    fireThreatNotification(threat)
                }
                
                // Then write to file
                writeTelemetryToFile("[$logType]\n$logData")
            }.start()
        }
    }

    private fun writeTelemetryToFile(logData: String) {
        try {
            val fileName = "dragon_telemetry_export.txt"
            val file = File(filesDir, fileName)
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            
            val formattedData = "--- TELEMETRY RECORD $timestamp ---\n$logData\n\n"
            
            FileOutputStream(file, true).use { fos ->
                fos.write(formattedData.toByteArray())
            }
            Log.d("DragonWatchdog", "Telemetry appended to ${file.absolutePath}")
        } catch (e: Exception) {
            Log.e("DragonWatchdog", "Failed to write telemetry to file", e)
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val packageName = intent.data?.encodedSchemeSpecificPart
            when (intent.action) {
                Intent.ACTION_PACKAGE_ADDED -> {
                    Log.w("DragonWatchdog", "New package installed: $packageName")
                }
                Intent.ACTION_PACKAGE_REMOVED -> {
                    Log.d("DragonWatchdog", "Package removed: $packageName")
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        sensitiveFileObserver?.stopWatching()
        unregisterReceiver(packageReceiver)
        unregisterReceiver(telemetryReceiver)
        super.onDestroy()
    }
}
