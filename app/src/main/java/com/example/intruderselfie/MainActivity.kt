package com.example.intruderselfie

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var status: TextView
    private val admin by lazy { ComponentName(this, AdminReceiver::class.java) }
    private val dpm by lazy { getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48) }
        status = TextView(this).apply { textSize = 18f }
        val b1 = Button(this).apply { text = "1. Allow camera & notifications"; setOnClickListener { askPerms() } }
        val b2 = Button(this).apply { text = "2. Enable device admin"; setOnClickListener { enableAdmin() } }
        val b3 = Button(this).apply { text = "Test capture now"; setOnClickListener {
            ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, CaptureService::class.java)) } }
        val info = TextView(this).apply {
            text = "Photos are saved in Gallery > Pictures > Intruders after a wrong PIN/pattern/password."
            setPadding(0, 32, 0, 0) }
        listOf(status, b1, b2, b3, info).forEach { root.addView(it) }
        setContentView(root)
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val cam = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        status.text = "Camera permission: ${if (cam) "OK" else "MISSING"}\nDevice admin: ${if (dpm.isAdminActive(admin)) "ON" else "OFF"}"
    }

    private fun askPerms() = ActivityCompat.requestPermissions(
        this, arrayOf(Manifest.permission.CAMERA, Manifest.permission.POST_NOTIFICATIONS), 1)

    private fun enableAdmin() = startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
        putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Needed to detect wrong unlock attempts.")
    })
}
