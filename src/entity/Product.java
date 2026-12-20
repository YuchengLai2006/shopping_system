package entity;

public record Product(int productID, int shopID, String productName, String description, int price, boolean isActive) {
}
