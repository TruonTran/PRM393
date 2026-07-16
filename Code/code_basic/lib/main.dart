//======================================================
// Main
//
// Chức năng:
// 1. Khởi động ứng dụng
// 2. Mở trực tiếp HomeScreen
//======================================================

import 'package:flutter/material.dart';

// Import Home Screen
import 'screens/home_screen.dart';

void main() {
  runApp(const MyApp());
}

//======================================================
// Widget gốc của ứng dụng
//======================================================
class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      // Ẩn banner DEBUG
      debugShowCheckedModeBanner: false,

      // Tiêu đề ứng dụng
      title: "Music Library Manager",

      // Theme của ứng dụng
      theme: ThemeData(primarySwatch: Colors.blue, useMaterial3: true),

      // Màn hình đầu tiên
      home: const HomeScreen(),
    );
  }
}
