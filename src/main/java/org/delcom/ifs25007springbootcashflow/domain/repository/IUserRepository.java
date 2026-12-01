package org.delcom.ifs25007springbootcashflow.domain.repository;

import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import java.util.Optional;

/** Port pengguna. */
public interface IUserRepository extends IRepository<User, Integer> {

    Optional<User> findByUsername(String username);
}
