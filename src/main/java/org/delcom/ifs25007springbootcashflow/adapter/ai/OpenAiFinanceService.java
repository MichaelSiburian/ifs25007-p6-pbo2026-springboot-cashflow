package org.delcom.ifs25007springbootcashflow.adapter.ai;

import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.repository.IFinanceAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Adapter HTTP ke API OpenAI-compatible (OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL). */
public class OpenAiFinanceService implements IFinanceAiService {

    static final String SYSTEM_PROMPT = "Kamu adalah asisten pencatat keuangan. Ubah catatan pengguna menjadi daftar "
            + "transaksi. Balas HANYA dengan JSON array tanpa teks lain. Setiap elemen berbentuk "
            + "{\"description\": string, \"amount\": bilangan bulat positif dalam rupiah tanpa pemisah, "
            + "\"type\": \"INCOME\" atau \"EXPENSE\"}.";

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient client;

    public OpenAiFinanceService(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
    }

    OpenAiFinanceService(String endpoint, String apiKey, String model, HttpClient client) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.client = client;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (endpoint.isBlank() || apiKey.isBlank() || model.isBlank()) {
            throw new DomainException("OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL wajib diisi");
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(chatUrl()))
                .timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody(prompt)))
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new DomainException("Gagal menghubungi layanan AI: " + e.getMessage(), e);
        }
        if (response.statusCode() != 200) {
            throw new DomainException("Layanan AI mengembalikan status " + response.statusCode());
        }
        return parseResponse(response.body());
    }

    String chatUrl() {
        return endpoint.trim().replaceAll("/+$", "") + "/chat/completions";
    }

    String requestBody(String prompt) {
        return "{\"model\":" + Json.quote(model) + ",\"temperature\":0.2,\"messages\":["
                + "{\"role\":\"system\",\"content\":" + Json.quote(SYSTEM_PROMPT) + "},"
                + "{\"role\":\"user\",\"content\":" + Json.quote(prompt) + "}]}";
    }

    static List<AiGeneratedTransaction> parseResponse(String body) throws DomainException {
        try {
            Map<?, ?> root = (Map<?, ?>) Json.parse(body);
            Map<?, ?> first = (Map<?, ?>) ((List<?>) root.get("choices")).get(0);
            Map<?, ?> message = (Map<?, ?>) first.get("message");
            return parseItems((String) message.get("content"));
        } catch (RuntimeException e) {
            throw new DomainException("Respons AI tidak valid: " + e.getMessage(), e);
        }
    }

    static List<AiGeneratedTransaction> parseItems(String content) {
        int start = content.indexOf('[');
        int end = content.lastIndexOf(']');
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("Array JSON tidak ditemukan");
        }
        return ((List<?>) Json.parse(content.substring(start, end + 1))).stream()
                .map(item -> toTransaction((Map<?, ?>) item))
                .toList();
    }

    private static AiGeneratedTransaction toTransaction(Map<?, ?> item) {
        String description = ((String) item.get("description")).trim();
        long amount = ((Number) item.get("amount")).longValue();
        TransactionType type = TransactionType.valueOf(((String) item.get("type")).trim().toUpperCase(Locale.ROOT));
        return new AiGeneratedTransaction(description, amount, type);
    }
}
