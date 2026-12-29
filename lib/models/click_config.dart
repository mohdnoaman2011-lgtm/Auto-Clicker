import 'dart:convert';
import 'package:shared_preferences/shared_preferences.dart';

class ClickConfig {
  String name = 'الإعداد 1';
  int interval = 500, swipe = 300;
  int stopMode = 0; // 0 بلا حدود، 1 مدة، 2 دورات
  int seconds = 300, cycles = 10;

  Map<String, dynamic> toMap() => {
        'name': name, 'interval': interval, 'swipe': swipe,
        'stopMode': stopMode, 'seconds': seconds, 'cycles': cycles,
      };

  static ClickConfig fromMap(Map<String, dynamic> m) => ClickConfig()
    ..name = m['name']
    ..interval = m['interval']
    ..swipe = m['swipe']
    ..stopMode = m['stopMode']
    ..seconds = m['seconds']
    ..cycles = m['cycles'];

  static Future<ClickConfig> load(String key) async {
    final s = (await SharedPreferences.getInstance()).getString(key);
    return s == null ? ClickConfig() : fromMap(jsonDecode(s));
  }

  Future<void> save(String key) async => (await SharedPreferences.getInstance())
      .setString(key, jsonEncode(toMap()));

  static Future<Map<String, dynamic>> saved() async => jsonDecode(
      (await SharedPreferences.getInstance()).getString('saved') ?? '{}');

  static Future<void> writeSaved(Map<String, dynamic> all) async =>
      (await SharedPreferences.getInstance())
          .setString('saved', jsonEncode(all));
}
