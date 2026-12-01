package org.delcom.ifs25007springbootcashflow.usecase;

import org.delcom.ifs25007springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25007springbootcashflow.domain.repository.ITransactionRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Proses bisnis cashflow (tanpa I/O UI). */
public class FinanceUseCase {

    static final int MAX_DESCRIPTION = 500;

    private final ITransactionRepository transactions;

    public FinanceUseCase(ITransactionRepository transactions) {
        this.transactions = transactions;
    }

    public Transaction addTransaction(int userId, String description, String amountText, TransactionType type,
            String proofPath) throws DomainException {
        long amount;
        try {
            amount = Long.parseLong(AuthUseCase.clean(amountText));
        } catch (NumberFormatException e) {
            throw new ValidationException("Jumlah harus berupa angka bulat (tanpa titik atau koma)");
        }
        return addTransaction(userId, description, amount, type, proofPath);
    }

    public Transaction addTransaction(int userId, String description, long amount, TransactionType type,
            String proofPath) throws DomainException {
        if (userId <= 0) {
            throw new ValidationException("ID pengguna tidak valid");
        }
        String text = AuthUseCase.clean(description);
        if (text.isEmpty()) {
            throw new ValidationException("Keterangan tidak boleh kosong");
        }
        if (text.length() > MAX_DESCRIPTION) {
            throw new ValidationException("Keterangan maksimal " + MAX_DESCRIPTION + " karakter");
        }
        if (amount <= 0) {
            throw new ValidationException("Jumlah harus lebih dari nol");
        }
        if (type == null) {
            throw new ValidationException("Tipe transaksi wajib dipilih");
        }
        return transactions.save(new Transaction(0, userId, text, amount, type, proofPath, LocalDateTime.now()));
    }

    public Transaction getTransaction(int id) throws DomainException {
        if (id <= 0) {
            throw new ValidationException("ID transaksi tidak valid");
        }
        return transactions.findById(id).orElseThrow(() -> new EntityNotFoundException("Transaksi", id));
    }

    public void deleteTransaction(int userId, int id) throws DomainException {
        ownedTransaction(userId, id);
        transactions.deleteById(id);
    }

    public Transaction updateProof(int userId, int id, String proofPath) throws DomainException {
        return transactions.save(ownedTransaction(userId, id).withProofPath(proofPath));
    }

    /** Daftar transaksi: cari keterangan, filter tipe, urutan (default terbaru di atas). */
    public List<Transaction> listTransactions(int userId, String keyword, TransactionTypeFilter filter,
            SortOption sort) {
        String needle = Objects.requireNonNullElse(keyword, "").trim().toLowerCase(Locale.ROOT);
        TransactionTypeFilter typeFilter = Objects.requireNonNullElse(filter, TransactionTypeFilter.ALL);
        SortOption order = Objects.requireNonNullElse(sort, SortOption.NEWEST_FIRST);
        return transactions.findByUserId(userId).stream()
                .filter(typeFilter::matches)
                .filter(t -> t.description().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(order.comparator())
                .toList();
    }

    public FinanceSummary getSummary(int userId) {
        List<Transaction> all = transactions.findByUserId(userId);
        return new FinanceSummary(all.size(), sum(all, TransactionType.INCOME), sum(all, TransactionType.EXPENSE));
    }

    /** Saldo = total pemasukan - total pengeluaran. */
    public long getBalance(int userId) {
        return getSummary(userId).balance();
    }

    private Transaction ownedTransaction(int userId, int id) throws DomainException {
        Transaction transaction = getTransaction(id);
        if (transaction.userId() != userId) {
            throw new ValidationException("Transaksi bukan milik Anda");
        }
        return transaction;
    }

    private static long sum(List<Transaction> all, TransactionType type) {
        return all.stream().filter(t -> t.type() == type).mapToLong(Transaction::amount).sum();
    }
}
