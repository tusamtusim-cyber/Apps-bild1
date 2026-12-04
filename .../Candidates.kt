package com.venice.wifiaudit

object Candidates {

    fun fromSsid(ssid: String, bssid: String): List<String> {
        val out = LinkedHashSet<String>()
        val hex = bssid.replace(":", "").uppercase()

        Regex("""^(.+?)[-_ ](\d{4,10})$""").find(ssid)?.let { out += it.groupValues[2] }

        out += ssid.lowercase()
        out += ssid.uppercase()
        out += ssid

        if (hex.length == 12) {
            val n = hex.takeLast(6).toLong(16)
            out += (n % 10000).toString().padStart(4, '0')
            out += (n % 100000000).toString().padStart(8, '0')
            out += (n % 1000000).toString().padStart(6, '0')
        }

        out += COMMON
        return out.filter { it.length in 8..63 }.distinct().take(30)
    }

    private val COMMON = listOf(
        "12345678", "1234567890", "password", "admin123", "87654321",
        "11111111", "00000000", "88888888", "12341234", "abcd1234"
    )
}package com.venice.wifiaudit

object Candidates {

    fun fromSsid(ssid: String, bssid: String): List<String> {
        val out = LinkedHashSet<String>()
        val hex = bssid.replace(":", "").uppercase()

        Regex("""^(.+?)[-_ ](\d{4,10})$""").find(ssid)?.let { out += it.groupValues[2] }

        out += ssid.lowercase()
        out += ssid.uppercase()
        out += ssid

        if (hex.length == 12) {
            val n = hex.takeLast(6).toLong(16)
            out += (n % 10000).toString().padStart(4, '0')
            out += (n % 100000000).toString().padStart(8, '0')
            out += (n % 1000000).toString().padStart(6, '0')
        }

        out += COMMON
        return out.filter { it.length in 8..63 }.distinct().take(30)
    }

    private val COMMON = listOf(
        "12345678", "1234567890", "password", "admin123", "87654321",
        "11111111", "00000000", "88888888", "12341234", "abcd1234"
    )
}
