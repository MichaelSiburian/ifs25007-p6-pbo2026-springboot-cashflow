package org.delcom.ifs25007springbootcashflow.adapter.repository;

import org.delcom.ifs25007springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.repository.ITransactionRepository;
import java.util.List;

/** Repository transaksi in-memory. */
public class TransactionRepository extends InMemoryRepository<Transaction> implements ITransactionRepository {

    @Override
    protected int idOf(Transaction entity) {
        return entity.id();
    }

    @Override
    protected Transaction withId(Transaction entity, int id) {
        return entity.withId(id);
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return findBy(t -> t.userId() == userId).stream().sorted(SortOption.NEWEST_FIRST.comparator()).toList();
    }
}
