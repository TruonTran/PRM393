class Brand {
  int? id;
  String brandName;
  String country;
  int foundedYear;

  // Constructor
  // Khi tạo object sẽ truyền các giá trị vào đây
  Brand({
    this.id,
    required this.brandName,
    required this.country,
    required this.foundedYear,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'brand_name': brandName,
      'country': country,
      'founded_year': foundedYear,
    };
  }

  factory Brand.fromMap(Map<String, dynamic> map) {
    return Brand(
      id: map['id'],
      brandName: map['brand_name'],
      country: map['country'],
      foundedYear: map['founded_year'],
    );
  }
}
