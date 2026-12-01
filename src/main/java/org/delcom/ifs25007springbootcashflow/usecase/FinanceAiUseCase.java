package org.delcom.ifs25007springbootcashflow.usecase;

import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25007springbootcashflow.domain.repository.IFinanceAiService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Generate transaksi dari prompt lewat port AI, lalu simpan hasil yang disetujui. */
public class FinanceAiUseCase {

    private final IFinanceAiService ai;
    private final FinanceUseCase finance;

    public FinanceAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        this.ai = ai;
        this.finance = finance;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (AuthUseCase.clean(prompt).isEmpty()) {
            throw new ValidationException("Prompt tidak boleh kosong");
        }
        return ai.generateTransactions(prompt.trim());
    }

    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws DomainException {
        List<AiGeneratedTransaction> source = Objects.requireNonNullElse(items, List.of());
        if (source.isEmpty()) {
            throw new ValidationException("Tidak ada transaksi untuk disimpan");
        }
        List<Transaction> saved = new ArrayList<>();
        for (AiGeneratedTransaction item : source) {
            saved.add(finance.addTransaction(userId, item.description(), item.amount(), item.type(), null));
        }
        return saved;
    }
}
