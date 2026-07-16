import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:sp26studentcode/main.dart';

void main() {
  testWidgets('app root renders', (WidgetTester tester) async {
    await tester.pumpWidget(const GalleryManagerApp());
    expect(find.byType(MaterialApp), findsOneWidget);
  });
}
