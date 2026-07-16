//=========================================================
// Import thư viện Material Design
//=========================================================
import 'package:flutter/material.dart';
// Import Database
import '../database/database_helper.dart';
// Import model Song
import '../model/song.dart';

//=========================================================
// Màn hình chỉnh sửa bài hát
//=========================================================
class EditSongScreen extends StatefulWidget {
  // Nhận bài hát cần chỉnh sửa
  final Song song;
  const EditSongScreen({super.key, required this.song});
  @override
  State<EditSongScreen> createState() => _EditSongScreenState();
}

class _EditSongScreenState extends State<EditSongScreen> {
  //---------------------------------------------------------
  // Form Key
  //---------------------------------------------------------
  final _formKey = GlobalKey<FormState>();

  //---------------------------------------------------------
  // Controller của từng TextField
  //---------------------------------------------------------
  final titleController = TextEditingController();
  final artistController = TextEditingController();
  final yearController = TextEditingController();
  final genreController = TextEditingController();

  //---------------------------------------------------------
  // Biến lưu bài hát
  //---------------------------------------------------------
  late Song song;
  @override
  void initState() {
    super.initState();
    // Lấy bài hát truyền sang
    song = widget.song;
    // Đổ dữ liệu cũ lên TextField
    titleController.text = song.title;
    artistController.text = song.artist;
    yearController.text = song.year;
    genreController.text = song.genre;
  }

  //---------------------------------------------------------
  // Giải phóng bộ nhớ
  //---------------------------------------------------------
  @override
  void dispose() {
    titleController.dispose();
    artistController.dispose();
    yearController.dispose();
    genreController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Edit Song")),

      body: Padding(
        padding: const EdgeInsets.all(20),

        child: Form(
          key: _formKey,

          child: ListView(
            children: [
              buildTitle(),

              const SizedBox(height: 15),

              buildArtist(),

              const SizedBox(height: 15),

              buildYear(),

              const SizedBox(height: 15),

              buildGenre(),

              const SizedBox(height: 30),

              SizedBox(
                width: double.infinity,

                child: ElevatedButton(
                  onPressed: updateSong,

                  child: const Text("Update Song"),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  //---------------------------------------------------------
  // Title
  //---------------------------------------------------------

  Widget buildTitle() {
    return TextFormField(
      controller: titleController,

      decoration: const InputDecoration(
        labelText: "Song Title",

        border: OutlineInputBorder(),
      ),

      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return "Please enter title";
        }

        return null;
      },
    );
  }

  //---------------------------------------------------------
  // Artist
  //---------------------------------------------------------

  Widget buildArtist() {
    return TextFormField(
      controller: artistController,

      decoration: const InputDecoration(
        labelText: "Artist",

        border: OutlineInputBorder(),
      ),

      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return "Please enter artist";
        }

        return null;
      },
    );
  }

  //---------------------------------------------------------
  // Year
  //---------------------------------------------------------

  Widget buildYear() {
    return TextFormField(
      controller: yearController,

      keyboardType: TextInputType.number,

      decoration: const InputDecoration(
        labelText: "Year",

        border: OutlineInputBorder(),
      ),

      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return "Please enter year";
        }

        return null;
      },
    );
  }

  //---------------------------------------------------------
  // Genre
  //---------------------------------------------------------

  Widget buildGenre() {
    return TextFormField(
      controller: genreController,

      decoration: const InputDecoration(
        labelText: "Genre",

        border: OutlineInputBorder(),
      ),

      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return "Please enter genre";
        }

        return null;
      },
    );
  }

  //---------------------------------------------------------
  // Hàm cập nhật bài hát
  //---------------------------------------------------------
  Future<void> updateSong() async {
    //-------------------------------------------------------
    // Kiểm tra dữ liệu Form
    //-------------------------------------------------------
    if (_formKey.currentState!.validate()) {
      //-----------------------------------------------------
      // Cập nhật dữ liệu mới vào object Song
      //-----------------------------------------------------
      song.title = titleController.text.trim();
      song.artist = artistController.text.trim();
      song.year = yearController.text.trim();
      song.genre = genreController.text.trim();

      //-----------------------------------------------------
      // Gọi Database để Update
      //-----------------------------------------------------
      await DatabaseHelper.instance.updateSong(song);

      //-----------------------------------------------------
      // Kiểm tra màn hình còn tồn tại không
      //-----------------------------------------------------
      if (!mounted) return;

      //-----------------------------------------------------
      // Thông báo thành công
      //-----------------------------------------------------
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text("Update Song Successfully")));

      //-----------------------------------------------------
      // Quay về Detail Screen
      // true để báo đã cập nhật
      //-----------------------------------------------------
      Navigator.pop(context, true);
    }
  }
}
