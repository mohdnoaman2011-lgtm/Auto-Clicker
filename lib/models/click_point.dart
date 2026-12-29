import 'dart:ui';

class ClickPoint {
  ClickPoint({
    required this.position,
    this.intervalMs = 500,
    this.holdMs = 10,
    this.repeat = 0, // 0 = بلا حدود
    this.randomize = false,
  });

  Offset position;
  int intervalMs;
  int holdMs;
  int repeat;
  bool randomize;
}
