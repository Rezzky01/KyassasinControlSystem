package com.kyassasin.control
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView
    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            BotImport.copyTreeIntoApp(this, uri)
            status.text = "Folder bot diimpor (uji awal)."
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 24); setBackgroundColor(0xFF101216.toInt()) }
        fun label(s: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
            text = s; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, 1); setPadding(0, 8, 0, 12)
        }
        root.addView(label("KYASSASIN",14f,0xFFBFC4CC.toInt(),true))
        root.addView(label("Control System",30f,Color.WHITE,true))
        root.addView(label("Standalone Node.js • Multi-bot manager",13f,0xFF9299A3.toInt()))
        status = label("Runtime belum dijalankan",14f,Color.WHITE); root.addView(status)
        fun button(title: String, click: () -> Unit) {
            root.addView(Button(this).apply { text=title; isAllCaps=false; setTextColor(0xFF17191D.toInt()); setBackgroundColor(0xFFC5C9CF.toInt()); setOnClickListener { click() } },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin=12 })
        }
        button("Pilih folder bot") { picker.launch(null) }
        button("Start background service") {
            startForegroundService(Intent(this, BotRuntimeService::class.java).setAction(BotRuntimeService.ACTION_START))
            status.text = "Service diminta berjalan."
        }
        button("Stop service") { stopService(Intent(this, BotRuntimeService::class.java)); status.text="Service dihentikan." }
        setContentView(root)
    }
}
