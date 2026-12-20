package entity;

public record OrderItem(int orderItemID, int orderID, int productID, int productQuantity, String productNameSnapshot, int priceSnapshot) {
}
