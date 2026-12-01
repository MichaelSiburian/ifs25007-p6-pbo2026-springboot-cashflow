package org.delcom.ifs25007springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OpenAiFinanceServiceTest {

    private static final String CONTENT =
            "Berikut hasilnya:\\n```json\\n[{\\\"description\\\":\\\" Gaji \\\",\\\"amount\\\":5000000,"
                    + "\\\"type\\\":\\\"income\\\"},{\\\"description\\\":\\\"Makan\\\",\\\"amount\\\":25000.0,"
                    + "\\\"type\\\":\\\"EXPENSE\\\"}]\\n```";

    private HttpServer server;
    private String base;
    private final AtomicReference<String> authHeader = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok/chat/completions", exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            reply(exchange, 200, "{\"choices\":[{\"message\":{\"content\":\"" + CONTENT + "\"}}]}");
        });
        server.createContext("/error/chat/completions", exchange -> reply(exchange, 500, "{}"));
        server.createContext("/garbage/chat/completions", exchange -> reply(exchange, 200, "bukan json"));
        server.createContext("/slow/chat/completions", exchange -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            reply(exchange, 200, "{}");
        });
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private static void reply(com.sun.net.httpserver.HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    @Test
    void generatesTransactionsFromChatCompletion() throws DomainException {
        OpenAiFinanceService service = new OpenAiFinanceService(base + "/ok///", "kunci", "model-x");
        List<AiGeneratedTransaction> items = service.generateTransactions("gaji 5 juta \"kotor\"");
        assertEquals(2, items.size());
        assertEquals(new AiGeneratedTransaction("Gaji", 5_000_000L, TransactionType.INCOME), items.get(0));
        assertEquals(new AiGeneratedTransaction("Makan", 25_000L, TransactionType.EXPENSE), items.get(1));
        assertEquals("Bearer kunci", authHeader.get());
        assertTrue(requestBody.get().contains("\"model\":\"model-x\""));
        assertTrue(requestBody.get().contains("gaji 5 juta \\\"kotor\\\""));
    }

    @Test
    void requiresConfiguration() {
        assertThrows(DomainException.class, () -> new OpenAiFinanceService(" ", "k", "m").generateTransactions("x"));
        assertThrows(DomainException.class, () -> new OpenAiFinanceService(base, " ", "m").generateTransactions("x"));
        assertThrows(DomainException.class, () -> new OpenAiFinanceService(base, "k", " ").generateTransactions("x"));
    }

    @Test
    void failsOnHttpErrorAndGarbage() {
        assertTrue(assertThrows(DomainException.class,
                () -> new OpenAiFinanceService(base + "/error", "k", "m").generateTransactions("x"))
                .getMessage().contains("500"));
        assertThrows(DomainException.class,
                () -> new OpenAiFinanceService(base + "/garbage", "k", "m").generateTransactions("x"));
    }

    @Test
    void failsWhenServerUnreachable() {
        DomainException ex = assertThrows(DomainException.class,
                () -> new OpenAiFinanceService("http://127.0.0.1:1", "k", "m").generateTransactions("x"));
        assertTrue(ex.getMessage().startsWith("Gagal menghubungi"));
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    void restoresInterruptFlagWhenInterrupted() {
        Thread.currentThread().interrupt();
        try {
            assertThrows(DomainException.class,
                    () -> new OpenAiFinanceService(base + "/slow", "k", "m").generateTransactions("x"));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void parseResponseRejectsUnexpectedShapes() {
        String[] bad = {
            "{}",
            "{\"choices\":[]}",
            "{\"choices\":[{\"message\":{\"content\":\"tanpa array\"}}]}",
            "{\"choices\":[{\"message\":{\"content\":\"] lalu [\"}}]}",
            "{\"choices\":[{\"message\":{\"content\":\"[{\\\"description\\\":\\\"x\\\",\\\"amount\\\":1,\\\"type\\\":\\\"LAIN\\\"}]\"}}]}",
            "{\"choices\":[{\"message\":{\"content\":\"[{\\\"description\\\":\\\"x\\\",\\\"type\\\":\\\"INCOME\\\"}]\"}}]}"
        };
        for (String body : bad) {
            assertThrows(DomainException.class, () -> OpenAiFinanceService.parseResponse(body));
        }
    }

    @Test
    void parseItemsReadsPlainArrays() {
        assertEquals(1, OpenAiFinanceService.parseItems("[{\"description\":\"a\",\"amount\":2,\"type\":\"INCOME\"}]").size());
        assertTrue(OpenAiFinanceService.parseItems("[]").isEmpty());
    }

    @Test
    void chatUrlStripsTrailingSlashes() {
        assertEquals("http://x/v1/chat/completions", new OpenAiFinanceService(" http://x/v1// ", "k", "m").chatUrl());
    }
}
