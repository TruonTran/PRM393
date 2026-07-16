//======================================================
// Add Song Screen
//
// Chức năng:
//
// 1. Nhập thông tin bài hát
// 2. Validate dữ liệu
// 3. Insert SQLite
// 4. Quay về Home
//======================================================
import 'package:flutter/material.dart';
// Import Model Song
import '../model/song.dart';
// Import DatabaseHelper
import '../database/database_helper.dart';

class AddSongScreen extends StatefulWidget {
  const AddSongScreen({super.key});
  @override
  State<AddSongScreen> createState() => _AddSongScreenState();
}

class _AddSongScreenState extends State<AddSongScreen> {
  //----------------------------------------------------
  // GlobalKey dùng để kiểm tra Form hợp lệ hay không
  //----------------------------------------------------
  final _formKey = GlobalKey<FormState>();
  //----------------------------------------------------
  // Controller
  //
  // Controller giúp lấy dữ liệu từ TextField
  //----------------------------------------------------
  final titleController = TextEditingController();
  final artistController = TextEditingController();
  final yearController = TextEditingController();
  final genreController = TextEditingController();
  //----------------------------------------------------
  // Giải phóng bộ nhớ khi màn hình đóng
  //----------------------------------------------------

  @override
  void dispose() {
    titleController.dispose();
    artistController.dispose();
    yearController.dispose();
    genreController.dispose();
    super.dispose();
  }

  //----------------------------------------------------
  // Hàm lưu bài hát
  //----------------------------------------------------

  Future<void> saveSong() async {
    //--------------------------------------------------
    // Kiểm tra Form hợp lệ
    //--------------------------------------------------
    if (_formKey.currentState!.validate()) {
      //------------------------------------------------
      // Tạo object Song
      //------------------------------------------------
      Song song = Song(
        title: titleController.text.trim(),
        artist: artistController.text.trim(),
        year: yearController.text.trim(),
        genre: genreController.text.trim(),
        isFavorite: 0,
      );
      //------------------------------------------------
      // Gọi SQLite Insert
      //------------------------------------------------
      await DatabaseHelper.instance.insertSong(song);
      //------------------------------------------------
      // Hiện thông báo
      //------------------------------------------------
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text("Add Song Successfully")));
      //------------------------------------------------
      // Quay về HomeScreen
      //------------------------------------------------
      Navigator.pop(context);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      //------------------------------------------------
      // AppBar
      //------------------------------------------------
      appBar: AppBar(title: const Text("Add Song"), centerTitle: true),
      //------------------------------------------------
      // Form
      //------------------------------------------------
      body: Padding(
        padding: const EdgeInsets.all(20),
        child: Form(
          key: _formKey,
          child: ListView(
            children: [
              //------------------------------------------------
              // Title
              //------------------------------------------------
              TextFormField(
                controller: titleController,
                decoration: const InputDecoration(
                  labelText: "Song Title",
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.music_note),
                ),
                validator: (value) {
                  if (value == null || value.trim().isEmpty) {
                    return "Please enter title";
                  }
                  return null;
                },
              ),
              const SizedBox(height: 20),
              TextFormField(
                controller: artistController,
                decoration: const InputDecoration(
                  labelText: "Artist",
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.person),
                ),
                validator: (value) {
                  if (value == null || value.trim().isEmpty) {
                    return "Please enter artist";
                  }
                  return null;
                },
              ),
              const SizedBox(height: 20),
              TextFormField(
                controller: yearController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(
                  labelText: "Year",
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.calendar_month),
                ),
                validator: (value) {
                  if (value == null || value.trim().isEmpty) {
                    return "Please enter year";
                  }
                  return null;
                },
              ),
              const SizedBox(height: 20),
              TextFormField(
                controller: genreController,
                decoration: const InputDecoration(
                  labelText: "Genre",
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.library_music),
                ),
                validator: (value) {
                  if (value == null || value.trim().isEmpty) {
                    return "Please enter genre";
                  }
                  return null;
                },
              ),
              const SizedBox(height: 30),
              SizedBox(
                height: 55,
                child: ElevatedButton(
                  onPressed: saveSong,
                  child: const Text("SAVE", style: TextStyle(fontSize: 18)),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
