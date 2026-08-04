class Bill {
  int? id;
  String billName;
  String category;
  double amount;
  String status;
  String dueDate;

  Bill({
    this.id,
    required this.billName,
    required this.category,
    required this.amount,
    required this.status,
    required this.dueDate,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'bill_name': billName,
      'category': category,
      'amount': amount,
      'status': status,
      'due_date': dueDate,
    };
  }

  factory Bill.fromMap(Map<String, dynamic> map) {
    return Bill(
      id: map['id'],
      billName: map['bill_name'],
      category: map['category'],
      amount: map['amount'],
      status: map['status'],
      dueDate: map['due_date'],
    );
  }
}
