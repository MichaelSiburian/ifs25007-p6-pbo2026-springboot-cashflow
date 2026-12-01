package org.delcom.ifs25007springbootcashflow.domain.repository;

import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import java.util.List;

/** Port AI: mengubah catatan teks bebas menjadi daftar transaksi. */
public interface IFinanceAiService {

    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
