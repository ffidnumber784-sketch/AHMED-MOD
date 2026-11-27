package com.ahmedmod.kernel

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var selected: TextView
    private lateinit var log: TextView
    private var selectedUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16,24,32)
        window.navigationBarColor = android.graphics.Color.rgb(16,24,32)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 24)
            setBackgroundColor(android.graphics.Color.rgb(16,24,32))
        }
        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 8, 0, 8)
            }
        val white = android.graphics.Color.WHITE
        val muted = android.graphics.Color.rgb(177,192,204)
        val green = android.graphics.Color.rgb(66,211,146)

        root.addView(text("AHMED MOD", 30f, white, true))
        root.addView(text("UNIVERSAL KERNEL DRIVER MANAGER", 12f, green, true))
        root.addView(text("Device information", 18f, white, true))
        status = text("", 14f, muted)
        root.addView(status)
        root.addView(text("Supported kernel targets: 5.10 • 5.15 • 6.1 • 6.6 • 6.12", 13f, muted))
        root.addView(text("Module file", 18f, white, true))

        selected = text("No .ko or .kpm file selected", 14f, muted)
        root.addView(selected)
        val pick = Button(this).apply {
            text = "SELECT MODULE (.ko / .kpm)"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                        "application/octet-stream", "application/x-sharedlib", "*/*"
                    ))
                }
                startActivityForResult(intent, 100)
            }
        }
        root.addView(pick)

        root.addView(text("Compatibility & safety", 18f, white, true))
        root.addView(text(
            "This first build detects device/kernel details and lets you select a module. " +
            "It does NOT load or install kernel modules. A matching kernel version alone " +
            "does not prove compatibility; ABI, symbols, configuration and signing policies matter.",
            13f, muted
        ))
        val refresh = Button(this).apply {
            text = "REFRESH DEVICE STATUS"
            setOnClickListener { refreshStatus() }
        }
        root.addView(refresh)
        log = text("Status: ready", 13f, green)
        root.addView(log)
        root.addView(text("Root manager integration: detection interface planned. " +
            "APatch KPM and Linux .ko use different loading mechanisms. Flokpatch support " +
            "requires its documented API before integration.", 12f, muted))

        setContentView(ScrollView(this).apply { addView(root) })
        refreshStatus()
    }

    private fun readKernel(): String {
        return try {
            BufferedReader(InputStreamReader(java.io.FileInputStream("/proc/version"))).use {
                it.readLine()?.take(240) ?: System.getProperty("os.version", "Unknown")
            }
        } catch (_: Exception) { System.getProperty("os.version", "Unknown") }
    }

    private fun refreshStatus() {
        val kernel = System.getProperty("os.version", "Unknown")
        val versionLine = readKernel()
        val arch = Build.SUPPORTED_ABIS.joinToString()
        val rootCheck = try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val output = p.inputStream.bufferedReader().readText()
            p.waitFor()
            if (p.exitValue() == 0 && output.contains("uid=0")) "Root shell available" else "Root not confirmed"
        } catch (_: Exception) { "Root not confirmed" }

        val manager = detectManager()
        status.text = "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "Kernel: $kernel\nABI: $arch\n$rootCheck\nRoot manager hint: $manager"
        log.text = "Detection refreshed. No driver was loaded."
    }

    private fun detectManager(): String {
        val props = listOf("ro.apatch.version", "persist.apatch.version", "ro.boot.apatch")
        for (key in props) {
            try {
                val p = Runtime.getRuntime().exec(arrayOf("getprop", key))
                val value = p.inputStream.bufferedReader().readText().trim()
                p.waitFor()
                if (value.isNotBlank()) return "Possible APatch ($key)"
            } catch (_: Exception) {}
        }
        return "Not identified (manual verification needed)"
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            selectedUri = data?.data
            selected.text = selectedUri?.lastPathSegment ?: "Module selected"
            log.text = "File selected only. Compatibility has not been verified."
        }
    }
}
