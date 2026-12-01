package org.delcom.ifs25007springbootcashflow.domain.entity;

/** Pengguna aplikasi. id = 0 berarti belum disimpan. */
public record User(int id, String username, String passwordHash, String fullName, Role role, String photoPath) {

    public User withId(int newId) {
        return new User(newId, username, passwordHash, fullName, role, photoPath);
    }

    public User withProfile(String newFullName, String newPasswordHash) {
        return new User(id, username, newPasswordHash, newFullName, role, photoPath);
    }

    public User withPhoto(String newPhotoPath) {
        return new User(id, username, passwordHash, fullName, role, newPhotoPath);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
