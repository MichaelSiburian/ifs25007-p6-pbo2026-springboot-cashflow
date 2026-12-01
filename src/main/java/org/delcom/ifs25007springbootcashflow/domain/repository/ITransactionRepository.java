package org.delcom.ifs25007springbootcashflow.domain.repository;

import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import java.util.List;

/** Port transaksi. findByUserId diurutkan terbaru di atas. */
public interface ITransactionRepository extends IRepository<Transaction, Integer> {

    List<Transaction> findByUserId(int userId);
}
