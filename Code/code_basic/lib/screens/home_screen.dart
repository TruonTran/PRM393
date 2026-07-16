//======================================================
// Home Screen
//
// Chức năng:
//
// 1. Hiển thị danh sách bài hát
// 2. Đọc dữ liệu từ SQLite
// 3. Search theo Title hoặc Artist
// 4. Filter theo Genre
// 5. Filter theo Year
// 6. Thêm bài hát
// 7. Xem Detail bài hát
//======================================================

import 'package:flutter/material.dart';
// Import Model
import '../model/song.dart';
// Import Database
import '../database/database_helper.dart';
// Import Add Screen
import 'add_song_screen.dart';
// Import Detail Screen
import 'detail_song_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});
  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  //----------------------------------------------------
  // Danh sách toàn bộ bài hát
  //----------------------------------------------------
  List<Song> songList = [];
  //----------------------------------------------------
  // Danh sách sau khi Search + Filter
  //----------------------------------------------------
  List<Song> filteredSongs = [];
  //----------------------------------------------------
  // Từ khóa tìm kiếm
  //----------------------------------------------------

  String searchKeyword = "";

  //----------------------------------------------------
  // Genre đang chọn
  //----------------------------------------------------

  String selectedGenre = "All";

  //----------------------------------------------------
  // Year đang chọn
  //----------------------------------------------------

  String selectedYear = "All";

  //----------------------------------------------------
  // Danh sách Genre
  //----------------------------------------------------

  final List<String> genreList = ["All", "Pop", "Rock", "EDM", "Ballad"];

  //----------------------------------------------------
  // Danh sách Filter Year
  //----------------------------------------------------

  final List<String> yearList = ["All", "Current", "Last 5 Years"];

  //----------------------------------------------------
  // Khi mở màn hình
  //----------------------------------------------------

  @override
  void initState() {
    super.initState();

    loadSongs();
  }

  //----------------------------------------------------
  // Đọc toàn bộ dữ liệu SQLite
  //----------------------------------------------------

  Future<void> loadSongs() async {
    songList = await DatabaseHelper.instance.getAllSongs();

    // Sau khi load thì áp dụng Search + Filter

    applyFilter();

    setState(() {});
  }

  //----------------------------------------------------
  // Search + Filter
  //----------------------------------------------------

  void applyFilter() {
    filteredSongs = songList.where((song) {
      //------------------------------------------
      // SEARCH
      //------------------------------------------

      bool matchSearch =
          song.title.toLowerCase().contains(searchKeyword.toLowerCase()) ||
          song.artist.toLowerCase().contains(searchKeyword.toLowerCase());

      //------------------------------------------
      // FILTER GENRE
      //------------------------------------------

      bool matchGenre = selectedGenre == "All" || song.genre == selectedGenre;

      //------------------------------------------
      // FILTER YEAR
      //------------------------------------------

      bool matchYear = true;

      int currentYear = DateTime.now().year;

      int songYear = int.tryParse(song.year) ?? 0;

      if (selectedYear == "Current") {
        matchYear = songYear == currentYear;
      } else if (selectedYear == "Last 5 Years") {
        matchYear = songYear >= currentYear - 5;
      }

      //------------------------------------------
      // Điều kiện cuối cùng
      //------------------------------------------

      return matchSearch && matchGenre && matchYear;
    }).toList();
  }
  //----------------------------------------------------
  // Giao diện
  //----------------------------------------------------

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      //------------------------------------------------
      // Thanh tiêu đề
      //------------------------------------------------
      appBar: AppBar(title: const Text("Music Library"), centerTitle: true),

      //------------------------------------------------
      // Nội dung màn hình
      //------------------------------------------------
      body: Column(
        children: [
          //------------------------------------------------
          // Banner
          //------------------------------------------------

          Container(
            height: 170,
            width: double.infinity,

            decoration: const BoxDecoration(
              image: DecorationImage(
                image: AssetImage("assets/images/banner.jpg"),
                fit: BoxFit.cover,
              ),
            ),
          ),
          //------------------------------------------------
          // SEARCH BAR
          //------------------------------------------------
          Padding(
            padding: const EdgeInsets.all(10),
            child: TextField(
              decoration: InputDecoration(
                hintText: "Search by Title or Artist",
                prefixIcon: const Icon(Icons.search),
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),

              //------------------------------------------------
              // Search realtime
              //------------------------------------------------
              onChanged: (value) {
                searchKeyword = value;

                applyFilter();

                setState(() {});
              },
            ),
          ),

          //------------------------------------------------
          // Filter Genre + Year cùng một hàng
          //------------------------------------------------
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 10),
            child: Row(
              children: [
                //------------------------------------------
                // Genre
                //------------------------------------------
                Expanded(
                  child: DropdownButtonFormField<String>(
                    value: selectedGenre,
                    decoration: const InputDecoration(
                      labelText: "Genre",
                      border: OutlineInputBorder(),
                    ),
                    items: genreList.map((genre) {
                      return DropdownMenuItem(value: genre, child: Text(genre));
                    }).toList(),
                    onChanged: (value) {
                      selectedGenre = value!;
                      applyFilter();
                      setState(() {});
                    },
                  ),
                ),

                const SizedBox(width: 10),

                //------------------------------------------
                // Year
                //------------------------------------------
                Expanded(
                  child: DropdownButtonFormField<String>(
                    value: selectedYear,
                    decoration: const InputDecoration(
                      labelText: "Year",
                      border: OutlineInputBorder(),
                    ),
                    items: yearList.map((year) {
                      return DropdownMenuItem(value: year, child: Text(year));
                    }).toList(),
                    onChanged: (value) {
                      selectedYear = value!;
                      applyFilter();
                      setState(() {});
                    },
                  ),
                ),
              ],
            ),
          ),

          const SizedBox(height: 10),

          //------------------------------------------------
          // DANH SÁCH BÀI HÁT
          //------------------------------------------------
          Expanded(
            child: filteredSongs.isEmpty
                //------------------------------------------------
                // Không có dữ liệu
                //------------------------------------------------
                ? const Center(
                    child: Text(
                      "No Song Found",
                      style: TextStyle(fontSize: 20),
                    ),
                  )
                //------------------------------------------------
                // Có dữ liệu
                //------------------------------------------------
                : ListView.builder(
                    itemCount: filteredSongs.length,

                    itemBuilder: (context, index) {
                      //------------------------------------------------
                      // Lấy bài hát
                      //------------------------------------------------

                      Song song = filteredSongs[index];

                      return Card(
                        margin: const EdgeInsets.all(10),

                        child: ListTile(
                          //------------------------------------------------
                          // Icon
                          //------------------------------------------------
                          leading: const Icon(
                            Icons.music_note,
                            color: Colors.blue,
                          ),

                          //------------------------------------------------
                          // Title
                          //------------------------------------------------
                          title: Text(
                            song.title,
                            style: const TextStyle(fontWeight: FontWeight.bold),
                          ),

                          //------------------------------------------------
                          // Artist + Year + Genre
                          //------------------------------------------------
                          subtitle: Text(
                            "${song.artist} • ${song.year}\n${song.genre}",
                          ),

                          //------------------------------------------------
                          // Favorite Icon
                          //------------------------------------------------
                          trailing: Icon(
                            song.isFavorite == 1
                                ? Icons.favorite
                                : Icons.favorite_border,
                            color: Colors.red,
                          ),

                          //------------------------------------------------
                          // Click sang Detail
                          //------------------------------------------------
                          onTap: () async {
                            await Navigator.push(
                              context,
                              MaterialPageRoute(
                                builder: (_) => SongDetailScreen(song: song),
                              ),
                            );

                            //------------------------------------------------
                            // Reload sau khi quay về
                            //------------------------------------------------

                            loadSongs();
                          },
                        ),
                      );
                    },
                  ),
          ),
        ],
      ),

      //------------------------------------------------
      // Nút thêm bài hát
      //------------------------------------------------
      floatingActionButton: FloatingActionButton(
        child: const Icon(Icons.add),

        onPressed: () async {
          //------------------------------------------------
          // Chuyển sang màn hình Add Song
          //------------------------------------------------

          await Navigator.push(
            context,
            MaterialPageRoute(builder: (_) => const AddSongScreen()),
          );

          //------------------------------------------------
          // Sau khi thêm xong
          // Load lại danh sách bài hát
          //------------------------------------------------

          loadSongs();
        },
      ),
    );
  }
}
