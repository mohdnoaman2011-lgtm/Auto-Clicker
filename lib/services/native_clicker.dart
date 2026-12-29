import 'package:flutter/services.dart';
import '../models/click_config.dart';

class NativeClicker {
  static const _c = MethodChannel('auto_clicker');

  static Future<bool> isEnabled() async =>
      await _c.invokeMethod<bool>('isEnabled') ?? false;
  static Future<int> activeMode() async =>
      await _c.invokeMethod<int>('activeMode') ?? 0;
  static Future<void> openSettings() => _c.invokeMethod('openSettings');
  static Future<void> hide() => _c.invokeMethod('hide');
  static Future<void> show(int mode, ClickConfig config) =>
      _c.invokeMethod('show', {...config.toMap(), 'mode': mode});
}
