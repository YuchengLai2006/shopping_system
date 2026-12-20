package entity;

import enums.ChangedTypes;

public record OrderStatusHistory(int historyID, int orderID, int oldStatusID, int newStatusID, int changedBy, ChangedTypes changedTypes) {
}
