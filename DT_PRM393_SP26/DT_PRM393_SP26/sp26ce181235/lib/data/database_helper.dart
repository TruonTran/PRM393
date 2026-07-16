import 'package:hive_flutter/hive_flutter.dart';

import '../models/artwork.dart';
import '../models/user.dart';

class DatabaseHelper {
  DatabaseHelper._internal();

  static final DatabaseHelper instance = DatabaseHelper._internal();

  static const _userBoxName = 'users';
  static const _artworkBoxName = 'artworks';

  bool _isInitialized = false;

  Future<void> init() async {
    if (_isInitialized) return;
    await Hive.initFlutter();

    // Register adapters only if they haven't been registered yet
    if (!Hive.isAdapterRegistered(0)) {
      Hive.registerAdapter(AppUserAdapter());
    }
    if (!Hive.isAdapterRegistered(1)) {
      Hive.registerAdapter(ArtworkAdapter());
    }

    await Hive.openBox<AppUser>(_userBoxName);
    await Hive.openBox<Artwork>(_artworkBoxName);
    _isInitialized = true;
  }

  Box<AppUser> get _userBox => Hive.box<AppUser>(_userBoxName);
  Box<Artwork> get _artworkBox => Hive.box<Artwork>(_artworkBoxName);

  // For compatibility with main.dart's future call
  Future<void> get database async {
    await init();
  }

  Future<bool> isUsernameTaken(String username) async {
    return _userBox.values.any((user) => user.username == username);
  }

  Future<int> registerUser(AppUser user) async {
    final id = await _userBox.add(user);
    user.id = id;
    await user.save();
    return id;
  }

  Future<AppUser?> login(String username, String password) async {
    try {
      return _userBox.values.firstWhere(
            (user) => user.username == username && user.password == password,
      );
    } catch (e) {
      return null; // Return null if not found
    }
  }

  Future<AppUser?> getUserById(int userId) async {
    return _userBox.get(userId);
  }

  Future<int> insertArtwork(Artwork artwork) async {
    final id = await _artworkBox.add(artwork);
    artwork.id = id;
    await artwork.save();
    return id;
  }

  Future<List<Artwork>> getArtworksByUser(int userId) async {
    final artworks = _artworkBox.values.where((a) => a.createdBy == userId).toList();
    artworks.sort((a, b) => (b.id ?? 0).compareTo(a.id ?? 0));
    return artworks;
  }

  Future<int> deleteArtwork(int artworkId) async {
    await _artworkBox.delete(artworkId);
    return 1;
  }
}
