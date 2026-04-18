/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */

package com.dragonmdm

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    companion object {
        val systemEvents = mutableStateListOf<String>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MDMDashboard()
                }
            }
        }
    }
}

@Composable
fun MDMDashboard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val adminComponent = remember { ComponentName(context, DragonDeviceAdminReceiver::class.java) }
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    
    var targetPackage by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "SECURITY OPERATIONS DASHBOARD",
            fontSize = 20.sp,
            color = Color.Cyan,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // The Amputator
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("THE AMPUTATOR", style = MaterialTheme.typography.titleMedium, color = Color.Red)
                Text("Silently removes an app from the OS entirely using setApplicationHidden(). The app cannot run, hide, or persist until unhidden.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = targetPackage,
                    onValueChange = { targetPackage = it },
                    label = { Text("Target Package") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Button(onClick = {
                        try {
                            dpm.setApplicationHidden(adminComponent, targetPackage, true)
                            MainActivity.systemEvents.add(0, "Amputated package: $targetPackage")
                        } catch (e: Exception) {
                            MainActivity.systemEvents.add(0, "Error hiding package: ${e.message}")
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Amputate App") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        try {
                            dpm.setApplicationHidden(adminComponent, targetPackage, false)
                            MainActivity.systemEvents.add(0, "Restored package: $targetPackage")
                        } catch (e: Exception) {
                            MainActivity.systemEvents.add(0, "Error unhiding package: ${e.message}")
                        }
                    }) { Text("Restore App") }
                }
            }
        }

        // Permission Iron Fist
        var permissionPackage by remember { mutableStateOf("") }
        var permissionString by remember { mutableStateOf("") }
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("PERMISSION IRON FIST", style = MaterialTheme.typography.titleMedium, color = Color.Red)
                Text("Administratively enforces runtime permissions at the OS level.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = permissionPackage,
                    onValueChange = { permissionPackage = it },
                    label = { Text("Target Package") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = permissionString,
                    onValueChange = { permissionString = it },
                    label = { Text("Permission String (e.g., android.permission.CAMERA)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Button(onClick = {
                        try {
                            val success = dpm.setPermissionGrantState(adminComponent, permissionPackage, permissionString, DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED)
                            MainActivity.systemEvents.add(0, "Grant state result ($permissionString to $permissionPackage): $success")
                        } catch (e: Exception) {
                            MainActivity.systemEvents.add(0, "Error granting permission: ${e.message}")
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("FORCE GRANT") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        try {
                            val success = dpm.setPermissionGrantState(adminComponent, permissionPackage, permissionString, DevicePolicyManager.PERMISSION_GRANT_STATE_DENIED)
                            MainActivity.systemEvents.add(0, "Deny state result ($permissionString to $permissionPackage): $success")
                        } catch (e: Exception) {
                            MainActivity.systemEvents.add(0, "Error denying permission: ${e.message}")
                        }
                    }) { Text("FORCE DENY") }
                }
            }
        }

        // Forensic System Dumper
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("FORENSIC SYSTEM DUMPER", style = MaterialTheme.typography.titleMedium, color = Color.Red)
                Text("Generates a comprehensive diagnostic ZIP containing system, network, and application logs.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    try {
                        val success = dpm.requestBugreport(adminComponent)
                        if (success) {
                            MainActivity.systemEvents.add(0, "Bugreport requested successfully")
                        } else {
                            MainActivity.systemEvents.add(0, "Bugreport request failed (rate limited or not allowed)")
                        }
                    } catch (e: Exception) {
                        MainActivity.systemEvents.add(0, "Error requesting bugreport: ${e.message}")
                    }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("REQUEST BUGREPORT")
                }
            }
        }

        // Loopback Filtering
        var vpnEnabled by remember { mutableStateOf(false) }
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("NETWORK IRON CURTAIN", style = MaterialTheme.typography.titleMedium, color = Color.Red)
                Text("Routes OS traffic through an internal inspection layer to block unauthorized local ports.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    try {
                        if (!vpnEnabled) {
                            dpm.setAlwaysOnVpnPackage(adminComponent, context.packageName, true)
                            vpnEnabled = true
                            MainActivity.systemEvents.add(0, "Internal Loopback Enabled")
                        } else {
                            dpm.setAlwaysOnVpnPackage(adminComponent, null, false)
                            vpnEnabled = false
                            MainActivity.systemEvents.add(0, "Internal Loopback Disabled")
                        }
                    } catch (e: Exception) {
                        MainActivity.systemEvents.add(0, "Error configuring Loopback: ${e.message}")
                    }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (vpnEnabled) Color.DarkGray else Color.Red)) {
                    Text(if (vpnEnabled) "DISABLE INTERNAL LOOPBACK" else "ENABLE INTERNAL LOOPBACK")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("SYSTEM EVENT CONSOLE", style = MaterialTheme.typography.titleSmall, color = Color.Gray)
        
        Column(modifier = Modifier.fillMaxWidth()) {
            MainActivity.systemEvents.forEach { event ->
                Text(
                    text = "> $event",
                    color = Color.Green,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}
