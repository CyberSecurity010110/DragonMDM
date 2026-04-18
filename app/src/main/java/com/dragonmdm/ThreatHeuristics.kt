/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class ThreatHeuristics : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        // Broadcasts processed here
    }

    companion object {
        private const val TAG = "ThreatHeuristics"
        
        // Security Log Event Tags
        // Note: In actual implementation, these correspond to SecurityLog.TAG_* constants
        private const val TAG_ADB_SHELL_INTERACTIVE = "210001" 
        private const val TAG_KEYGUARD_DISMISS_AUTH_ATTEMPT = "210007"
        private const val TAG_CERT_AUTHORITY_INSTALLED = "210029"
        
        // Network heuristic patterns
        private val SUSPICIOUS_DOMAINS = listOf(".ru", ".cn", ".onion", "ngrok.io", "pastebin.com")
        private val UNENCRYPTED_HTTP_PATTERN = Regex("http://", RegexOption.IGNORE_CASE)
    }

    /**
     * Analyzes raw log data for threats.
     * @return A list of identified threat descriptions, or empty if clean.
     */
    fun analyzeLog(logType: String, logData: String): List<String> {
        val detectedThreats = mutableListOf<String>()
        
        when (logType) {
            DragonDeviceAdminReceiver.TYPE_NETWORK -> {
                detectedThreats.addAll(analyzeNetworkLog(logData))
            }
            DragonDeviceAdminReceiver.TYPE_SECURITY -> {
                detectedThreats.addAll(analyzeSecurityLog(logData))
            }
            else -> Log.w(TAG, "Unknown log type received for analysis: $logType")
        }
        
        return detectedThreats
    }

    private fun analyzeNetworkLog(logData: String): List<String> {
        val threats = mutableListOf<String>()
        
        // Check for suspicious domains
        for (domain in SUSPICIOUS_DOMAINS) {
            if (logData.contains(domain, ignoreCase = true)) {
                threats.add("Suspicious Domain Accessed ($domain)")
            }
        }
        
        // Check for unencrypted traffic
        if (UNENCRYPTED_HTTP_PATTERN.containsMatchIn(logData)) {
            threats.add("Unencrypted HTTP Traffic Detected")
        }
        
        return threats
    }

    private fun analyzeSecurityLog(logData: String): List<String> {
        val threats = mutableListOf<String>()
        
        if (logData.contains(TAG_ADB_SHELL_INTERACTIVE) || logData.contains("adb shell")) {
            threats.add("CRITICAL: Interactive ADB Shell Opened")
        }
        
        if (logData.contains(TAG_KEYGUARD_DISMISS_AUTH_ATTEMPT) || logData.contains("failed unlock")) {
            // Further analysis would determine if it was a failed attempt (usually payload contains success flag)
            threats.add("Suspicious: Keyguard Auth Attempt (Potential Bruteforce)")
        }
        
        if (logData.contains(TAG_CERT_AUTHORITY_INSTALLED) || logData.contains("certificate installed")) {
            threats.add("CRITICAL: New Certificate Authority Installed (Potential MITM!)")
        }
        
        return threats
    }
}
