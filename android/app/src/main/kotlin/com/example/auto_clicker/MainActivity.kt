package com.example.auto_clicker

import android.content.Intent
import android.provider.Settings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "auto_clicker")
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "isEnabled" -> result.success(ClickerService.instance != null)
                    "openSettings" -> {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        result.success(null)
                    }
                    "show" -> {
                        val list = call.arguments<List<Map<String, Any>>>()!!.map {
                            Point(
                                (it["interval"] as Number).toLong(),
                                (it["hold"] as Number).toLong(),
                                (it["repeat"] as Number).toInt(),
                                it["randomize"] as Boolean
                            )
                        }
                        val service = ClickerService.instance
                        service?.show(list)
                        result.success(service != null)
                    }
                    else -> result.notImplemented()
                }
            }
    }
}
