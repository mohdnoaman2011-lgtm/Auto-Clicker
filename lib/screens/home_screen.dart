import 'package:flutter/material.dart';
import '../models/click_config.dart';
import '../services/native_clicker.dart';
import '../widgets/glass.dart';
import 'settings_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  bool enabled = false;
  int active = 0;
  late final AppLifecycleListener _listener;

  @override
  void initState() {
    super.initState();
    _listener = AppLifecycleListener(onResume: _refresh);
    _refresh();
  }

  @override
  void dispose() {
    _listener.dispose();
    super.dispose();
  }

  Future<void> _refresh() async {
    final e = await NativeClicker.isEnabled();
    final a = await NativeClicker.activeMode();
    if (mounted) setState(() {
      enabled = e;
      active = a;
    });
  }

  Future<void> _toggle(int mode) async {
    await _refresh();
    if (!enabled) return NativeClicker.openSettings();
    if (active == mode) {
      await NativeClicker.hide();
    } else {
      await NativeClicker.show(mode, await ClickConfig.load('config$mode'));
    }
    await _refresh();
  }

  void _open(Widget page) =>
      Navigator.push(context, MaterialPageRoute(builder: (_) => page));

  void _help(String text) => showDialog(
      context: context,
      builder: (_) =>
          AlertDialog(title: const Text('التعليمات'), content: Text(text)));

  List<Widget> _section(int mode, String title, String help) => [
        Padding(
          padding: const EdgeInsets.symmetric(vertical: 8),
          child: Text(title,
              style:
                  const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
        ),
        SettingRow('الإعدادات', '⚙',
            onTap: () => _open(SettingsScreen(mode: mode))),
        SettingRow('التعليمات', 'ⓘ', onTap: () => _help(help)),
        GradientButton(active == mode ? 'تعطيل' : 'تفعيل',
            onPressed: () => _toggle(mode)),
        const SizedBox(height: 16),
      ];

  @override
  Widget build(BuildContext context) => GlassScaffold(
        title: 'النقر التلقائي',
        subtitle: enabled ? 'الخدمة جاهزة' : 'فعّل الخدمة أولاً',
        child: ListView(children: [
          ..._section(1, 'وضع النقطة الواحدة',
              'اسحب العلامة إلى المكان المطلوب ثم اضغط ▶.'),
          ..._section(2, 'وضع النقاط المتعددة',
              '＋ لإضافة نقرة، ↝ لإضافة سحب من العلامة إلى نهايتها ▸، － للحذف.'),
          SettingRow('إذن إمكانية الوصول', enabled ? 'مفعّل' : 'تفعيل ‹',
              onTap: NativeClicker.openSettings),
        ]),
      );
}
