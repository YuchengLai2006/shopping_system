package entity;

import enums.UserRole;

public record User(int id, String userName, String password, UserRole userRole, boolean isDeleted) {
}
