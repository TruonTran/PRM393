// Import thư viện Material Design của Flutter
import 'package:flutter/material.dart';
// Import lớp thao tác với SQLite
import '../database/database_helper.dart';
// Import model Song
import '../model/song.dart';
// Import màn hình Edit Song
import 'edit_song_screen.dart';

//=========================================================
// Màn hình hiển thị chi tiết bài hát
//=========================================================
class SongDetailScreen extends StatefulWidget {
  // Nhận đối tượng Song từ Home Screen
  final Song song;
  // Constructor
  const SongDetailScreen({super.key, required this.song});
  @override
  State<SongDetailScreen> createState() => _SongDetailScreenState();
}

//=========================================================
// State của SongDetailScreen
//=========================================================
class _SongDetailScreenState extends State<SongDetailScreen> {
  // Biến lưu bài hát đang hiển thị
  late Song song;
  @override
  void initState() {
    // Hàm khởi tạo của StatefulWidget
    super.initState();
    // Lấy dữ liệu truyền từ màn hình Home
    song = widget.song;
  }

  @override
  Widget build(BuildContext context) {
    // Giao diện chính
    return Scaffold(
      // Thanh tiêu đề
      appBar: AppBar(title: const Text("Song Detail")),
      // Nội dung màn hình
      body: Padding(
        // Khoảng cách lề
        padding: const EdgeInsets.all(20),

        child: Column(
          // Căn các widget sang trái
          crossAxisAlignment: CrossAxisAlignment.start,

          children: [
            // Khoảng trống phía trên
            const SizedBox(height: 10),
            // Hiển thị Title
            buildItem("Title", song.title),
            // Hiển thị Artist
            buildItem("Artist", song.artist),
            // Hiển thị Year
            buildItem("Year", song.year),
            // Hiển thị Genre
            buildItem("Genre", song.genre),
            // Hiển thị trạng thái Favorite
            buildItem("Favorite", song.isFavorite == 1 ? "Yes" : "No"),
            // Đẩy nhóm nút xuống cuối màn hình
            const Spacer(),
            // Hiển thị các nút chức năng
            buildButtons(),
          ],
        ),
      ),
    );
  }

  //---------------------------------------------------------
  // lỗi undifile name thì thêm hàm vào
  // Chuyển sang màn hình Edit
  //---------------------------------------------------------
  Future<void> editSong() async {
    // Chuyển sang Edit Screen
    await Navigator.push(
      context,
      MaterialPageRoute(builder: (_) => EditSongScreen(song: song)),
    );

    // Đọc lại dữ liệu mới nhất từ SQLite
    Song? updatedSong = await DatabaseHelper.instance.getSongById(song.id!);

    // Nếu còn tồn tại thì cập nhật giao diện
    if (updatedSong != null) {
      setState(() {
        song = updatedSong;
      });
    }
  }

  //---------------------------------------------------------
  // Xóa bài hát
  //---------------------------------------------------------
  Future<void> deleteSong() async {
    // Hiện hộp thoại xác nhận
    bool? confirm = await showDialog<bool>(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text("Delete Song"),
          content: const Text("Are you sure you want to delete this song?"),
          actions: [
            TextButton(
              onPressed: () {
                Navigator.pop(context, false);
              },
              child: const Text("Cancel"),
            ),

            ElevatedButton(
              onPressed: () {
                Navigator.pop(context, true);
              },
              child: const Text("Delete"),
            ),
          ],
        );
      },
    );

    // Nếu bấm Cancel
    if (confirm != true) return;

    // Xóa trong SQLite
    await DatabaseHelper.instance.deleteSong(song.id!);

    // Thông báo
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text("Song deleted successfully")),
      );
    }

    // Quay về Home
    Navigator.pop(context);
  }

  //---------------------------------------------------------
  // Thêm hoặc bỏ Favorite
  //---------------------------------------------------------
  Future<void> toggleFavorite() async {
    // Đổi trạng thái
    song.isFavorite = song.isFavorite == 1 ? 0 : 1;

    // Update SQLite
    await DatabaseHelper.instance.updateSong(song);

    // Cập nhật giao diện
    setState(() {});

    // Thông báo
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          song.isFavorite == 1 ? "Added to Favorite" : "Removed from Favorite",
        ),
      ),
    );
  }

  //---------------------------------------------------------
  // Widget hiển thị một dòng thông tin
  //---------------------------------------------------------
  Widget buildItem(String title, String value) {
    return Padding(
      // Khoảng cách phía dưới mỗi dòng
      padding: const EdgeInsets.only(bottom: 18),
      child: Column(
        // Căn trái
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Tiêu đề của dữ liệu
          Text(
            title,

            style: const TextStyle(
              // In đậm
              fontWeight: FontWeight.bold,

              // Cỡ chữ
              fontSize: 17,
            ),
          ),

          // Khoảng cách
          const SizedBox(height: 5),
          // Khung hiển thị dữ liệu
          Container(
            // Chiếm toàn bộ chiều ngang
            width: double.infinity,
            // Padding bên trong
            padding: const EdgeInsets.all(12),
            // Trang trí khung
            decoration: BoxDecoration(
              // Viền màu xám
              border: Border.all(color: Colors.grey),
              // Bo góc
              borderRadius: BorderRadius.circular(10),
            ),
            // Hiển thị dữ liệu
            child: Text(value, style: const TextStyle(fontSize: 16)),
          ),
        ],
      ),
    );
  }

  //---------------------------------------------------------
  // Widget chứa các nút chức năng
  //---------------------------------------------------------
  Widget buildButtons() {
    return Column(
      children: [
        //================ Edit ===================
        SizedBox(
          // Chiếm toàn bộ chiều ngang
          width: double.infinity,

          child: ElevatedButton.icon(
            // Chuyển sang màn hình Edit
            onPressed: editSong,
            // Icon
            icon: const Icon(Icons.edit),
            // Nội dung nút
            label: const Text("Edit Song"),
          ),
        ),

        const SizedBox(height: 10),

        //================ Delete ===================
        SizedBox(
          width: double.infinity,

          child: ElevatedButton.icon(
            // Xóa bài hát
            onPressed: deleteSong,
            // Đổi màu nền thành đỏ
            style: ElevatedButton.styleFrom(backgroundColor: Colors.red),
            // Icon xóa
            icon: const Icon(Icons.delete),
            // Nội dung
            label: const Text("Delete Song"),
          ),
        ),

        const SizedBox(height: 10),
        //================ Favorite ===================
        SizedBox(
          width: double.infinity,
          child: ElevatedButton.icon(
            // Thêm hoặc bỏ Favorite
            onPressed: toggleFavorite,
            // Đổi icon theo trạng thái
            icon: Icon(
              song.isFavorite == 1 ? Icons.favorite : Icons.favorite_border,
            ),
            // Đổi text theo trạng thái
            label: Text(
              song.isFavorite == 1 ? "Remove Favorite" : "Add Favorite",
            ),
          ),
        ),
      ],
    );
  }
}
