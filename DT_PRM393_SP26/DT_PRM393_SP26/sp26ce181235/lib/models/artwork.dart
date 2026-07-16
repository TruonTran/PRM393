import 'package:hive/hive.dart';

part 'artwork.g.dart';

@HiveType(typeId: 1)
class Artwork extends HiveObject {
  @HiveField(0)
  int? id;

  @HiveField(1)
  final String title;

  @HiveField(2)
  final String artist;

  @HiveField(3)
  final int year;

  @HiveField(4)
  final String category;

  @HiveField(5)
  final String description;

  @HiveField(6)
  final int createdBy;

  Artwork({
    this.id,
    required this.title,
    required this.artist,
    required this.year,
    required this.category,
    required this.description,
    required this.createdBy,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'title': title,
      'artist': artist,
      'year': year,
      'category': category,
      'description': description,
      'createdBy': createdBy,
    };
  }

  factory Artwork.fromMap(Map<String, dynamic> map) {
    return Artwork(
      id: map['id'] as int?,
      title: map['title'] as String,
      artist: map['artist'] as String,
      year: map['year'] as int,
      category: map['category'] as String,
      description: map['description'] as String,
      createdBy: map['createdBy'] as int,
    );
  }
}
