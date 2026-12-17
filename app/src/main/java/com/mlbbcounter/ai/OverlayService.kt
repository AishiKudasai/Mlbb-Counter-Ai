package com.mlbbcounter.ai

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import android.util.DisplayMetrics
import android.view.Display

class OverlayService : Service() {
    private lateinit var overlay: Overlay
    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null
    private var reader: ImageReader? = null
    private val handler = Handler(Looper.getMainLooper())
    private var frames = 0
    private var lastUpdate = 0L
    private val library by lazy { Library(this) }
    private var libraryLoaded = 0L

    override fun onBind(intent: Intent?) = null

    override fun onCreate() {
        super.onCreate()
        overlay = Overlay(this, onToggle = ::toggle, onClose = ::stopSelf, onReview = ::review)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP || intent == null) { stopSelf(); return START_NOT_STICKY }
        val data = intent.getParcelableExtra<Intent>("data") ?: return START_NOT_STICKY
        // Android 14 requires the foreground service to start before getMediaProjection.
        if (Build.VERSION.SDK_INT >= 29)
            startForeground(1, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        else startForeground(1, notification())
        stopCapture()
        overlay.show()
        startCapture(intent.getIntExtra("code", 0), data)
        return START_NOT_STICKY
    }

    private fun startCapture(code: Int, data: Intent) {
        val p = getSystemService(MediaProjectionManager::class.java).getMediaProjection(code, data) ?: return
        projection = p
        p.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() { if (projection === p) stopCapture() }
            override fun onCapturedContentResize(width: Int, height: Int) = resize(width, height)
        }, handler)
        val m = metrics()
        reader = newReader(m.widthPixels, m.heightPixels)
        display = p.createVirtualDisplay(
            "mlbb", m.widthPixels, m.heightPixels, m.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader!!.surface, null, handler
        )
        frames = 0
        overlay.status("Capturing, waiting for frames", true)
    }

    private fun newReader(w: Int, h: Int) = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2).apply {
        setOnImageAvailableListener({ r ->
            // Frames are released at once. Nothing is saved or uploaded. Recognition plugs in here.
            r.acquireLatestImage()?.use {
                frames++
                val now = SystemClock.elapsedRealtime()
                if (now - lastUpdate >= 1000) {
                    lastUpdate = now
                    overlay.status("Capturing ${it.width}×${it.height}, $frames frames", true)
                    // An open panel would cover portraits, so keep the last clean scan.
                    if (!overlay.expanded && it.width > it.height) scan(it)
                }
            }
        }, handler)
    }

    private fun scan(image: android.media.Image) {
        val plane = image.planes[0]
        val full = android.graphics.Bitmap.createBitmap(
            plane.rowStride / plane.pixelStride, image.height, android.graphics.Bitmap.Config.ARGB_8888
        )
        full.copyPixelsFromBuffer(plane.buffer)
        val screen = android.graphics.Bitmap.createBitmap(full, 0, 0, image.width, image.height)
        // Reload now and then to pick up newly labelled heroes.
        val now = SystemClock.elapsedRealtime()
        val current = if (now - libraryLoaded > 5000) Library(this).also { libraryLoaded = now; cached = it }
        else cached ?: library
        Draft.latest = Draft.scan(screen, current)
        overlay.draft(Draft.latest.summary())
    }

    private var cached: Library? = null

    private fun review() {
        Draft.review = Draft.latest
        startActivity(Intent(this, ReviewActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }

    private fun resize(w: Int, h: Int) {
        val d = display ?: return
        val old = reader ?: return
        if (w == old.width && h == old.height) return
        val next = newReader(w, h)
        d.resize(w, h, metrics().densityDpi)
        d.surface = next.surface
        reader = next
        old.close()
    }

    // Android 14+ reports size changes through the projection callback instead.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (Build.VERSION.SDK_INT < 34) metrics().let { resize(it.widthPixels, it.heightPixels) }
    }

    private fun metrics() = DisplayMetrics().also {
        getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(it)
    }

    private fun toggle() {
        if (projection != null) stopCapture()
        else startActivity(Intent(this, CaptureActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun stopCapture() {
        val p = projection
        projection = null
        display?.release(); display = null
        reader?.close(); reader = null
        p?.stop()
        overlay.status("Capture stopped", false)
    }

    private fun notification(): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("capture", "Screen capture", NotificationManager.IMPORTANCE_LOW)
        )
        val stop = PendingIntent.getService(
            this, 0, Intent(this, OverlayService::class.java).setAction(STOP), PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, "capture")
            .setSmallIcon(R.drawable.ic_app)
            .setContentTitle("MLBB Counter AI is running")
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .build()
    }

    override fun onDestroy() {
        stopCapture()
        overlay.remove()
        super.onDestroy()
    }

    private companion object { const val STOP = "stop" }
}
