import 'package:flutter/material.dart';
import '../models/click_point.dart';
import '../services/native_clicker.dart';
import '../widgets/glass.dart';
import 'points_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final points = <ClickPoint>[ClickPoint(position: const Offset(60, 80))];
  bool enabled = false;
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
    final value = await NativeClicker.isEnabled();
    if (mounted) setState(() => enabled = value);
  }

  Future<void> _openPoints() async {
    await Navigator.push(context,
        MaterialPageRoute(builder: (_) => PointsScreen(points: points)));
    setState(() {});
  }

  @override
  Widget build(BuildContext context) => GlassScaffold(
        title: 'النقر التلقائي',
        subtitle: enabled ? 'الخدمة جاهزة' : 'فعّل الخدمة أولاً',
        child: Column(children: [
          SettingRow('إذن إمكانية الوصول', enabled ? 'مفعّل' : 'تفعيل ‹',
              onTap: NativeClicker.openSettings),
          SettingRow('نقاط النقر', '${points.length} ‹', onTap: _openPoints),
          const Spacer(),
          GradientButton('إظهار الأزرار العائمة', onPressed: () async {
            await _refresh();
            if (!enabled) return NativeClicker.openSettings();
            await NativeClicker.show(points);
          }),
        ]),
      );
}
