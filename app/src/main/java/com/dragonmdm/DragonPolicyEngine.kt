/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.UserManager
import android.util.Log

class DragonPolicyEngine(private val context: Context, private val adminComponent: ComponentName) {

    private val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val TAG = "DragonPolicyEngine"

    /**
     * Silently freeze or unfreeze target packages using Device Owner capabilities.
     */
    fun executeSilentAmputation(packageName: String, hidden: Boolean) {
        try {
            dpm.setApplicationHidden(adminComponent, packageName, hidden)
            Log.d(TAG, "executeSilentAmputation: Package $packageName hidden state set to $hidden")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to hide package $packageName: Not Device Owner", e)
        }
    }

    /**
     * Apply cellular lockdown by restricting mobile network configurations.
     */
    fun enforceRadioLockdown() {
        try {
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_MOBILE_NETWORKS)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_NETWORK_RESET)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_CELL_BROADCASTS)
            Log.d(TAG, "enforceRadioLockdown: Cellular restrictions applied")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to apply radio lockdown: Not Device Owner", e)
        }
    }

    /**
     * Forcefully deny critical permissions for a specific package.
     */
    fun hijackCriticalPermissions(targetPackage: String) {
        try {
            dpm.setPermissionGrantState(
                adminComponent,
                targetPackage,
                android.Manifest.permission.RECORD_AUDIO,
                DevicePolicyManager.PERMISSION_GRANT_STATE_DENIED
            )
            dpm.setPermissionGrantState(
                adminComponent,
                targetPackage,
                android.Manifest.permission.SYSTEM_ALERT_WINDOW,
                DevicePolicyManager.PERMISSION_GRANT_STATE_DENIED
            )
            Log.d(TAG, "hijackCriticalPermissions: Audio and Alert Window denied for $targetPackage")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to hijack permissions for $targetPackage: Not Device Owner", e)
        }
    }

    /**
     * Prevent factory reset and safe boot to ensure persistence.
     */
    fun enforceImmutableState() {
        try {
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_SAFE_BOOT)
            Log.d(TAG, "enforceImmutableState: Factory reset and Safe boot restricted")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to enforce immutable state: Not Device Owner", e)
        }
    }

    /**
     * Remove restrictions when hardening is disabled.
     */
    /**
     * Enable deep OS logging for network and security events.
     */
    fun enableDeepTelemetry(enable: Boolean) {
        try {
            dpm.setNetworkLoggingEnabled(adminComponent, enable)
            dpm.setSecurityLoggingEnabled(adminComponent, enable)
            Log.d(TAG, "enableDeepTelemetry: Deep telemetry set to $enable")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to set deep telemetry to $enable: Not Device Owner", e)
        }
    }

    /**
     * Globally auto-grant all requested permissions without user prompts for trusted packages.
     */
    fun whitelistSovereignApps(trustedPackages: List<String>) {
        try {
            for (packageName in trustedPackages) {
                dpm.setPermissionPolicy(adminComponent, DevicePolicyManager.PERMISSION_POLICY_AUTO_GRANT)
                Log.d(TAG, "whitelistSovereignApps: Auto-grant enabled (globally affects $packageName)")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to whitelist sovereign apps: Not Device Owner", e)
        }
    }

    /**
     * Ensure ONLY explicitly trusted packages can bind to accessibility services.
     */
    fun lockdownAccessibility(trustedPackages: List<String>) {
        try {
            dpm.setPermittedAccessibilityServices(adminComponent, trustedPackages)
            Log.d(TAG, "lockdownAccessibility: Permitted accessibility services locked to $trustedPackages")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to lockdown accessibility services: Not Device Owner", e)
        }
    }

    /**
     * Remove restrictions when hardening is disabled.
     */
    fun liftHardening() {
        try {
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_MOBILE_NETWORKS)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_NETWORK_RESET)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_CELL_BROADCASTS)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_SAFE_BOOT)
            Log.d(TAG, "liftHardening: All restrictions cleared")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to lift hardening: Not Device Owner", e)
        }
    }
}
