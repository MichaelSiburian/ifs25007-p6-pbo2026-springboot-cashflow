package org.delcom.ifs25007springbootcashflow.usecase;

/** Ringkasan keuangan satu pengguna. */
public record FinanceSummary(int count, long income, long expense) {

    public long balance() {
        return income - expense;
    }
}
