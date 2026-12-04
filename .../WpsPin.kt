package com.venice.wifiaudit

object WpsPin {

    fun candidates(bssid: String): List<String> {
        val hex = bssid.replace(":", "").uppercase()
        if (hex.length != 12) return emptyList()
        val n = hex.takeLast(6).toLong(16)
        val base = (n % 10000000).toString().padStart(7, '0')
        return listOf(base + checksum(base), base + "0", hex.takeLast(8)).distinct()
    }

    private fun checksum(p: String): Int {
        var acc = 0
        p.forEachIndexed { i, c -> acc += if (i % 2 == 0) (c - '0') * 3 else (c - '0') }
        return (10 - acc % 10) % 10
    }
}
