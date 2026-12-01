package org.delcom.ifs25007springbootcashflow.domain.entity;

import java.util.Comparator;

/** Pilihan pengurutan transaksi. Default UI: NEWEST_FIRST. */
public enum SortOption {
    NEWEST_FIRST(
            "Terbaru di atas",
            Comparator.comparing(Transaction::createdAt).thenComparing(Transaction::id).reversed()),
    OLDEST_FIRST(
            "Terlama di atas",
            Comparator.comparing(Transaction::createdAt).thenComparing(Transaction::id)),
    AMOUNT_HIGH(
            "Jumlah terbesar",
            Comparator.comparingLong(Transaction::amount).reversed().thenComparing(Transaction::id)),
    AMOUNT_LOW(
            "Jumlah terkecil",
            Comparator.comparingLong(Transaction::amount).thenComparing(Transaction::id)),
    DESCRIPTION_AZ(
            "Keterangan A-Z",
            Comparator.comparing((Transaction t) -> t.description().toLowerCase())
                    .thenComparing(Transaction::id)),
    TYPE(
            "Tipe transaksi",
            Comparator.comparing(Transaction::type).thenComparing(Transaction::id));

    private final String label;
    private final Comparator<Transaction> comparator;

    SortOption(String label, Comparator<Transaction> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Transaction> comparator() {
        return comparator;
    }
}
