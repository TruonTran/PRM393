import 'package:path/path.dart';
import 'package:sqflite/sqflite.dart';

import '../models/categories.dart';
import '../models/equipment.dart';

class DatabaseHelper {
  DatabaseHelper._internal();

  static final DatabaseHelper instance = DatabaseHelper._internal();

  static const String _databaseName = "GymRentalDB.db";
  static const int _databaseVersion = 1;

  Database? _database;

  Future<Database> get database async {
    if (_database != null) return _database!;
    _database = await _initDatabase();
    return _database!;
  }

  Future<Database> _initDatabase() async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, _databaseName);

    return await openDatabase(
      path,
      version: _databaseVersion,
      onConfigure: (db) async {
        await db.execute("PRAGMA foreign_keys = ON");
      },
      onCreate: _onCreate,
    );
  }

  Future<void> _onCreate(Database db, int version) async {
    //-------------------------
    // Categories
    //-------------------------
    await db.execute('''
      CREATE TABLE categories(
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        category_name TEXT NOT NULL UNIQUE
      )
    ''');

    //-------------------------
    // Equipment
    //-------------------------
    await db.execute('''
      CREATE TABLE equipment(
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        equipment_name TEXT NOT NULL UNIQUE,
        category_id INTEGER NOT NULL,
        brand TEXT NOT NULL,
        daily_rate REAL NOT NULL,
        stock_quantity INTEGER NOT NULL,
        rented_quantity INTEGER NOT NULL,
        condition_status TEXT NOT NULL,
        is_featured INTEGER NOT NULL DEFAULT 0,

        FOREIGN KEY(category_id)
        REFERENCES categories(id)
      )
    ''');
  }

  //====================================================
  // CATEGORY CRUD
  //====================================================

  Future<List<Category>> getAllCategories() async {
    final db = await database;

    final result = await db.rawQuery('''
      SELECT
        c.id,
        c.category_name,
        COUNT(e.id) AS equipmentCount
      FROM categories c
      LEFT JOIN equipment e
      ON c.id=e.category_id
      GROUP BY c.id
      ORDER BY c.category_name
    ''');

    return result.map((e) => Category.fromMap(e)).toList();
  }

  Future<int> insertCategory(Category category) async {
    final db = await database;
    return await db.insert("categories", category.toMap());
  }

  Future<int> updateCategory(Category category) async {
    final db = await database;

    return await db.update(
      "categories",
      category.toMap(),
      where: "id=?",
      whereArgs: [category.id],
    );
  }

  Future<bool> isCategoryInUse(int id) async {
    final db = await database;

    final result = await db.rawQuery(
      '''
      SELECT COUNT(*) total
      FROM equipment
      WHERE category_id=?
      ''',
      [id],
    );

    return (result.first["total"] as int) > 0;
  }

  Future<int> deleteCategory(int id) async {
    final db = await database;
    return await db.delete("categories", where: "id=?", whereArgs: [id]);
  }

  Future<List<Equipment>> getAllEquipment() async {
    final db = await database;

    final result = await db.rawQuery('''
      SELECT
        e.*,
        c.category_name
      FROM equipment e
      INNER JOIN categories c
      ON e.category_id=c.id
      ORDER BY e.equipment_name
    ''');

    return result.map((e) => Equipment.fromMap(e)).toList();
  }

  Future<Equipment?> getEquipmentById(int id) async {
    final db = await database;

    final result = await db.rawQuery(
      '''
      SELECT
        e.*,
        c.category_name
      FROM equipment e
      INNER JOIN categories c
      ON e.category_id=c.id
      WHERE e.id=?
      ''',
      [id],
    );

    if (result.isEmpty) return null;
    return Equipment.fromMap(result.first);
  }

  Future<int> insertEquipment(Equipment equipment) async {
    final db = await database;
    return await db.insert("equipment", equipment.toMap());
  }

  Future<int> updateEquipment(Equipment equipment) async {
    final db = await database;

    return await db.update(
      "equipment",
      equipment.toMap(),
      where: "id=?",
      whereArgs: [equipment.id],
    );
  }

  Future<int> deleteEquipment(int id) async {
    final db = await database;
    return await db.delete("equipment", where: "id=?", whereArgs: [id]);
  }
}
