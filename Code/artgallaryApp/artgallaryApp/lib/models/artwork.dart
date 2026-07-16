class Artwork {
  final int? id;
  final String title;
  final String artist;
  final int year;
  final String category;
  final String description;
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
