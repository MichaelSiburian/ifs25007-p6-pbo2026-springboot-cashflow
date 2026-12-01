package org.delcom.ifs25007springbootcashflow.usecase;

import org.delcom.ifs25007springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25007springbootcashflow.domain.entity.Role;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;

/** Registrasi, login, dan seed admin. */
public class AuthUseCase {

    static final int MIN_PASSWORD_LENGTH = 6;
    private static final String LOGIN_FAILED = "Username atau password salah";

    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) {
        this.users = users;
    }

    public User register(String username, String password, String fullName) throws DomainException {
        String name = clean(username);
        if (name.length() < 3 || !name.matches("[A-Za-z0-9._-]+")) {
            throw new ValidationException("Username minimal 3 karakter (huruf, angka, titik, strip, garis bawah)");
        }
        validatePassword(password);
        if (users.findByUsername(name).isPresent()) {
            throw new ValidationException("Username sudah digunakan");
        }
        String display = clean(fullName);
        return users.save(new User(0, name, PasswordHasher.hash(password), display.isEmpty() ? name : display,
                Role.USER, null));
    }

    public User login(String username, String password) throws DomainException {
        User user = users.findByUsername(clean(username)).orElseThrow(() -> new ValidationException(LOGIN_FAILED));
        if (password == null || !PasswordHasher.verify(password, user.passwordHash())) {
            throw new ValidationException(LOGIN_FAILED);
        }
        return user;
    }

    /** Membuat admin dari konfigurasi ROOT_* bila belum ada. */
    public User ensureRootAdmin(String username, String password) throws DomainException {
        String name = clean(username);
        if (name.isEmpty() || clean(password).isEmpty()) {
            throw new ValidationException("ROOT_USERNAME dan ROOT_PASSWORD wajib diisi");
        }
        return users.findByUsername(name)
                .orElseGet(() -> users.save(new User(0, name, PasswordHasher.hash(password), "Administrator",
                        Role.ADMIN, null)));
    }

    static void validatePassword(String password) throws ValidationException {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD_LENGTH + " karakter");
        }
    }

    static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
