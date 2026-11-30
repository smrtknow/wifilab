package com.wifilab.android

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var wifi: WifiManager
    private lateinit var status: TextView
    private lateinit var results: LinearLayout
    private lateinit var scanButton: Button
    private var receiverRegistered = false

    private val scanReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val updated = intent?.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false) ?: false
            showResults(updated)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        buildUi()
        registerScanReceiver()
        scanButton.setOnClickListener { checkPermissionsAndScan() }
        checkPermissionsAndScan()
    }

    private fun buildUi() {
        val bg = 0xFF0B1020.toInt()
        val panel = 0xFF151F35.toInt()
        val white = 0xFFEEF3FF.toInt()
        val muted = 0xFF9AAAC7.toInt()
        val blue = 0xFF3679EA.toInt()

        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(20))
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "Wi-Fi Lab"
            textSize = 27f
            setTextColor(white)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        outer.addView(title)

        val subtitle = TextView(this).apply {
            text = "Nearby network scanner · Android"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(3), 0, dp(18))
        }
        outer.addView(subtitle)

        val note = TextView(this).apply {
            text = "This app scans and displays nearby Wi-Fi networks only. It does not guess passwords or attempt to access networks."
            textSize = 13f
            setTextColor(0xFFE8D49D.toInt())
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(0xFF292416.toInt())
        }
        outer.addView(note)

        scanButton = Button(this).apply {
            text = "↻  Scan nearby Wi-Fi"
            isAllCaps = false
            setTextColor(-1)
            setBackgroundColor(blue)
        }
        val buttonParams = LinearLayout.LayoutParams(-1, dp(52)).apply {
            topMargin = dp(16)
            bottomMargin = dp(10)
        }
        outer.addView(scanButton, buttonParams)

        status = TextView(this).apply {
            text = "Waiting for permission…"
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(5), 0, dp(10))
        }
        outer.addView(status)

        val scroll = ScrollView(this)
        results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(results)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "Tip: Android may limit scan frequency. Turn on Location services and allow location permission if results are unavailable."
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(12), 0, 0)
        }
        outer.addView(footer)
        setContentView(outer)
    }

    private fun checkPermissionsAndScan() {
        val needed = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) {
            needed.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }
        val missing = needed.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), 100)
            return
        }
        if (!isLocationEnabled()) {
            status.text = "Turn on Location services, then scan again."
            Toast.makeText(this, "Location services are required by Android for Wi-Fi scan results.", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            return
        }
        beginScan()
    }

    private fun beginScan() {
        if (!wifi.isWifiEnabled) {
            status.text = "Wi-Fi is turned off. Turn it on, then scan again."
            startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
            return
        }
        status.text = "Scanning…"
        scanButton.isEnabled = false
        val started = try { wifi.startScan() } catch (_: SecurityException) { false }
        if (!started) {
            status.text = "Android did not start a fresh scan. Showing the latest available results."
            showResults(false)
        } else {
            status.text = "Scan requested. Waiting for Android…"
        }
        scanButton.postDelayed({ scanButton.isEnabled = true }, 2500)
    }

    private fun showResults(updated: Boolean) {
        val scanList: List<ScanResult> = try {
            wifi.scanResults ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
        results.removeAllViews()
        val sorted = scanList.sortedByDescending { it.level }
        status.text = if (sorted.isEmpty()) {
            "No networks returned. Check permissions, Location services and Wi-Fi, then retry."
        } else {
            "${sorted.size} networks found · " + if (updated) "fresh scan" else "latest cached scan"
        }

        if (sorted.isEmpty()) {
            addInfoCard("No scan results", "Try scanning again. Some Android devices throttle scans or require Location services to be enabled.")
            return
        }

        sorted.forEach { item ->
            val ssid = item.SSID?.takeIf { it.isNotBlank() } ?: "(Hidden network)"
            val capabilities = item.capabilities ?: "Security unknown"
            val security = when {
                capabilities.contains("WPA3", true) || capabilities.contains("SAE", true) -> "WPA3"
                capabilities.contains("WPA2", true) -> "WPA2"
                capabilities.contains("WPA", true) -> "WPA / WPA2"
                capabilities.contains("WEP", true) -> "WEP"
                capabilities.contains("ESS", true) && !capabilities.contains("WPA", true) -> "Open"
                else -> capabilities
            }
            val frequency = when {
                item.frequency in 2400..2500 -> "2.4 GHz"
                item.frequency in 4900..5900 -> "5 GHz"
                item.frequency in 5925..7125 -> "6 GHz"
                else -> "${item.frequency} MHz"
            }
            val signal = "${item.level} dBm · ${WifiManager.calculateSignalLevel(item.level, 5) + 1}/5"
            addInfoCard(ssid, "$security  ·  $frequency\nSignal: $signal\nBSSID: ${item.BSSID ?: "unavailable"}")
        }
    }

    private fun addInfoCard(name: String, detail: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(0xFF151F35.toInt())
        }
        val title = TextView(this).apply {
            text = name
            textSize = 16f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(0xFFEEF3FF.toInt())
        }
        val body = TextView(this).apply {
            text = detail
            textSize = 12f
            setTextColor(0xFF9AAAC7.toInt())
            setPadding(0, dp(5), 0, 0)
        }
        card.addView(title)
        card.addView(body)
        val params = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(9)
        }
        results.addView(card, params)
    }

    private fun isLocationEnabled(): Boolean {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return if (Build.VERSION.SDK_INT >= 28) lm.isLocationEnabled
        else lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
             lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    private fun registerScanReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(scanReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(scanReceiver, filter)
        }
        receiverRegistered = true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                checkPermissionsAndScan()
            } else {
                status.text = "Permission denied. Android requires location permission to show Wi-Fi scan results."
            }
        }
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            try { unregisterReceiver(scanReceiver) } catch (_: Exception) {}
            receiverRegistered = false
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
