package com.venice.wifiaudit

enum class Security(val label: String) {
    OPEN("OPEN"), WEP("WEP"), WPA("WPA"), WPA2("WPA2"), WPA3("WPA3")
}

enum class Risk { CRITICAL, HIGH, MEDIUM, LOW, SAFE }

data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val frequency: Int,
    val capabilities: String
) {
    val security: Security
        get() = when {
            capabilities.contains("SAE", true) || capabilities.contains("WPA3", true) -> Security.WPA3
            capabilities.contains("RSN", true) || capabilities.contains("WPA2", true) -> Security.WPA2
            capabilities.contains("WPA", true) -> Security.WPA
            capabilities.contains("WEP", true) -> Security.WEP
            else -> Security.OPEN
        }

    val hasWps: Boolean get() = capabilities.contains("WPS", true)

    val isDefaultSsid: Boolean
        get() = DEFAULT_PREFIXES.any { ssid.startsWith(it, true) }

    val signalPercent: Int get() = ((rssi + 100) * 2).coerceIn(0, 100)

    val channel: Int
        get() = when (frequency) {
            in 2412..2484 -> (frequency - 2407) / 5
            in 5170..5825 -> (frequency - 5000) / 5
            in 5955..7115 -> (frequency - 5950) / 5
            else -> 0
        }

    val band: String
        get() = when (frequency) {
            in 2400..2500 -> "2.4 GHz"
            in 4900..5895 -> "5 GHz"
            in 5925..7125 -> "6 GHz"
            else -> "?"
        }

    val risk: Risk
        get() = when {
            security == Security.OPEN -> Risk.CRITICAL
            security == Security.WEP -> Risk.CRITICAL
            security == Security.WPA -> Risk.HIGH
            isDefaultSsid -> Risk.MEDIUM
            hasWps -> Risk.MEDIUM
            security == Security.WPA2 -> Risk.LOW
            else -> Risk.SAFE
        }

    val riskLabel: String
        get() = when (risk) {
            Risk.CRITICAL -> "CRITICAL"
            Risk.HIGH -> "HIGH"
            Risk.MEDIUM -> "MEDIUM"
            Risk.LOW -> "LOW"
            Risk.SAFE -> "SAFE"
        }

    companion object {
        private val DEFAULT_PREFIXES = listOf(
            "TP-LINK", "TP-Link_", "NETGEAR", "dlink", "D-Link", "Linksys",
            "Tenda", "MERCUSYS", "ZTE", "HUAWEI-", "Bbox-", "Orange-",
            "AndroidAP", "iPhone", "DIRECT-", "HOME-", "Arris"
        )
    }
}
