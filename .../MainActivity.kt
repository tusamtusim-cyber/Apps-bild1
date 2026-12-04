package com.venice.wifiaudit

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var wifiManager: WifiManager
    private lateinit var adapter: NetworkAdapter
    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var empty: TextView
    private lateinit var status: TextView
    private var lastResults = listOf<WifiNetwork>()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) {
            if (i?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                swipe.isRefreshing = false
                loadResults()
            }
        }
    }

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) startScan()
        else Toast.makeText(this, "Permission ছাড়া scan হবে না", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

        swipe = findViewById(R.id.swipe)
        empty = findViewById(R.id.empty)
        status = findViewById(R.id.status)

        adapter = NetworkAdapter { n ->
            startActivity(
                Intent(this, TargetActivity::class.java)
                    .putExtra("ssid", n.ssid)
                    .putExtra("bssid", n.bssid)
            )
        }
        findViewById<RecyclerView>(R.id.recycler).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        swipe.setOnRefreshListener { startScan() }
        findViewById<Button>(R.id.scanBtn).setOnClickListener { startScan() }
        findViewById<Button>(R.id.savedBtn).setOnClickListener {
            startActivity(Intent(this, SavedActivity::class.java))
        }
        findViewById<Button>(R.id.exportBtn).setOnClickListener { exportCsv() }

        ensurePermissions()
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(receiver, IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION))
        adapter.savedSsids = SavedStore.all(this).map { it.ssid }.toSet()
        adapter.notifyDataSetChanged()
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(receiver)
    }

    private fun requiredPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= 33) arrayOf(
            Manifest.permission.NEARBY_WIFI_DEVICES,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) else arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

    private fun ensurePermissions() {
        val missing = requiredPermissions().filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) startScan() else permLauncher.launch(missing.toTypedArray())
    }

    private fun locationOn(): Boolean {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return if (Build.VERSION.SDK_INT >= 28) lm.isLocationEnabled
        else lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    @Suppress("DEPRECATION")
    private fun startScan() {
        if (!wifiManager.isWifiEnabled) {
            Toast.makeText(this, "প্রথমে WiFi চালু করুন", Toast.LENGTH_SHORT).show()
            startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
            return
        }
        if (!locationOn()) {
            Toast.makeText(this, "Location সার্ভিস চালু করুন", Toast.LENGTH_LONG).show()
            return
        }
        swipe.isRefreshing = true
        wifiManager.startScan()
    }

    @Suppress("DEPRECATION")
    private fun loadResults() {
        val nets = wifiManager.scanResults.map {
            WifiNetwork(
                ssid = it.SSID.ifBlank { "(hidden)" },
                bssid = it.BSSID ?: "?",
                rssi = it.level,
                frequency = it.frequency,
                capabilities = it.capabilities ?: ""
            )
        }.distinctBy { it.bssid }
            .sortedWith(compareBy({ it.risk.ordinal }, { -it.rssi }))

        lastResults = nets
        adapter.submitList(nets)
        empty.visibility = if (nets.isEmpty()) TextView.VISIBLE else TextView.GONE
        status.text = "মোট ${nets.size} · দুর্বল ${nets.count { it.risk <= Risk.HIGH }}"
    }

    private fun exportCsv() {
        if (lastResults.isEmpty()) {
            Toast.makeText(this, "আগে scan করুন", Toast.LENGTH_SHORT).show(); return
        }
        val f = File(cacheDir, "wifi_scan.csv")
        f.bufferedWriter().use { w ->
            w.write("ssid,bssid,security,risk,channel,rssi\n")
            lastResults.forEach {
                w.write("\"${it.ssid}\",${it.bssid},${it.security.label},${it.riskLabel},${it.channel},${it.rssi}\n")
            }
        }
        val uri = FileProvider.getUriForFile(this, "$packageName.provider", f)
        startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }, "CSV শেয়ার"
            )
        )
    }
}
