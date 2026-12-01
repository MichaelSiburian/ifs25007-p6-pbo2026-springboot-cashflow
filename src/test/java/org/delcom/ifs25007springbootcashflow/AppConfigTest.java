package org.delcom.ifs25007springbootcashflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.delcom.ifs25007springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25007springbootcashflow.config.AppConfig;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25007springbootcashflow.usecase.FinanceUseCase;
import java.nio.file.Files;
import java.util.UUID;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

class AppConfigTest {

    @Test
    void wiresAllBeansAndSeedsAdmin() throws Exception {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        DataSource dataSource = ds;
        String dir = Files.createTempDirectory("cashflow-config").toString();
        AppConfig config = new AppConfig(dir);

        IUserRepository users = config.userRepository(dataSource);
        ITransactionRepository transactions = config.transactionRepository(dataSource, users);
        AuthUseCase auth = config.authUseCase(users);
        FinanceUseCase finance = config.financeUseCase(transactions);

        assertNotNull(config.userUseCase(users));
        assertNotNull(config.financePresenter());
        assertTrue(config.financeAiService("http://x", "k", "m") instanceof OpenAiFinanceService);
        assertNotNull(config.financeAiUseCase(config.financeAiService("", "", ""), finance));
        assertEquals(java.nio.file.Path.of(dir).toAbsolutePath().normalize(), config.fileStorage().root());

        config.seedRootAdmin(auth, "root", "rahasia").run(null);
        assertTrue(users.findByUsername("root").orElseThrow().isAdmin());

        int id = users.findByUsername("root").orElseThrow().id();
        finance.addTransaction(id, "Tes", 10L, TransactionType.INCOME, null);
        assertEquals(1, transactions.findByUserId(id).size());
    }

    @Test
    void mapsUploadsDirectory() {
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class, RETURNS_DEEP_STUBS);
        new AppConfig("target/test-uploads-map").addResourceHandlers(registry);
        verify(registry).addResourceHandler("/uploads/**");
    }
}
