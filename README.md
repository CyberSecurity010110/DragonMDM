# DragonMDM

DragonMDM is an Enterprise Zero-Trust Mobile Device Management (MDM) solution operating as an Android Device Policy Controller (DPC) with standard Device Owner (DO) authority.

## Features
- **The Amputator**: Package Visibility Control that silently removes an app from the OS entirely.
- **Permission Iron Fist**: Granular Permission Policy Enforcement for run-time state modifications.
- **Telemetry & Forensics**: Deep System Diagnostics, Event Logging, and Bugreport generation.
- **Loopback VPN**: "Network Iron Curtain" local loopback filtering utilizing VpnService for unauthorized local port blocking.
- **Security Operations Dashboard**: A comprehensive interface for security policy management.

## Provisioning

To set this app as the Device Owner, build and install the application, then run the following standard ADB deployment instructions:

```bash
adb shell dpm set-device-owner com.dragonmdm/.DragonDeviceAdminReceiver
```

Note: The device must be unprovisioned (factory reset) or have no accounts configured to set the Device Owner via adb.

## License

This project is licensed under the CC BY-NC 4.0 License. See the LICENSE file for more details.
