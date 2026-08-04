class Equipment {
  int? id;
  String equipmentName;
  int categoryId;
  String brand;
  double dailyRate;
  int stockQuantity;
  int rentedQuantity;
  String conditionStatus;
  bool isFeatured;
  String? categoryName;

  Equipment({
    this.id,
    required this.equipmentName,
    required this.categoryId,
    required this.brand,
    required this.dailyRate,
    required this.stockQuantity,
    required this.rentedQuantity,
    required this.conditionStatus,
    required this.isFeatured,
    this.categoryName,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'equipment_name': equipmentName,
      'category_id': categoryId,
      'brand': brand,
      'daily_rate': dailyRate,
      'stock_quantity': stockQuantity,
      'rented_quantity': rentedQuantity,
      'condition_status': conditionStatus,
      'is_featured': isFeatured ? 1 : 0,
    };
  }

  factory Equipment.fromMap(Map<String, dynamic> map) {
    return Equipment(
      id: map['id'] as int?,
      equipmentName: map['equipment_name'] as String,
      categoryId: map['category_id'] as int,
      brand: map['brand'] as String,
      dailyRate: (map['daily_rate'] as num).toDouble(),
      stockQuantity: map['stock_quantity'] as int,
      rentedQuantity: map['rented_quantity'] as int,
      conditionStatus: map['condition_status'] as String,
      isFeatured: (map['is_featured'] as int) == 1,
      categoryName: map['category_name'] as String?,
    );
  }

  int get available => stockQuantity - rentedQuantity;

  double get utilizationRate {
    if (stockQuantity == 0) return 0;
    return (rentedQuantity / stockQuantity) * 100;
  }
}
