# Wifi Security Audit Tool

A cross-platform JavaFX desktop application designed to audit Wi-Fi networks and test their security. It provides an intuitive graphical interface to scan nearby wireless access points, inspect their security parameters, and run automated penetration testing attacks (including WPA/WPA2 handshake capture, client deauthentication, and dictionary-based password cracking) using the Aircrack-ng tool suite.

---

## ⚠️ Disclaimer

**This tool is created for educational and security auditing purposes only.** Unauthorized access, hacking, or scanning of networks without the owner's explicit written consent is illegal. The developers assume no liability for misuse, damage, or legal issues caused by this software. Use it responsibly and only on networks you own or have permission to test.

---

## 🚀 Features

- **Cross-Platform Execution**:
  - **Linux (Production Mode)**: Leverages native command-line tools to interact directly with the wireless card.
  - **Windows (Mock Mode)**: Automatically runs in a simulation mode that mimics scanning and crack sequences, enabling risk-free demos and UI testing without specialized hardware.
- **Real Wi-Fi Auditing (Linux)**:
  - Automatically transitions wireless interfaces (defaults to `wlan0`) into monitor mode using `airmon-ng`.
  - Scans and captures nearby Wi-Fi networks in real-time, continuously parsing `airodump-ng` CSV reports.
  - Displays critical network parameters: **SSID (ESSID)**, **BSSID (Mac Address)**, **Channel**, **Encryption Type (WPA2, WEP, etc.)**, and **Signal Strength (Power)**.
- **Automated WPA/WPA2 Cracking**:
  - Targets selected networks and initiates continuous packet capture.
  - Sends deauthentication frames (`aireplay-ng`) to active clients, forcing them to reconnect and capture the 4-way WPA handshake.
  - Runs high-speed dictionary attacks (`aircrack-ng`) against captured `.cap` handshakes using standard wordlists (such as `/usr/share/wordlists/rockyou.txt`).
- **Interactive Console & Logs**:
  - Embedded real-time log area showing progress and status updates.
  - Secondary "Terminal Log" window showing detailed raw stdout from executing CLI processes.
  - "Run Command" portal to execute arbitrary system utility shell commands and inspect outputs straight from the GUI.

---

## 📂 Project Structure

```
Wifi Hacking Tool/
├── pom.xml                               # Maven project configuration (JavaFX setup)
└── src/
    └── main/
        └── java/
            ├── module-info.java          # Java 9+ Module configuration (exports packages)
            └── com/
                └── wifi/
                    └── tool/
                        ├── MainApp.java  # Main JavaFX application launcher & UI layouts
                        ├── CommandRunner.java # Utility to run shell commands
                        ├── model/
                        │   └── WifiNetwork.java # Data model wrapping wifi attributes
                        └── service/
                            └── WifiService.java # Primary business logic for scans and attacks
```

---

## 🛠️ Requirements & Setup

### For Windows (Mock/Demo Mode)
- **Java Development Kit (JDK)**: Version 17 or higher
- **Maven**: Version 3.6 or higher
- No wireless card configuration is needed.

### For Linux (Real Auditing Mode)
- **Operating System**: Kali Linux, Parrot OS, or any Linux distribution.
- **Hardware**: A wireless network adapter that supports **Monitor Mode** and **Packet Injection** (e.g., RTL8812AU, Alfa adapters).
- **Software Dependencies**:
  - Aircrack-ng suite (`airmon-ng`, `airodump-ng`, `aireplay-ng`, `aircrack-ng`) must be installed and accessible in the system path.
  - Standard wordlist located at `/usr/share/wordlists/rockyou.txt` (or update the path in `WifiService.java`).
  - `sudo` access: The application executes commands with elevated privileges, and checks for sudo permissions on startup.

---

## ⚙️ How to Build and Run

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd Wifi-Hacking-App
   ```

2. **Build the application**:
   Use Maven to download dependencies and compile the source code:
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   - **On Windows**:
     ```powershell
     mvn javafx:run
     ```
   - **On Linux (requires root)**:
     ```bash
     sudo mvn javafx:run
     ```

---

## 🖥️ UI Overview

1. **Control Bar**:
   - **Scan Networks**: Toggles active scanning.
   - **Start Attack**: Initiates the cracking process on the selected network in the table.
   - **Run Command**: Opens a pop-up to run manual commands.
2. **Network Table**: Displays details of all discovered networks (SSID, BSSID, Channel, Encryption, Power).
3. **Attack Logs**: Displays feedback of the ongoing penetration test in real-time.
4. **Terminal Log**: Accessible from `File > Terminal` menu, prints raw command outputs from underlying processes (e.g., `airodump-ng`, `aircrack-ng`).
