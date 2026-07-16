import 'package:path/path.dart';
import 'package:sqflite/sqflite.dart';

import '../models/artwork.dart';
import '../models/user.dart';

class DatabaseHelper {
  DatabaseHelper._internal();

  static final DatabaseHelper instance = DatabaseHelper._internal();

  static const _databaseName = 'gallery_manager.db';
  static const _databaseVersion = 2;

  static const userTable = 'users';
  static const artworkTable = 'artworks';

  Database? _db;

  Future<Database> get database async {
    if (_db != null) return _db!;
    _db = await _initDatabase();
    return _db!;
  }

  Future<Database> _initDatabase() async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, _databaseName);

    return openDatabase(
      path,
      version: _databaseVersion,
      onCreate: _onCreate,
      onUpgrade: _onUpgrade,
      onConfigure: (db) async {
        await db.execute('PRAGMA foreign_keys = ON');
      },
    );
  }

  Future<void> _onCreate(Database db, int version) async {
    await db.execute('''
      CREATE TABLE $userTable (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        username TEXT UNIQUE NOT NULL,
        email TEXT NOT NULL,
        password TEXT NOT NULL,
        createdAt TEXT NOT NULL
      )
    ''');

    await db.execute('''
      CREATE TABLE $artworkTable (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        year INTEGER NOT NULL,
        category TEXT NOT NULL,
        description TEXT NOT NULL,
        createdBy INTEGER NOT NULL,
        FOREIGN KEY (createdBy) REFERENCES $userTable (id)
      )
    ''');
  }

  Future<void> _onUpgrade(Database db, int oldVersion, int newVersion) async {
    if (oldVersion < 2) {
      await db.execute('''
        CREATE TABLE artworks_new (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          title TEXT NOT NULL,
          artist TEXT NOT NULL,
          year INTEGER NOT NULL,
          category TEXT NOT NULL,
          description TEXT NOT NULL,
          createdBy INTEGER NOT NULL,
          FOREIGN KEY (createdBy) REFERENCES $userTable (id)
        )
      ''');

      await db.execute('''
        INSERT INTO artworks_new (id, title, artist, year, category, description, createdBy)
        SELECT id, title, artist, CAST(year AS INTEGER), category, description, createdBy
        FROM $artworkTable
      ''');

      await db.execute('DROP TABLE $artworkTable');
      await db.execute('ALTER TABLE artworks_new RENAME TO $artworkTable');
      await db.execute('DROP TABLE IF EXISTS favorites');
    }
  }

  Future<bool> isUsernameTaken(String username) async {
    final db = await database;
    final result = await db.query(
      userTable,
      columns: ['id'],
      where: 'username = ?',
      whereArgs: [username],
      limit: 1,
    );
    return result.isNotEmpty;
  }

  Future<int> registerUser(AppUser user) async {
    final db = await database;
    return db.insert(userTable, user.toMap());
  }

  Future<AppUser?> login(String username, String password) async {
    final db = await database;
    final result = await db.query(
      userTable,
      where: 'username = ? AND password = ?',
      whereArgs: [username, password],
      limit: 1,
    );

    if (result.isEmpty) return null;
    return AppUser.fromMap(result.first);
  }

  Future<AppUser?> getUserById(int userId) async {
    final db = await database;
    final result = await db.query(
      userTable,
      where: 'id = ?',
      whereArgs: [userId],
      limit: 1,
    );

    if (result.isEmpty) return null;
    return AppUser.fromMap(result.first);
  }

  Future<int> insertArtwork(Artwork artwork) async {
    final db = await database;
    return db.insert(artworkTable, artwork.toMap());
  }

  Future<List<Artwork>> getArtworksByUser(int userId) async {
    final db = await database;
    final result = await db.query(
      artworkTable,
      where: 'createdBy = ?',
      whereArgs: [userId],
      orderBy: 'id DESC',
    );
    return result.map(Artwork.fromMap).toList();
  }

  Future<int> deleteArtwork(int artworkId) async {
    final db = await database;
    return db.delete(artworkTable, where: 'id = ?', whereArgs: [artworkId]);
  }
}
