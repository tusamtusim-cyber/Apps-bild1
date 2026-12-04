package com.venice.wifiaudit

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiNetworkSpecifier

class Connector(private val ctx: Context) {

    fun tryPassword(ssid: String, pass: String, timeoutMs: Int = 18000, done: (Boolean) -> Unit) {
        val cm = ctx.getSystemService(ConnectivityManager::class.java)
        val spec = WifiNetworkSpecifier.Builder()
            .setSsid(ssid)
            .setWpa2Passphrase(pass)
            .build()
        val req = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .setNetworkSpecifier(spec)
            .build()

        var finished = false
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (!finished) { finished = true; done(true) }
            }
            override fun onUnavailable() {
                if (!finished) { finished = true; done(false) }
            }
        }
        cm.requestNetwork(req, cb, timeoutMs)
    }
}
