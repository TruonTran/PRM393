import 'package:path/path.dart';
import 'package:sqflite/sqflite.dart';
import '../models/artwork.dart';

class DatabaseHelper {
  DatabaseHelper._internal();
  static final DatabaseHelper instance = DatabaseHelper._internal();
  static const String _databaseName = 'gallery_manager.db';
  static const int _databaseVersion = 1;
  static const String artworkTable = 'artworks';
  Database? _db;

  Future<Database> get database async {
    if (_db != null) return _db!;
    _db = await _initDatabase();
    return _db!;
  }

  Future<Database> _initDatabase() async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, _databaseName);

    return await openDatabase(
      path,
      version: _databaseVersion,
      onCreate: _onCreate,
    );
  }

  Future<void> _onCreate(Database db, int version) async {
    await db.execute('''
      CREATE TABLE $artworkTable (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        year INTEGER NOT NULL,
        category TEXT NOT NULL,
        description TEXT NOT NULL
      )
    ''');
  }

  // CREATE
  Future<int> insertArtwork(Artwork artwork) async {
    final db = await database;
    return await db.insert(artworkTable, artwork.toMap());
  }

  // READ ALL
  Future<List<Artwork>> getAllArtworks() async {
    final db = await database;
    final result = await db.query(artworkTable, orderBy: 'id DESC');
    return result.map((e) => Artwork.fromMap(e)).toList();
  }

  // READ ONE
  Future<Artwork?> getArtworkById(int id) async {
    final db = await database;

    final result = await db.query(
      artworkTable,
      where: 'id = ?',
      whereArgs: [id],
      limit: 1,
    );

    if (result.isEmpty) return null;
    return Artwork.fromMap(result.first);
  }

  // UPDATE
  Future<int> updateArtwork(Artwork artwork) async {
    final db = await database;

    return await db.update(
      artworkTable,
      artwork.toMap(),
      where: 'id = ?',
      whereArgs: [artwork.id],
    );
  }

  // DELETE
  Future<int> deleteArtwork(int artworkId) async {
    final db = await database;

    return await db.delete(
      artworkTable,
      where: 'id = ?',
      whereArgs: [artworkId],
    );
  }

  // SEARCH
  Future<List<Artwork>> searchArtworks(String keyword) async {
    final db = await database;
    final result = await db.query(
      artworkTable,
      where: 'title LIKE ? OR artist LIKE ?',
      whereArgs: ['%$keyword%', '%$keyword%'],
      orderBy: 'id DESC',
    );
    return result.map((e) => Artwork.fromMap(e)).toList();
  }
}
