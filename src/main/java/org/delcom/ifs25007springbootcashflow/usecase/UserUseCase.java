package org.delcom.ifs25007springbootcashflow.usecase;

import org.delcom.ifs25007springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import java.util.List;

/** Daftar pengguna dan pengelolaan profil. */
public class UserUseCase {

    private final IUserRepository users;

    public UserUseCase(IUserRepository users) {
        this.users = users;
    }

    public List<User> listUsers() {
        return users.findAll();
    }

    public User getUser(int id) throws DomainException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna", id));
    }

    /** Password baru kosong berarti password tidak diubah. */
    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User user = getUser(id);
        String name = AuthUseCase.clean(fullName);
        if (name.isEmpty()) {
            throw new ValidationException("Nama lengkap tidak boleh kosong");
        }
        String hash = user.passwordHash();
        if (!AuthUseCase.clean(newPassword).isEmpty()) {
            AuthUseCase.validatePassword(newPassword);
            hash = PasswordHasher.hash(newPassword);
        }
        return users.save(user.withProfile(name, hash));
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        return users.save(getUser(id).withPhoto(photoPath));
    }
}
