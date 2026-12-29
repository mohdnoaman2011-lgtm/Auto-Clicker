import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

class AppColors {
  static const bg = Color(0xFFF0F9FF);
  static const sky = Color(0xFF38BDF8);
  static const skyLight = Color(0xFFBAE6FD);
  static const accent = Color(0xFF0369A1);
  static const text = Color(0xFF0C4A6E);
}

ThemeData buildTheme() {
  final base = ThemeData(
    colorScheme: ColorScheme.fromSeed(seedColor: AppColors.sky),
    scaffoldBackgroundColor: AppColors.bg,
  );
  return base.copyWith(
    textTheme: GoogleFonts.cairoTextTheme(base.textTheme)
        .apply(bodyColor: AppColors.text, displayColor: AppColors.text),
  );
}
