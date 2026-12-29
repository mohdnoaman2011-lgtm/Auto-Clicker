import 'dart:ui';
import 'package:flutter/material.dart';
import '../theme/app_theme.dart';

class GlassScaffold extends StatelessWidget {
  const GlassScaffold(
      {super.key, required this.title, required this.subtitle, required this.child});

  final String title, subtitle;
  final Widget child;

  @override
  Widget build(BuildContext context) => Scaffold(
        body: DecoratedBox(
          decoration: const BoxDecoration(
            gradient: LinearGradient(
              begin: Alignment.topRight,
              end: Alignment.bottomLeft,
              colors: [AppColors.skyLight, AppColors.bg, AppColors.skyLight],
            ),
          ),
          child: SafeArea(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Row(children: [
                    if (Navigator.canPop(context)) const BackButton(),
                    Text(title,
                        style: const TextStyle(
                            fontSize: 28, fontWeight: FontWeight.bold)),
                  ]),
                  Text(subtitle),
                  const SizedBox(height: 16),
                  Expanded(child: child),
                ],
              ),
            ),
          ),
        ),
      );
}

class GlassCard extends StatelessWidget {
  const GlassCard({super.key, required this.child, this.radius = 20});

  final Widget child;
  final double radius;

  @override
  Widget build(BuildContext context) => ClipRRect(
        borderRadius: BorderRadius.circular(radius),
        child: BackdropFilter(
          filter: ImageFilter.blur(sigmaX: 20, sigmaY: 20),
          child: Material(
            color: Colors.white.withValues(alpha: .55),
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(radius),
              side: const BorderSide(color: Colors.white),
            ),
            child: child,
          ),
        ),
      );
}

class SettingRow extends StatelessWidget {
  const SettingRow(this.label, this.value, {super.key, this.onTap});

  final String label, value;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) => Padding(
        padding: const EdgeInsets.only(bottom: 12),
        child: GlassCard(
          child: ListTile(
            onTap: onTap,
            title: Text(label, style: const TextStyle(fontWeight: FontWeight.bold)),
            trailing: Text(value,
                style: const TextStyle(color: AppColors.accent, fontSize: 14)),
          ),
        ),
      );
}

class GradientButton extends StatelessWidget {
  const GradientButton(this.label, {super.key, required this.onPressed});

  final String label;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) => DecoratedBox(
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(28),
          gradient: const LinearGradient(colors: [AppColors.skyLight, AppColors.sky]),
          boxShadow: [
            BoxShadow(
                color: AppColors.sky.withValues(alpha: .35),
                blurRadius: 24,
                offset: const Offset(0, 8)),
          ],
        ),
        child: TextButton(
          onPressed: onPressed,
          style: TextButton.styleFrom(
              minimumSize: const Size.fromHeight(56),
              foregroundColor: const Color(0xFF082F49)),
          child: Text(label,
              style: const TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
        ),
      );
}
