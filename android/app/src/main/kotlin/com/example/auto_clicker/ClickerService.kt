package com.example.auto_clicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.widget.*
import kotlin.random.Random

data class Point(val interval: Long, val hold: Long, val repeat: Int, val randomize: Boolean)

class ClickerService : AccessibilityService() {
    companion object { var instance: ClickerService? = null }

    private val handler = Handler(Looper.getMainLooper())
    private val wm by lazy { getSystemService(WINDOW_SERVICE) as WindowManager }
    private val markers = mutableListOf<View>()
    private var bar: View? = null
    private var toggle: Button? = null
    private var points = listOf<Point>()
    private var running = false
    private var run = 0 // يمنع استمرار دورة قديمة بعد الإيقاف

    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() = stop()
    override fun onDestroy() { hide(); instance = null; super.onDestroy() }

    private fun params(x: Int, y: Int) = WindowManager.LayoutParams(
        -2, -2,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.LEFT; this.x = x; this.y = y }

    fun show(list: List<Point>) {
        hide()
        points = list
        val size = (52 * resources.displayMetrics.density).toInt()
        list.indices.forEach { i ->
            val v = TextView(this).apply {
                text = "${i + 1}"
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                width = size
                height = size
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#CC0369A1"))
                    setStroke(6, Color.WHITE)
                }
            }
            val lp = params(150 + (i % 4) * 160, 500 + (i / 4) * 180)
            var dx = 0f
            var dy = 0f
            v.setOnTouchListener { _, e ->
                if (e.action == MotionEvent.ACTION_DOWN) {
                    dx = lp.x - e.rawX
                    dy = lp.y - e.rawY
                } else if (e.action == MotionEvent.ACTION_MOVE) {
                    lp.x = (e.rawX + dx).toInt()
                    lp.y = (e.rawY + dy).toInt()
                    wm.updateViewLayout(v, lp)
                }
                true
            }
            wm.addView(v, lp)
            markers.add(v)
        }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        toggle = Button(this).apply {
            text = "تشغيل"
            setOnClickListener { if (running) stop() else start() }
        }
        box.addView(toggle)
        box.addView(Button(this).apply {
            text = "إغلاق"
            setOnClickListener { hide() }
        })
        wm.addView(box, params(0, 200))
        bar = box
    }

    fun hide() {
        stop()
        markers.forEach { wm.removeView(it) }
        markers.clear()
        bar?.let { wm.removeView(it) }
        bar = null
    }

    // أثناء التشغيل تمر اللمسات عبر العلامات حتى تصل للتطبيق تحتها
    private fun setTouchable(on: Boolean) = markers.forEach {
        val lp = it.layoutParams as WindowManager.LayoutParams
        val flag = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        lp.flags = if (on) lp.flags and flag.inv() else lp.flags or flag
        wm.updateViewLayout(it, lp)
    }

    private fun start() {
        if (points.isEmpty()) return
        running = true
        toggle?.text = "إيقاف"
        setTouchable(false)
        val id = ++run
        handler.postDelayed({ step(id, 0, IntArray(points.size)) }, 300)
    }

    private fun stop() {
        running = false
        run++
        handler.removeCallbacksAndMessages(null)
        toggle?.text = "تشغيل"
        setTouchable(true)
    }

    private fun step(id: Int, from: Int, done: IntArray) {
        if (id != run) return
        val i = points.indices.map { (from + it) % points.size }
            .firstOrNull { points[it].repeat == 0 || done[it] < points[it].repeat }
            ?: return stop()
        val p = points[i]
        val v = markers[i]
        val at = IntArray(2).also { v.getLocationOnScreen(it) }
        fun jitter() = if (p.randomize) Random.nextInt(-12, 13) else 0
        val path = Path().apply {
            moveTo(
                (at[0] + v.width / 2 + jitter()).coerceAtLeast(0).toFloat(),
                (at[1] + v.height / 2 + jitter()).coerceAtLeast(0).toFloat()
            )
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, p.hold))
            .build()
        val sent = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(g: GestureDescription?) {
                if (id != run) return
                done[i]++
                handler.postDelayed({ step(id, i + 1, done) }, p.interval)
            }
            override fun onCancelled(g: GestureDescription?) {
                if (id == run) stop()
            }
        }, null)
        if (!sent) stop()
    }
}
