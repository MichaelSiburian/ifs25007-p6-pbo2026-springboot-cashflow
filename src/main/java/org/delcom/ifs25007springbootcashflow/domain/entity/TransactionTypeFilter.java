package org.delcom.ifs25007springbootcashflow.domain.entity;

/** Filter tipe transaksi. */
public enum TransactionTypeFilter {
    ALL("Semua tipe", null),
    INCOME("Pemasukan", TransactionType.INCOME),
    EXPENSE("Pengeluaran", TransactionType.EXPENSE);

    private final String label;
    private final TransactionType type;

    TransactionTypeFilter(String label, TransactionType type) {
        this.label = label;
        this.type = type;
    }

    public String label() {
        return label;
    }

    public boolean matches(Transaction transaction) {
        return type == null || type == transaction.type();
    }
}
