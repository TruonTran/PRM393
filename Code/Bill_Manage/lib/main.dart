import 'package:flutter/material.dart';
import 'screens/main_screen.dart';
void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      // Ẩn banner DEBUG
      debugShowCheckedModeBanner: false,
      // Tiêu đề ứng dụng
      title: "Bill Manager",
      // Theme của ứng dụng
      theme: ThemeData(primarySwatch: Colors.blue, useMaterial3: true),
      // Màn hình đầu tiên
      home: const MainScreen(),
    );
  }
}
