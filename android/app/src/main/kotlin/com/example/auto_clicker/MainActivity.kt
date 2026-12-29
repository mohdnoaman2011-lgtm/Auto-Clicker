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
                    "activeMode" -> result.success(ClickerService.instance?.mode ?: 0)
                    "hide" -> {
                        ClickerService.instance?.hide()
                        result.success(null)
                    }
                    "show" -> {
                        ClickerService.instance?.show(call.arguments<Map<String, Any>>()!!)
                        result.success(null)
                    }
                    else -> result.notImplemented()
                }
            }
    }
}
