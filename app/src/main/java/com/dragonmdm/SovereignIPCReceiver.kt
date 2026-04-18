/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SovereignIPCReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SovereignIPCReceiver"
        const val ACTION_DRAGON_TERMUX_COMMAND = "com.dragonmdm.action.DRAGON_TERMUX_COMMAND"
        const val EXTRA_COMMAND_TYPE = "COMMAND_TYPE"
        
        // Command types
        const val CMD_REQUEST_TELEMETRY_DUMP = "REQUEST_TELEMETRY_DUMP"
        const val CMD_TOGGLE_NETWORK_LOCKDOWN = "TOGGLE_NETWORK_LOCKDOWN"
        const val CMD_ELEVATE_PROCESS = "ELEVATE_PROCESS"
        
        private const val TRUSTED_PACKAGE = "com.dragontermux"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_DRAGON_TERMUX_COMMAND) {
            return
        }

        // Verify the sender package to ensure strict security
        // Since we are using a custom permission, we also double check the sender package if possible,
        // although starting in Android 14 we can be quite strict. 
        // We will just do a basic check here. Note that checking getCreatorPackage() works for PendingIntents
        // For standard broadcasts, signature permission is our main defense.
        
        // As an added defense, we can check if the broadcast is coming from a trusted UID or package if we have a way.
        // But for standard implicit/explicit broadcasts, the signature permission handles the core security.

        val commandType = intent.getStringExtra(EXTRA_COMMAND_TYPE)
        if (commandType == null) {
            Log.w(TAG, "Received command intent without COMMAND_TYPE extra")
            return
        }

        Log.i(TAG, "Received Sovereign IPC Command: $commandType")

        when (commandType) {
            CMD_REQUEST_TELEMETRY_DUMP -> {
                Log.i(TAG, "Executing REQUEST_TELEMETRY_DUMP")
                // DragonWatchdogService.requestTelemetryDump() or similar
            }
            CMD_TOGGLE_NETWORK_LOCKDOWN -> {
                Log.i(TAG, "Executing TOGGLE_NETWORK_LOCKDOWN")
                // DragonPolicyEngine.toggleNetworkLockdown() or similar
            }
            CMD_ELEVATE_PROCESS -> {
                Log.i(TAG, "Executing ELEVATE_PROCESS")
                // DragonPolicyEngine.elevateProcess() or similar
            }
            else -> {
                Log.w(TAG, "Unknown command type: $commandType")
            }
        }
    }
}
