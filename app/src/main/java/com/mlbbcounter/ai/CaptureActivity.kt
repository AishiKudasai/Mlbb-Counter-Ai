package com.mlbbcounter.ai

import android.Manifest
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult

/** Invisible screen that collects permissions, then hands the capture consent to the service. */
class CaptureActivity : ComponentActivity() {
    private val consent = registerForActivityResult(StartActivityForResult()) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            startForegroundService(
                Intent(this, OverlayService::class.java)
                    .putExtra("code", result.resultCode).putExtra("data", data)
            )
        } else toast("Screen capture was not allowed")
        finish()
    }
    // Capture still works if notifications are refused.
    private val notify = registerForActivityResult(RequestPermission()) { askCapture() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        if (!Settings.canDrawOverlays(this)) {
            toast("Allow display over other apps, then start again")
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            finish()
        } else if (Build.VERSION.SDK_INT >= 33) notify.launch(Manifest.permission.POST_NOTIFICATIONS)
        else askCapture()
    }

    private fun askCapture() =
        consent.launch(getSystemService(MediaProjectionManager::class.java).createScreenCaptureIntent())

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}
