package entity;

import enums.TransactionType;

public record StockTransactions(int transactionId, int productId, int orderId, TransactionType transactionTypeId, int quantity) {
}
