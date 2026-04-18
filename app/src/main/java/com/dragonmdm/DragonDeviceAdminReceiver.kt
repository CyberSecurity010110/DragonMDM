/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class DragonDeviceAdminReceiver : DeviceAdminReceiver() {
    
    companion object {
        const val ACTION_TELEMETRY_LOGS = "com.dragonmdm.ACTION_TELEMETRY_LOGS"
        const val EXTRA_LOG_TYPE = "EXTRA_LOG_TYPE"
        const val EXTRA_LOG_DATA = "EXTRA_LOG_DATA"
        const val TYPE_NETWORK = "NETWORK"
        const val TYPE_SECURITY = "SECURITY"
    }
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d("DragonMDM", "Device Admin Enabled")
        Toast.makeText(context, "DragonMDM: Admin Enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d("DragonMDM", "Device Admin Disabled")
        Toast.makeText(context, "DragonMDM: Admin Disabled", Toast.LENGTH_SHORT).show()
    }

    override fun onNetworkLogsAvailable(context: Context, intent: Intent, batchToken: Long, networkLogsCount: Int) {
        super.onNetworkLogsAvailable(context, intent, batchToken, networkLogsCount)
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, DragonDeviceAdminReceiver::class.java)
        
        try {
            val networkLogs = dpm.retrieveNetworkLogs(admin, batchToken)
            if (networkLogs != null) {
                val logStringBuilder = StringBuilder()
                for (log in networkLogs) {
                    logStringBuilder.append(log.toString()).append("\n")
                }
                
                val broadcastIntent = Intent(ACTION_TELEMETRY_LOGS).apply {
                    putExtra(EXTRA_LOG_TYPE, TYPE_NETWORK)
                    putExtra(EXTRA_LOG_DATA, logStringBuilder.toString())
                }
                context.sendBroadcast(broadcastIntent)
                Log.d("DragonMDM", "Network logs retrieved and broadcasted: ${networkLogs.size} entries")
            }
        } catch (e: SecurityException) {
            Log.e("DragonMDM", "Failed to retrieve network logs: Not Device Owner", e)
        }
    }

    override fun onSecurityLogsAvailable(context: Context, intent: Intent) {
        super.onSecurityLogsAvailable(context, intent)
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, DragonDeviceAdminReceiver::class.java)
        
        try {
            val securityLogs = dpm.retrieveSecurityLogs(admin)
            if (securityLogs != null) {
                val logStringBuilder = StringBuilder()
                for (log in securityLogs) {
                    logStringBuilder.append(log.toString()).append("\n")
                }
                
                val broadcastIntent = Intent(ACTION_TELEMETRY_LOGS).apply {
                    putExtra(EXTRA_LOG_TYPE, TYPE_SECURITY)
                    putExtra(EXTRA_LOG_DATA, logStringBuilder.toString())
                }
                context.sendBroadcast(broadcastIntent)
                Log.d("DragonMDM", "Security logs retrieved and broadcasted: ${securityLogs.size} entries")
            }
        } catch (e: SecurityException) {
            Log.e("DragonMDM", "Failed to retrieve security logs: Not Device Owner", e)
        }
    }
}
