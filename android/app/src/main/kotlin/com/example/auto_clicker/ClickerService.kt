package com.example.auto_clicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.widget.*

class Target(val from: TextView, val to: TextView?)

class ClickerService : AccessibilityService() {
    companion object { var instance: ClickerService? = null }

    var mode = 0
        private set
    private var config: Map<String, Any> = emptyMap()
    private val handler = Handler(Looper.getMainLooper())
    private val wm by lazy { getSystemService(WINDOW_SERVICE) as WindowManager }
    private val targets = mutableListOf<Target>()
    private var bar: LinearLayout? = null
    private var play: TextView? = null
    private var running = false
    private var run = 0

    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { stop() }
    override fun onDestroy() { hide(); instance = null; super.onDestroy() }

    private fun num(key: String) = (config[key] as Number).toLong()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun params(x: Int, y: Int) = WindowManager.LayoutParams(
        -2, -2,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.LEFT; this.x = x; this.y = y }

    private fun shape(color: String, radius: Int) = GradientDrawable().apply {
        setColor(Color.parseColor(color))
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(2), Color.WHITE)
    }

    private fun drag(handle: View, window: View) {
        var dx = 0f
        var dy = 0f
        handle.setOnTouchListener { _, e ->
            val lp = window.layoutParams as WindowManager.LayoutParams
            if (e.action == MotionEvent.ACTION_DOWN) {
                dx = lp.x - e.rawX
                dy = lp.y - e.rawY
            } else if (e.action == MotionEvent.ACTION_MOVE) {
                lp.x = (e.rawX + dx).toInt()
                lp.y = (e.rawY + dy).toInt()
                wm.updateViewLayout(window, lp)
            }
            true
        }
    }

    private fun label(value: String, size: Int) = TextView(this).apply {
        text = value
        textSize = 20f
        gravity = Gravity.CENTER
        width = dp(size)
        height = dp(size)
    }

    private fun marker(value: String, x: Int, y: Int) = label(value, 48).apply {
        setTextColor(Color.WHITE)
        background = shape("#CC0369A1", 24)
        wm.addView(this, params(x, y))
        drag(this, this)
    }

    private fun add(swipe: Boolean) {
        stop()
        val n = targets.size + 1
        val x = dp(100 + (n % 4) * 50)
        val y = dp(180 + (n % 6) * 60)
        val from = marker(if (mode == 1) "◎" else "$n", x, y)
        targets.add(Target(from, if (swipe) marker("$n▸", x, y + dp(120)) else null))
    }

    private fun removeLast() {
        stop()
        val t = targets.removeLastOrNull() ?: return
        wm.removeView(t.from)
        t.to?.let { wm.removeView(it) }
    }

    fun show(map: Map<String, Any>) {
        hide()
        config = map
        mode = num("mode").toInt()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape("#EEF0F9FF", 24)
        }
        fun button(icon: String, name: String, action: () -> Unit) = label(icon, 48).also {
            it.setTextColor(Color.parseColor("#0369A1"))
            it.contentDescription = name
            it.setOnClickListener { action() }
            box.addView(it)
        }
        play = button("▶", "تشغيل") { if (running) stop() else start() }
        if (mode == 2) {
            button("＋", "إضافة نقرة") { add(false) }
            button("↝", "إضافة سحب") { add(true) }
            button("－", "حذف") { removeLast() }
        }
        button("⚙", "الإعدادات") {
            hide()
            packageManager.getLaunchIntentForPackage(packageName)?.let {
                startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
        val move = button("✥", "تحريك") {}
        button("✕", "إغلاق") { hide() }
        button("⏻", "إيقاف الخدمة") { hide(); instance = null; disableSelf() }
        wm.addView(box, params(0, dp(120)))
        drag(move, box)
        bar = box
        add(false)
    }

    fun hide() {
        stop()
        while (targets.isNotEmpty()) removeLast()
        bar?.let { wm.removeView(it) }
        bar = null
        mode = 0
    }

    private fun setTouchable(on: Boolean) =
        targets.flatMap { listOfNotNull(it.from, it.to) }.forEach {
            val lp = it.layoutParams as WindowManager.LayoutParams
            val flag = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            lp.flags = if (on) lp.flags and flag.inv() else lp.flags or flag
            wm.updateViewLayout(it, lp)
        }

    private fun start() {
        if (targets.isEmpty()) return
        running = true
        play?.text = "⏸"
        setTouchable(false)
        val id = ++run
        handler.postDelayed({ step(id, 0, 0) }, 300)
        if (num("stopMode") == 1L) {
            handler.postDelayed({ if (id == run) stop() }, num("seconds") * 1000)
        }
    }

    private fun stop() {
        running = false
        run++
        handler.removeCallbacksAndMessages(null)
        play?.text = "▶"
        setTouchable(true)
    }

    private fun center(v: View): Pair<Float, Float> {
        val at = IntArray(2).also { v.getLocationOnScreen(it) }
        return Pair(
            (at[0] + v.width / 2).coerceAtLeast(0).toFloat(),
            (at[1] + v.height / 2).coerceAtLeast(0).toFloat()
        )
    }

    private fun step(id: Int, i: Int, cycles: Int) {
        if (id != run) return
        val t = targets[i]
        val path = Path()
        val a = center(t.from)
        path.moveTo(a.first, a.second)
        t.to?.let { val b = center(it); path.lineTo(b.first, b.second) }
        val duration = if (t.to == null) 10L else num("swipe")
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()
        val sent = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(g: GestureDescription?) {
                if (id != run) return
                val next = (i + 1) % targets.size
                val done = if (next == 0) cycles + 1 else cycles
                if (num("stopMode") == 2L && done >= num("cycles")) stop()
                else handler.postDelayed({ step(id, next, done) }, num("interval"))
            }
            override fun onCancelled(g: GestureDescription?) {
                if (id == run) stop()
            }
        }, null)
        if (!sent) stop()
    }
}
