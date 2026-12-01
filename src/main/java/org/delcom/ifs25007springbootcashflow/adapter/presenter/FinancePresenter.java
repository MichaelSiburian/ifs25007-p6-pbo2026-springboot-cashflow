package org.delcom.ifs25007springbootcashflow.adapter.presenter;

import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format uang, tanggal, dan pesan (bukan tanggung jawab entity). */
public class FinancePresenter {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    /** Contoh: Rp 1,000,000.00 */
    public String formatMoney(long amount) {
        return String.format(Locale.US, "Rp %,d.00", amount);
    }

    /** Contoh: [3] Gaji | Rp 1,000,000.00 | [Pemasukan] */
    public String formatTransaction(Transaction transaction) {
        return "[" + transaction.id() + "] " + transaction.description() + " | "
                + formatMoney(transaction.amount()) + " | [" + transaction.type().label() + "]";
    }

    /** Contoh: Saldo: Rp 4,975,000.00 */
    public String formatBalance(long balance) {
        return "Saldo: " + formatMoney(balance);
    }

    public String formatDateTime(LocalDateTime dateTime) {
        return DATE_TIME.format(dateTime);
    }

    public String addedMessage(Transaction transaction) {
        return "Transaksi ditambahkan: " + formatTransaction(transaction);
    }

    public String deletedMessage(Transaction transaction) {
        return "Transaksi dihapus: " + formatTransaction(transaction);
    }

    public String savedCountMessage(int count) {
        return count + " transaksi dari AI berhasil disimpan";
    }
}
