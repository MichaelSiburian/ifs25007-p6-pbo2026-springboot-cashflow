package org.delcom.ifs25007springbootcashflow.domain.entity;

import java.time.LocalDateTime;

/** Transaksi keuangan milik satu pengguna. id = 0 berarti belum disimpan. */
public record Transaction(
        int id,
        int userId,
        String description,
        long amount,
        TransactionType type,
        String proofPath,
        LocalDateTime createdAt) {

    public Transaction withId(int newId) {
        return new Transaction(newId, userId, description, amount, type, proofPath, createdAt);
    }

    public Transaction withProofPath(String newProofPath) {
        return new Transaction(id, userId, description, amount, type, newProofPath, createdAt);
    }

    /** Jumlah bertanda: pemasukan positif, pengeluaran negatif. */
    public long signedAmount() {
        return type == TransactionType.INCOME ? amount : -amount;
    }
}
