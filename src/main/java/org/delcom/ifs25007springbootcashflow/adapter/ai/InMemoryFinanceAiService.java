package org.delcom.ifs25007springbootcashflow.adapter.ai;

import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;

/** Stub AI deterministik untuk unit test (tanpa jaringan). */
public class InMemoryFinanceAiService implements IFinanceAiService {

    private final List<AiGeneratedTransaction> results;
    private DomainException failure;
    private String lastPrompt;

    public InMemoryFinanceAiService() {
        this(List.of(
                new AiGeneratedTransaction("Gaji bulanan", 5_000_000L, TransactionType.INCOME),
                new AiGeneratedTransaction("Makan siang", 25_000L, TransactionType.EXPENSE)));
    }

    public InMemoryFinanceAiService(List<AiGeneratedTransaction> results) {
        this.results = results;
    }

    public void failWith(DomainException exception) {
        this.failure = exception;
    }

    public String lastPrompt() {
        return lastPrompt;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        lastPrompt = prompt;
        if (failure != null) {
            throw failure;
        }
        return results;
    }
}
