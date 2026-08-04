import 'package:path/path.dart';
import 'package:sqflite/sqflite.dart';
import '../models/app.dart';

class DatabaseHelper {
  DatabaseHelper._internal();
  static final DatabaseHelper instance = DatabaseHelper._internal();
  static const String _databaseName = 'app_manager.db';
  static const int _databaseVersion = 1;
  static const String appTable = 'app';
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
      CREATE TABLE $appTable (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        app_name TEXT NOT NULL,
        developer TEXT NOT NULL,
        category TEXT NOT NULL,
        price REAL
      )
    ''');
  }

  // CREATE
  Future<int> insertApp(App app) async {
    final db = await database;
    return await db.insert(appTable, app.toMap());
  }

  // READ ALL
  Future<List<App>> getAllApp() async {
    final db = await database;
    final result = await db.query(appTable, orderBy: 'id DESC');
    return result.map((e) => App.fromMap(e)).toList();
  }

  // READ ONE
  Future<App?> getArtworkById(int id) async {
    final db = await database;

    final result = await db.query(
      appTable,
      where: 'id = ?',
      whereArgs: [id],
      limit: 1,
    );

    if (result.isEmpty) return null;
    return App.fromMap(result.first);
  }

  // UPDATE
  Future<int> updateArtwork(App app) async {
    final db = await database;

    return await db.update(
      appTable,
      app.toMap(),
      where: 'id = ?',
      whereArgs: [app.id],
    );
  }

  // DELETE
  Future<int> deleteArtwork(int appId) async {
    final db = await database;

    return await db.delete(
      appTable,
      where: 'id = ?',
      whereArgs: [appId],
    );
  }

  // SEARCH
  Future<List<App>> searchApp(String keyword) async {
    final db = await database;
    final result = await db.query(
      appTable,
      where: 'app_name LIKE ? OR developer LIKE ?',
      whereArgs: ['%$keyword%', '%$keyword%'],
      orderBy: 'id DESC',
    );
    return result.map((e) => App.fromMap(e)).toList();
  }
}
