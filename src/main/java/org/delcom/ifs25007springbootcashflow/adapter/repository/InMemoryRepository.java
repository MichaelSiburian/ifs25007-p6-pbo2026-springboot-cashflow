package org.delcom.ifs25007springbootcashflow.adapter.repository;

import org.delcom.ifs25007springbootcashflow.domain.repository.IRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Dasar repository in-memory (untuk unit test). */
public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {

    private final Map<Integer, T> store = new LinkedHashMap<>();
    private int nextId = 1;

    protected abstract int idOf(T entity);

    protected abstract T withId(T entity, int id);

    @Override
    public synchronized T save(T entity) {
        T saved = idOf(entity) == 0 ? withId(entity, nextId++) : entity;
        store.put(idOf(saved), saved);
        return saved;
    }

    @Override
    public synchronized Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized boolean deleteById(Integer id) {
        return store.remove(id) != null;
    }
}
