import 'package:flutter/material.dart';
import '../models/click_point.dart';
import '../theme/app_theme.dart';
import '../widgets/glass.dart';
import 'settings_screen.dart';

class PointsScreen extends StatefulWidget {
  const PointsScreen({super.key, required this.points});

  final List<ClickPoint> points;

  @override
  State<PointsScreen> createState() => _PointsScreenState();
}

class _PointsScreenState extends State<PointsScreen> {
  List<ClickPoint> get points => widget.points;

  Future<void> _edit(int i) async {
    await Navigator.push(
        context,
        MaterialPageRoute(
            builder: (_) => SettingsScreen(point: points[i], number: i + 1)));
    setState(() {});
  }

  @override
  Widget build(BuildContext context) => GlassScaffold(
        title: 'تحديد النقاط',
        subtitle: 'اسحب النقطة، واضغط عليها لضبطها',
        child: Column(children: [
          Expanded(
            child: GlassCard(
              radius: 28,
              child: LayoutBuilder(
                builder: (_, box) => Stack(children: [
                  for (var i = 0; i < points.length; i++)
                    Positioned(
                      left: points[i].position.dx,
                      top: points[i].position.dy,
                      child: GestureDetector(
                        onTap: () => _edit(i),
                        onPanUpdate: (d) => setState(() {
                          final p = points[i].position + d.delta;
                          points[i].position = Offset(
                              p.dx.clamp(0, box.maxWidth - 52),
                              p.dy.clamp(0, box.maxHeight - 52));
                        }),
                        child: CircleAvatar(
                          radius: 26,
                          backgroundColor: AppColors.accent,
                          foregroundColor: Colors.white,
                          child: Text('${i + 1}'),
                        ),
                      ),
                    ),
                ]),
              ),
            ),
          ),
          Row(mainAxisAlignment: MainAxisAlignment.center, children: [
            TextButton.icon(
              onPressed: () => setState(() => points.add(
                  ClickPoint(position: Offset(40.0 + points.length % 5 * 50, 160)))),
              icon: const Icon(Icons.add),
              label: const Text('إضافة'),
            ),
            TextButton.icon(
              onPressed:
                  points.isEmpty ? null : () => setState(points.removeLast),
              icon: const Icon(Icons.delete_outline),
              label: const Text('حذف الأخيرة'),
            ),
          ]),
          GradientButton('حفظ الإعداد', onPressed: () => Navigator.pop(context)),
        ]),
      );
}
