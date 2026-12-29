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
import android.text.InputType
import org.json.JSONObject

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
    private var play: ImageView? = null
    private var panel: View? = null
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
            setPadding(dp(4), dp(6), dp(4), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F00A0A0A"))
                cornerRadius = dp(14).toFloat()
            }
        }
        fun button(icon: Int, name: String, action: () -> Unit) = ImageView(this).also {
            it.setImageResource(icon)
            it.setPadding(dp(9), dp(9), dp(9), dp(9))
            it.contentDescription = name
            it.setOnClickListener { action() }
            box.addView(it, LinearLayout.LayoutParams(dp(46), dp(46)))
        }
        play = button(R.drawable.ic_play, "تشغيل") { if (running) stop() else start() }
        if (mode == 2) {
            button(R.drawable.ic_add, "إضافة نقرة") { add(false) }
            button(R.drawable.ic_swipe, "إضافة سحب") { add(true) }
            button(R.drawable.ic_remove, "حذف") { removeLast() }
        }
        button(R.drawable.ic_settings, "الإعدادات") { openPanel() }
        val move = button(R.drawable.ic_move, "تحريك") {}
        wm.addView(box, params(0, dp(120)))
        drag(move, box)
        bar = box
        add(false)
    }

    private fun closePanel() {
        panel?.let { wm.removeView(it) }
        panel = null
    }

    private fun openPanel() {
        stop()
        closePanel()
        val ui = ContextThemeWrapper(this, android.R.style.Theme_Material)
        val form = LinearLayout(ui).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(20), dp(16), dp(20), dp(12))
        }
        fun title(value: String, size: Float = 18f, color: Int = Color.WHITE) =
            TextView(ui).also {
                it.text = value
                it.textSize = size
                it.setTextColor(color)
                form.addView(it)
            }
        fun input(value: String, type: Int) = EditText(ui).also {
            it.setText(value)
            it.inputType = type
            form.addView(it)
        }
        fun choices(names: List<String>, selected: Int) = RadioGroup(ui).also { group ->
            names.forEachIndexed { i, name ->
                group.addView(RadioButton(ui).apply { text = name; id = i + 1 })
            }
            group.check(selected + 1)
            form.addView(group)
        }
        val factors = longArrayOf(1, 1000, 60000)
        val unit = (config["unit"] as? Number)?.toInt() ?: 0
        val number = InputType.TYPE_CLASS_NUMBER

        title("الفاصل بين النقرات")
        title("الحد الأدنى 40 مللي ثانية", 13f, Color.parseColor("#FFAB00"))
        val interval = input("${num("interval") / factors[unit]}", number)
        val units = choices(listOf("مللي ثانية", "ثانية", "دقيقة"), unit)
        title("الإيقاف بعد")
        val stopAfter = choices(
            listOf("تشغيل بلا حدود", "مدة زمنية", "عدد الدورات"), num("stopMode").toInt())
        val sec = num("seconds")
        title("المدة (ساعة:دقيقة:ثانية)", 13f)
        val time = input(
            "%02d:%02d:%02d".format(java.util.Locale.US, sec / 3600, sec / 60 % 60, sec % 60),
            InputType.TYPE_CLASS_DATETIME)
        title("عدد الدورات", 13f)
        val cycles = input("${num("cycles")}", number)

        fun action(name: String, run: () -> Unit) = Button(ui).also {
            it.text = name
            it.setOnClickListener { run() }
            form.addView(it)
        }
        action("حفظ") {
            val u = units.checkedRadioButtonId - 1
            var value = interval.text.toString().toLongOrNull() ?: 100L
            value = value.coerceIn(if (u == 0) 40L else 1L, 3600000L)
            val seconds = time.text.toString().split(":")
                .fold(0L) { total, part -> total * 60 + (part.toLongOrNull() ?: 0L) }
            val changes = mapOf<String, Any>(
                "unit" to u,
                "stopMode" to stopAfter.checkedRadioButtonId - 1,
                "seconds" to seconds.coerceAtLeast(1L),
                "cycles" to (cycles.text.toString().toLongOrNull() ?: 1L).coerceAtLeast(1L))
            config = config + changes + ("interval" to value * factors[u])
            persist(changes + ("interval" to value))
            closePanel()
        }
        action("إلغاء") { closePanel() }
        action("إغلاق اللوحة") { hide() }
        action("إيقاف الخدمة") { hide(); instance = null; disableSelf() }

        val scroll = ScrollView(ui).apply {
            background = shape("#FF424242", 8)
            addView(form)
        }
        val lp = params(0, 0).apply {
            width = dp(320)
            height = (resources.displayMetrics.heightPixels * 0.8).toInt()
            gravity = Gravity.CENTER
            flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND
            dimAmount = 0.6f
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }
        wm.addView(scroll, lp)
        panel = scroll
    }

    // يحفظ في نفس مخزن shared_preferences الذي يقرأه Flutter
    private fun persist(changes: Map<String, Any>) {
        val prefs = getSharedPreferences("FlutterSharedPreferences", MODE_PRIVATE)
        val key = "flutter.config$mode"
        val base = prefs.getString(key, null)?.let { JSONObject(it) } ?: JSONObject().also { j ->
            listOf("name", "swipe").forEach { j.put(it, config[it]) }
        }
        changes.forEach { base.put(it.key, it.value) }
        prefs.edit().putString(key, base.toString()).apply()
    }

    fun hide() {
        closePanel()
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
        play?.setImageResource(R.drawable.ic_pause)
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
        play?.setImageResource(R.drawable.ic_play)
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
