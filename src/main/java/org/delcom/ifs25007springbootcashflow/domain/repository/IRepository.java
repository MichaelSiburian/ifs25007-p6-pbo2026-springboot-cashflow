package org.delcom.ifs25007springbootcashflow.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Port CRUD generik. */
public interface IRepository<T, ID> {

    /** Simpan (insert bila belum punya ID, update bila sudah). */
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    /** @return true bila ada data yang terhapus. */
    boolean deleteById(ID id);

    default List<T> findBy(Predicate<T> predicate) {
        return findAll().stream().filter(predicate).toList();
    }
}
