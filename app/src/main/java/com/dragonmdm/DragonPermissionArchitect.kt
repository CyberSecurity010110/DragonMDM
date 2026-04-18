/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.util.Log

class DragonPermissionArchitect(
    private val context: Context,
    private val dpm: DevicePolicyManager,
    private val adminComponent: ComponentName
) {
    private val TAG = "DragonPermArchitect"

    /**
     * Retrieves all requested permissions from a package's manifest and forcefully grants them
     * using Device Owner privileges.
     * 
     * @param targetPackage The package name to elevate (e.g., com.dragontermux)
     * @return A list of permissions that were successfully granted.
     */
    fun forcefullyGrantAllRequestedPermissions(targetPackage: String): List<String> {
        val grantedPermissions = mutableListOf<String>()
        val pm = context.packageManager

        try {
            val packageInfo = pm.getPackageInfo(targetPackage, PackageManager.GET_PERMISSIONS)
            val requestedPermissions = packageInfo.requestedPermissions

            if (requestedPermissions != null) {
                for (permission in requestedPermissions) {
                    try {
                        val success = dpm.setPermissionGrantState(
                            adminComponent,
                            targetPackage,
                            permission,
                            DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED
                        )
                        if (success) {
                            grantedPermissions.add(permission)
                            Log.d(TAG, "Successfully granted: $permission")
                        } else {
                            Log.w(TAG, "Failed to grant or not a runtime permission: $permission")
                        }
                    } catch (e: SecurityException) {
                        Log.e(TAG, "SecurityException while granting $permission", e)
                    }
                }
            } else {
                Log.w(TAG, "No permissions requested by package: $targetPackage")
            }
        } catch (e: PackageManager.NameNotFoundException) {
            Log.e(TAG, "Target package not found: $targetPackage", e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error while granting permissions", e)
        }

        return grantedPermissions
    }

    /**
     * Exempts the target package from Doze mode and background battery optimizations.
     * Note: While DO can't natively force ignoring battery optimizations silently without user interaction
     * in all Android versions, we initiate the intent or rely on DO privileges where applicable.
     * 
     * @param targetPackage The package name to immunize.
     * @return True if immunity action was initiated.
     */
    fun grantProcessImmunity(targetPackage: String): Boolean {
        try {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val isAlreadyIgnored = powerManager.isIgnoringBatteryOptimizations(targetPackage)

            if (!isAlreadyIgnored) {
                // Request user to ignore battery optimizations (required by OS design for battery)
                // In a true headless DO setup, you'd use system API if signed with platform key,
                // but for standard DO, we fire the intent directly.
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$targetPackage")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                Log.d(TAG, "Initiated battery optimization exemption for: $targetPackage")
                return true
            } else {
                Log.d(TAG, "Package $targetPackage is already immune to Doze.")
                return true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to grant process immunity for $targetPackage", e)
            return false
        }
    }
}
