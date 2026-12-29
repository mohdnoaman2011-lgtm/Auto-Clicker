import 'package:flutter/material.dart';
import '../models/click_config.dart';
import '../widgets/glass.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key, required this.mode});

  final int mode;

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  ClickConfig? c;

  @override
  void initState() {
    super.initState();
    ClickConfig.load('config${widget.mode}')
        .then((v) => setState(() => c = v));
  }

  Widget _field(String label, String value, ValueChanged<String> onChanged,
          {bool number = true}) =>
      Padding(
        padding: const EdgeInsets.only(bottom: 12),
        child: GlassCard(
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 6),
            child: TextFormField(
              key: ValueKey('$label${identityHashCode(c)}'),
              initialValue: value,
              keyboardType: number ? TextInputType.number : null,
              decoration: InputDecoration(labelText: label),
              onChanged: onChanged,
            ),
          ),
        ),
      );

  Widget _stop(int v, String label) => SettingRow(
      label, c!.stopMode == v ? '◉' : '○',
      onTap: () => setState(() => c!.stopMode = v));

  Future<void> _load() async {
    final all = await ClickConfig.saved();
    if (!mounted) return;
    final name = await showDialog<String>(
      context: context,
      builder: (d) => SimpleDialog(title: const Text('الإعدادات المحفوظة'), children: [
        if (all.isEmpty)
          const Padding(padding: EdgeInsets.all(24), child: Text('لا يوجد')),
        for (final k in all.keys)
          SimpleDialogOption(
              onPressed: () => Navigator.pop(d, k), child: Text(k)),
      ]),
    );
    if (name != null) setState(() => c = ClickConfig.fromMap(all[name]));
  }

  Future<void> _save() async {
    c!.interval = c!.interval.clamp(50, 3600000);
    c!.swipe = c!.swipe.clamp(50, 10000);
    await c!.save('config${widget.mode}');
    final all = await ClickConfig.saved();
    all[c!.name] = c!.toMap();
    await ClickConfig.writeSaved(all);
    if (mounted) Navigator.pop(context);
  }

  @override
  Widget build(BuildContext context) => GlassScaffold(
        title: 'الإعدادات',
        subtitle: widget.mode == 1 ? 'النقطة الواحدة' : 'النقاط المتعددة',
        child: c == null
            ? const Center(child: CircularProgressIndicator())
            : ListView(children: [
                _field('اسم الإعداد', c!.name, (v) => c!.name = v,
                    number: false),
                SettingRow('تحميل إعداد محفوظ', '‹', onTap: _load),
                _field('الفاصل الزمني (مللي ثانية)', '${c!.interval}',
                    (v) => c!.interval = int.tryParse(v) ?? 500),
                if (widget.mode == 2)
                  _field('مدة السحب (مللي ثانية)', '${c!.swipe}',
                      (v) => c!.swipe = int.tryParse(v) ?? 300),
                const Text('الإيقاف بعد'),
                const SizedBox(height: 8),
                _stop(0, 'تشغيل بلا حدود'),
                _stop(1, 'مدة زمنية'),
                if (c!.stopMode == 1)
                  _field('المدة بالثواني', '${c!.seconds}',
                      (v) => c!.seconds = int.tryParse(v) ?? 300),
                _stop(2, 'عدد الدورات'),
                if (c!.stopMode == 2)
                  _field('الدورات', '${c!.cycles}',
                      (v) => c!.cycles = int.tryParse(v) ?? 10),
                GradientButton('حفظ', onPressed: _save),
              ]),
      );
}
