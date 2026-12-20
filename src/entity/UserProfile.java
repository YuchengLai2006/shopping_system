package entity;

import enums.UserRole;

public record UserProfile(int userID, String displayName, String phoneNumber, String address) {
}
