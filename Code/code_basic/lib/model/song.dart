// ===============================
// Song Model
// Dùng để đại diện cho 1 bài hát
// ===============================

class Song {
  // id sẽ được SQLite tự tăng
  // Vì vậy để kiểu int? (có thể null)
  int? id;
  // Tên bài hát
  String title;
  // Ca sĩ
  String artist;
  // Năm phát hành
  String year;
  // Thể loại
  String genre;
  // 0 = bình thường
  // 1 = yêu thích
  int isFavorite;
  // Constructor
  // Khi tạo object Song sẽ truyền các giá trị vào đây
  Song({
    this.id,
    required this.title,
    required this.artist,
    required this.year,
    required this.genre,
    this.isFavorite = 0, // mặc định không yêu thích
  });

  // ===================================================
  // Chuyển object Song thành Map
  // SQLite chỉ hiểu Map<String,dynamic>
  // Hàm này dùng khi INSERT hoặc UPDATE
  // ===================================================
  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'title': title,
      'artist': artist,
      'year': year,
      'genre': genre,
      'isFavorite': isFavorite,
    };
  }

  // ===================================================
  // Chuyển dữ liệu lấy từ SQLite
  // thành object Song
  //
  // Dùng khi SELECT
  // ===================================================
  factory Song.fromMap(Map<String, dynamic> map) {
    return Song(
      id: map['id'],
      title: map['title'],
      artist: map['artist'],
      year: map['year'],
      genre: map['genre'],
      isFavorite: map['isFavorite'],
    );
  }
}
