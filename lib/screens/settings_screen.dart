import 'package:flutter/material.dart';
import '../models/click_point.dart';
import '../widgets/glass.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key, required this.point, required this.number});

  final ClickPoint point;
  final int number;

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  ClickPoint get p => widget.point;

  // كل ضغطة تنتقل إلى القيمة التالية
  int _next(List<int> options, int current) =>
      options[(options.indexOf(current) + 1) % options.length];

  @override
  Widget build(BuildContext context) => GlassScaffold(
        title: 'إعدادات النقطة',
        subtitle: 'النقطة ${widget.number}',
        child: Column(children: [
          SettingRow('الفاصل الزمني', '${p.intervalMs} مللي ثانية',
              onTap: () => setState(() =>
                  p.intervalMs = _next([100, 250, 500, 1000], p.intervalMs))),
          SettingRow('مدة الضغط', '${p.holdMs} مللي ثانية',
              onTap: () =>
                  setState(() => p.holdMs = _next([10, 50, 100], p.holdMs))),
          SettingRow('عدد التكرارات', p.repeat == 0 ? 'بلا حدود' : '${p.repeat}',
              onTap: () =>
                  setState(() => p.repeat = _next([0, 10, 100], p.repeat))),
          SettingRow('تغيير عشوائي للموقع', p.randomize ? 'مفعّل' : 'متوقف',
              onTap: () => setState(() => p.randomize = !p.randomize)),
          const Spacer(),
          GradientButton('تم', onPressed: () => Navigator.pop(context)),
        ]),
      );
}
