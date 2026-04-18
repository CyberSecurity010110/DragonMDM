/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.os.Build
import java.io.File

object AttestationModule {

    fun isDeviceRooted(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )
        for (path in paths) {
            if (File(path).exists()) return true
        }
        return false
    }

    fun isBootloaderUnlocked(): Boolean {
        // This is a simplified check. Real world uses SafetyNet/Play Integrity API.
        val buildTags = Build.TAGS
        return buildTags != null && buildTags.contains("test-keys")
    }

    fun isHookingFrameworkDetected(): Boolean {
        // Check for Xposed or similar frameworks in stack traces or installed packages
        try {
            throw Exception("Checking Stack")
        } catch (e: Exception) {
            for (stackTraceElement in e.stackTrace) {
                if (stackTraceElement.className.contains("com.saurik.substrate") ||
                    stackTraceElement.className.contains("de.robv.android.xposed")
                ) {
                    return true
                }
            }
        }
        return false
    }
}
