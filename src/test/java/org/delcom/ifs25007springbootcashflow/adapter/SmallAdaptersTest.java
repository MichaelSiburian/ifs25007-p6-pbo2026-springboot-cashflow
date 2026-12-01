package org.delcom.ifs25007springbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25007springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25007springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class SmallAdaptersTest {

    private final FinancePresenter presenter = new FinancePresenter();
    private final Transaction tx = new Transaction(3, 1, "Gaji", 1_000_000, TransactionType.INCOME, null,
            LocalDateTime.of(2026, 11, 5, 9, 7));

    @Test
    void presenterFormatsMoneyAndText() {
        assertEquals("Rp 1,000,000.00", presenter.formatMoney(1_000_000));
        assertEquals("Rp 0.00", presenter.formatMoney(0));
        assertEquals("[3] Gaji | Rp 1,000,000.00 | [Pemasukan]", presenter.formatTransaction(tx));
        assertEquals("Saldo: Rp 4,975,000.00", presenter.formatBalance(4_975_000));
        assertTrue(presenter.formatDateTime(tx.createdAt()).contains("2026"));
        assertTrue(presenter.formatDateTime(tx.createdAt()).endsWith("09:07"));
        assertEquals("Transaksi ditambahkan: [3] Gaji | Rp 1,000,000.00 | [Pemasukan]", presenter.addedMessage(tx));
        assertEquals("Transaksi dihapus: [3] Gaji | Rp 1,000,000.00 | [Pemasukan]", presenter.deletedMessage(tx));
        assertEquals("2 transaksi dari AI berhasil disimpan", presenter.savedCountMessage(2));
    }

    @Test
    void inMemoryAiReturnsConfiguredItems() throws DomainException {
        List<AiGeneratedTransaction> custom = List.of(new AiGeneratedTransaction("a", 1, TransactionType.INCOME));
        InMemoryFinanceAiService ai = new InMemoryFinanceAiService(custom);
        assertNull(ai.lastPrompt());
        assertEquals(custom, ai.generateTransactions("p"));
        assertEquals("p", ai.lastPrompt());
        ai.failWith(new DomainException("gagal"));
        assertThrows(DomainException.class, () -> ai.generateTransactions("q"));
        assertEquals(2, new InMemoryFinanceAiService().generateTransactions("z").size());
    }

    @Test
    void fileStorageStoresAllowedImages() throws Exception {
        Path dir = Files.createTempDirectory("cashflow-upload").resolve("sub");
        FileStorage storage = new FileStorage(dir.toString());
        assertEquals(dir.toAbsolutePath().normalize(), storage.root());
        String name = storage.store("Bukti.PNG", new ByteArrayInputStream(new byte[] {1, 2, 3}));
        assertTrue(name.endsWith(".png"));
        assertEquals(3L, Files.size(storage.root().resolve(name)));
        assertEquals("/uploads/" + name, storage.urlFor(name));
    }

    @Test
    void fileStorageRejectsOtherFormats() {
        FileStorage storage = new FileStorage("target/test-uploads-reject");
        assertThrows(ValidationException.class, () -> storage.store("virus.exe", new ByteArrayInputStream(new byte[0])));
        assertThrows(ValidationException.class, () -> storage.store("tanpaekstensi", new ByteArrayInputStream(new byte[0])));
        assertThrows(ValidationException.class, () -> storage.store(null, new ByteArrayInputStream(new byte[0])));
    }

    @Test
    void fileStorageWrapsIoFailures() throws Exception {
        FileStorage storage = new FileStorage(Files.createTempDirectory("cashflow-upload-io").toString());
        InputStream broken = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("rusak");
            }
        };
        assertTrue(assertThrows(DomainException.class, () -> storage.store("a.jpg", broken))
                .getMessage().contains("rusak"));
    }
}
