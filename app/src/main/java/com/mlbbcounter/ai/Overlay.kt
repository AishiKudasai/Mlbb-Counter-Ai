package com.mlbbcounter.ai

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import kotlin.math.abs

class Overlay(private val context: Context, onToggle: () -> Unit, onClose: () -> Unit, onReview: () -> Unit) {
    private val wm = context.getSystemService(WindowManager::class.java)
    private val density = context.resources.displayMetrics.density
    private fun dp(v: Int) = (v * density).toInt()
    private val params = WindowManager.LayoutParams(
        -2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START; x = dp(180); y = dp(80) }
    private var attached = false
    private var wide = false

    val expanded get() = panel.visibility == View.VISIBLE
    private val root = FrameLayout(context)
    private val bubble = text("AI", 16f).apply {
        gravity = Gravity.CENTER
        background = box(dp(28).toFloat())
        layoutParams = FrameLayout.LayoutParams(dp(52), dp(52))
    }
    private val state = text("", 12f)
    private val toggle = button("Stop capture", onToggle)
    private val prefs = Prefs(context)
    private val tracker = text("No draft scan yet", 12f)
    private fun roleLabel() = "Role: ${prefs.role?.title ?: "tap to choose"}"
    private val panel = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = box(dp(12).toFloat())
        setPadding(dp(10), dp(8), dp(10), dp(8))
        visibility = View.GONE
    }

    init {
        val header = text("MLBB Counter AI  ✥", 14f)
        panel.addView(header)
        panel.addView(state)
        panel.addView(button("Review scan", onReview))
        panel.addView(tracker)
        lateinit var roleButton: Button
        roleButton = button(roleLabel()) {
            val roles = Role.entries
            prefs.role = roles[((prefs.role?.ordinal ?: -1) + 1) % roles.size]
            roleButton.text = roleLabel()
        }
        panel.addView(roleButton)
        panel.addView(toggle)
        panel.addView(button("Change size") { wide = !wide; size() })
        panel.addView(button("Minimize") { expand(false) })
        panel.addView(button("Close", onClose))
        size()
        root.addView(panel)
        root.addView(bubble)
        drag(header) {}
        drag(bubble) { expand(true) }
    }

    fun show() { if (!attached) { wm.addView(root, params); attached = true } }
    fun remove() { if (attached) { wm.removeView(root); attached = false } }

    fun draft(s: Summary) {
        tracker.text = "Enemy revealed: ${s.revealed}/5, hidden: ${s.hidden}\n" +
            "Enemies: ${s.enemies.joinToString().ifEmpty { "none identified" }}\n" +
            "Allies: ${s.allies.joinToString().ifEmpty { "none identified" }}"
    }

    fun status(message: String, capturing: Boolean) {
        state.text = message
        toggle.text = if (capturing) "Stop capture" else "Start capture"
        bubble.alpha = if (capturing) 1f else 0.5f
    }

    private fun expand(open: Boolean) {
        panel.visibility = if (open) View.VISIBLE else View.GONE
        bubble.visibility = if (open) View.GONE else View.VISIBLE
    }

    private fun size() {
        panel.layoutParams = FrameLayout.LayoutParams(dp(if (wide) 260 else 190), -2)
    }

    private fun drag(view: View, onTap: () -> Unit) {
        val slop = ViewConfiguration.get(context).scaledTouchSlop
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
        view.setOnTouchListener { _, e ->
            val dx = e.rawX - downX
            val dy = e.rawY - downY
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY; startX = params.x; startY = params.y; moved = false
                }
                MotionEvent.ACTION_MOVE -> if (moved || abs(dx) > slop || abs(dy) > slop) {
                    moved = true
                    params.x = startX + dx.toInt(); params.y = startY + dy.toInt()
                    wm.updateViewLayout(root, params)
                }
                MotionEvent.ACTION_UP -> if (!moved) onTap()
            }
            true
        }
    }

    private fun text(value: String, sp: Float) = TextView(context).apply {
        text = value; textSize = sp; setTextColor(Color.WHITE); setPadding(0, dp(4), 0, dp(4))
    }

    private fun button(label: String, action: () -> Unit) = Button(context).apply {
        text = label; isAllCaps = false; textSize = 12f
        setOnClickListener { action() }
    }

    private fun box(radius: Float) = GradientDrawable().apply {
        setColor(Color.parseColor("#E6161821"))
        setStroke(dp(1), Color.parseColor("#8B5CF6"))
        cornerRadius = radius
    }
}
