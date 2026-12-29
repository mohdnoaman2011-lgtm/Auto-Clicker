import 'package:flutter/services.dart';
import '../models/click_point.dart';

class NativeClicker {
  static const _channel = MethodChannel('auto_clicker');

  static Future<bool> isEnabled() async =>
      await _channel.invokeMethod<bool>('isEnabled') ?? false;

  static Future<void> openSettings() => _channel.invokeMethod('openSettings');

  static Future<void> show(List<ClickPoint> points) =>
      _channel.invokeMethod('show', [
        for (final p in points)
          {
            'interval': p.intervalMs,
            'hold': p.holdMs,
            'repeat': p.repeat,
            'randomize': p.randomize,
          }
      ]);
}
