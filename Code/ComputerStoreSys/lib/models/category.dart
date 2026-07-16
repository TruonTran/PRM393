class Category {
  int? id;
  String categoryName;

  // Constructor
  // Khi tạo object sẽ truyền các giá trị vào đây
  Category({this.id, required this.categoryName});

  Map<String, dynamic> toMap() {
    return {'id': id, 'category_name': categoryName};
  }

  factory Category.fromMap(Map<String, dynamic> map) {
    return Category(id: map['id'], categoryName: map['category_name']);
  }
}
