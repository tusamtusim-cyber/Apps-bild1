package com.venice.wifiaudit

object OuiDb {

    data class Vendor(
        val name: String,
        val adminUrls: List<String>,
        val creds: List<Pair<String, String>>
    )

    val GENERIC_CREDS = listOf(
        "admin" to "admin", "admin" to "", "admin" to "password",
        "admin" to "1234", "root" to "admin", "admin" to "admin123",
        "cusadmin" to "highspeed", "admin" to "12345", "user" to "user"
    )

    val PSK_PATHS = listOf(
        "/userRpm/WlanSecurityRpm.htm",
        "/WLG_wireless_dual_band_r10.htm",
        "/wireless_security.asp",
        "/goform/wlanSecurity",
        "/cgi-bin/luci"
    )

    private val DB: Map<String, Vendor> = mapOf(
        "F4:EC:38" to Vendor("TP-Link", listOf("/"), GENERIC_CREDS),
        "14:CC:20" to Vendor("TP-Link", listOf("/"), GENERIC_CREDS),
        "50:C7:BF" to Vendor("TP-Link", listOf("/"), GENERIC_CREDS),
        "A4:2B:B0" to Vendor("TP-Link", listOf("/"), GENERIC_CREDS),
        "60:32:B1" to Vendor("TP-Link", listOf("/"), GENERIC_CREDS),
        "98:DA:C4" to Vendor("TP-Link", listOf("/"), GENERIC_CREDS),
        "00:1B:11" to Vendor("D-Link", listOf("/"), GENERIC_CREDS),
        "1C:7E:E5" to Vendor("D-Link", listOf("/"), GENERIC_CREDS),
        "78:32:1B" to Vendor("D-Link", listOf("/"), GENERIC_CREDS),
        "20:4E:7F" to Vendor("Netgear", listOf("/"), GENERIC_CREDS),
        "A0:40:A0" to Vendor("Netgear", listOf("/"), GENERIC_CREDS),
        "C0:3F:0E" to Vendor("Netgear", listOf("/"), GENERIC_CREDS),
        "44:94:FC" to Vendor("Netgear", listOf("/"), GENERIC_CREDS),
        "C8:3A:35" to Vendor("Tenda", listOf("/"), GENERIC_CREDS),
        "50:2B:73" to Vendor("Tenda", listOf("/"), GENERIC_CREDS),
        "34:E0:CF" to Vendor("ZTE", listOf("/"), GENERIC_CREDS),
        "9C:A6:9D" to Vendor("ZTE", listOf("/"), GENERIC_CREDS),
        "00:E0:FC" to Vendor("Huawei", listOf("/"), GENERIC_CREDS),
        "48:43:7C" to Vendor("Huawei", listOf("/"), GENERIC_CREDS),
        "60:A4:B7" to Vendor("Mercusys", listOf("/"), GENERIC_CREDS),
        "04:D4:C4" to Vendor("Asus", listOf("/"), GENERIC_CREDS),
        "2C:FD:A1" to Vendor("Asus", listOf("/"), GENERIC_CREDS),
        "50:8F:4C" to Vendor("Xiaomi", listOf("/"), GENERIC_CREDS),
        "64:09:80" to Vendor("Xiaomi", listOf("/"), GENERIC_CREDS),
        "00:1D:CF" to Vendor("Arris", listOf("/"), GENERIC_CREDS),
        "00:1E:C0" to Vendor("Technicolor", listOf("/"), GENERIC_CREDS),
        "00:1F:9F" to Vendor("Sagemcom", listOf("/"), GENERIC_CREDS),
        "00:0C:41" to Vendor("Linksys", listOf("/"), GENERIC_CREDS)
    )

    fun lookup(bssid: String): Vendor? = DB[bssid.take(8).uppercase()]
}
