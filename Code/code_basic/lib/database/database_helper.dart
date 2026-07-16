// =============================================
// DatabaseHelper.dart
// Quản lý toàn bộ SQLite của ứng dụng
//
// Chức năng:
// 1. Tạo Database
// 2. Tạo bảng Song
// 3. Insert
// 4. Read
// 5. Update
// 6. Delete
// 7. Search
//
// Tất cả các màn hình sẽ gọi tới file này.
// =============================================
import 'package:path/path.dart'; // Ghép đường dẫn database
import 'package:sqflite/sqflite.dart'; // Thư viện SQLite
import '../model/song.dart'; // import model

class DatabaseHelper {
  //=================================================
  // Singleton Pattern
  //
  // Chỉ tạo DUY NHẤT 1 DatabaseHelper trong app.
  // Tránh mở nhiều kết nối tới SQLite.
  //=================================================
  static final DatabaseHelper instance = DatabaseHelper._init();
  DatabaseHelper._init();
  //=================================================
  // Biến lưu Database
  //
  // Khi app mới chạy:
  // _database = null
  //
  // Sau khi mở database:
  // _database != null
  //=================================================
  static Database? _database;
  //=================================================
  // Getter database
  //
  // Nếu database đã mở
  // => trả về luôn
  //
  // Nếu chưa mở
  // => gọi _initDB()
  //=================================================
  Future<Database> get database async {
    if (_database != null) {
      return _database!;
    }
    _database = await _initDB("music.db");
    return _database!;
  }
  //=================================================
  // Hàm tạo database
  //
  // Chỉ chạy lần đầu tiên khi app mở.
  //=================================================

  Future<Database> _initDB(String fileName) async {
    // Lấy thư mục mặc định để lưu database
    final dbPath = await getDatabasesPath();
    // Ghép đường dẫn
    final path = join(dbPath, fileName);
    // Mở database
    return await openDatabase(
      path,
      version: 1,
      // Nếu database chưa tồn tại
      // Flutter sẽ gọi hàm onCreate()
      onCreate: _createDB,
    );
  }

  //=================================================
  // Hàm tạo bảng Song
  //
  // Hàm này CHỈ chạy 1 lần duy nhất.
  //=================================================
  Future _createDB(Database db, int version) async {
    await db.execute('''
      CREATE TABLE Song(
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        year TEXT NOT NULL,
        genre TEXT NOT NULL,
        isFavorite INTEGER NOT NULL
      )
    ''');
  }

  //=====================================================
  // INSERT
  //
  // Chức năng:
  // Thêm một bài hát vào SQLite
  //
  // Tham số:
  // song : object Song
  //
  // Trả về:
  // id của dòng vừa thêm
  //=====================================================
  Future<int> insertSong(Song song) async {
    // Lấy database
    final db = await instance.database;
    // Thực hiện INSERT
    return await db.insert(
      "Song", // tên bảng
      song.toMap(), // dữ liệu cần lưu
    );
  }

  //=====================================================
  // GET ALL SONG
  //
  // Chức năng:
  // Lấy tất cả bài hát trong database
  //
  // Trả về:
  //
  // List<Song>
  //=====================================================

  Future<List<Song>> getAllSongs() async {
    // Mở database
    final db = await instance.database;
    // Query tất cả dữ liệu
    final result = await db.query("Song");
    // result đang là List<Map>
    // Chuyển thành List<Song>
    return result.map((json) => Song.fromMap(json)).toList();
  }

  //=====================================================
  // GET SONG BY ID
  //
  // Chức năng:
  // Lấy đúng một bài hát
  //
  // Dùng cho màn Detail
  //=====================================================
  Future<Song?> getSongById(int id) async {
    final db = await instance.database;
    final result = await db.query("Song", where: "id = ?", whereArgs: [id]);
    // Không tìm thấy
    if (result.isEmpty) {
      return null;
    }
    // Có dữ liệu
    return Song.fromMap(result.first);
  }

  //=====================================================
  // UPDATE
  //
  // Chức năng:
  // Cập nhật thông tin bài hát
  //=====================================================
  Future<int> updateSong(Song song) async {
    final db = await instance.database;
    return await db.update(
      "Song",
      song.toMap(),
      where: "id = ?",
      whereArgs: [song.id],
    );
  }

  //=====================================================
  // DELETE
  //
  // Chức năng:
  // Xóa bài hát
  //=====================================================
  Future<int> deleteSong(int id) async {
    final db = await instance.database;
    return await db.delete("Song", where: "id = ?", whereArgs: [id]);
  }

  //=====================================================
  // SEARCH
  //
  // Search theo title hoặc artist
  //=====================================================

  Future<List<Song>> searchSongs(String keyword) async {
    final db = await instance.database;
    final result = await db.query(
      "Song",
      where: "title LIKE ? OR artist LIKE ?",
      whereArgs: ["%$keyword%", "%$keyword%"],
    );
    return result.map((e) => Song.fromMap(e)).toList();
  }

  //=====================================================
  // FAVORITE
  //
  // Lấy các bài hát yêu thích
  //=====================================================
  Future<List<Song>> getFavoriteSongs() async {
    final db = await instance.database;
    final result = await db.query(
      "Song",
      where: "isFavorite = ?",
      whereArgs: [1],
    );
    return result.map((e) => Song.fromMap(e)).toList();
  }
}
