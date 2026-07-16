class Computer {
  int? id;
  String productName;
  int brandId;
  int categoryId;
  String cpu;
  int ram;
  int storage;
  double price;
  int stock;
  int soldQuantity;
  int isFeatured;

  Computer({
    this.id,
    required this.productName,
    required this.brandId,
    required this.categoryId,
    required this.cpu,
    required this.ram,
    required this.storage,
    required this.price,
    required this.stock,
    required this.soldQuantity,
    required this.isFeatured,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'product_name': productName,
      'brand_id': brandId,
      'category_id': categoryId,
      'cpu': cpu,
      'ram': ram,
      'storage': storage,
      'price': price,
      'stock': stock,
      'sold_quantity': soldQuantity,
      'is_featured': isFeatured,
    };
  }

  factory Computer.fromMap(Map<String, dynamic> map) {
    return Computer(
      id: map['id'],
      productName: map['product_name'],
      brandId: map['brand_id'],
      categoryId: map['category_id'],
      cpu: map['cpu'],
      ram: map['ram'],
      storage: map['storage'],
      price: map['price'],
      stock: map['stock'],
      soldQuantity: map['sold_quantity'],
      isFeatured: map['is_featured'],
    );
  }
}
