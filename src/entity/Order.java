package entity;

import enums.OrderStatuses;

public record Order(int orderID, int userID, int shopID, OrderStatuses orderStatuses, boolean accountDeletedFlag) {
}
