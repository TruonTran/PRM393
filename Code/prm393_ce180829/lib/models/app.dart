class App {
  final int? id;
  final String appName;
  final String developer;
  final String category;
  final double price;

  App({
    this.id,
    required this.appName,
    required this.developer,
    required this.category,
    required this.price,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'app_name': appName,
      'developer': developer,
      'category': category,
      'price': price,
    };
  }

  factory App.fromMap(Map<String, dynamic> map) {
    return App(
      id: map['id'] as int?,
      appName: map['app_name'] as String,
      developer: map['developer'] as String,
      category: map['category'] as String,
      price: map['price'] as double,
    );
  }
}
