package org.delcom.jeckspringbootulos.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.support.Fixtures;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Memakai server HTTP lokal (JDK), jadi tidak pernah memanggil API nyata. */
class OpenAiUlosAdvisorTest {

    private static final String ITEM =
            "[{\"ulosType\":\"Sadum\",\"purpose\":\"Acara\",\"ownedUlosName\":\"Ulos A\",\"reason\":\"Baik\"}]";
    private static final AdviceRequest REQUEST =
            new AdviceRequest("Pernikahan adat", "orang tua", LocalDate.of(2026, 12, 20), "catatan");
    private static final List<Ulos> COLLECTION = List.of(Fixtures.ulos("Ulos A", "Sadum", UlosCondition.BAIK, 2));

    private HttpServer server;
    private volatile String lastBody;
    private volatile String lastAuth;

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String serve(int status, String body) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            lastBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            lastAuth = exchange.getRequestHeaders().getFirst("Authorization");
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1/chat/completions";
    }

    private static String chat(String content) {
        String escaped = content.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        return "{\"choices\":[{\"message\":{\"content\":\"" + escaped + "\"}}]}";
    }

    private static OpenAiUlosAdvisor advisor(String url) {
        return new OpenAiUlosAdvisor(HttpClient.newHttpClient(), url, "kunci-rahasia", "model-uji");
    }

    @Test
    void returnsParsedSuggestionsAndSendsPrompt() throws IOException {
        String url = serve(200, chat("```json\n" + ITEM + "\n```"));
        List<UlosSuggestion> result = advisor(url).advise(REQUEST, COLLECTION);
        assertEquals(1, result.size());
        assertEquals("Ulos A", result.get(0).ownedUlosName());
        assertEquals("Bearer kunci-rahasia", lastAuth);
        assertTrue(lastBody.contains("model-uji"));
        assertTrue(lastBody.contains("Pernikahan adat"));
        assertTrue(lastBody.contains("Ulos A (Sadum, BAIK)"));
    }

    @Test
    void failsOnHttpError() throws IOException {
        String url = serve(500, "{}");
        DomainException e = assertThrows(DomainException.class, () -> advisor(url).advise(REQUEST, COLLECTION));
        assertTrue(e.getMessage().contains("500"));
    }

    @Test
    void failsWhenServerIsUnreachable() throws IOException {
        String url = serve(200, "{}");
        server.stop(0);
        assertThrows(DomainException.class, () -> advisor(url).advise(REQUEST, COLLECTION));
    }

    @Test
    void restoresInterruptFlag() throws IOException {
        String url = serve(200, chat(ITEM));
        Thread.currentThread().interrupt();
        try {
            assertThrows(DomainException.class, () -> advisor(url).advise(REQUEST, COLLECTION));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void extractContentRejectsMalformedResponses() {
        assertEquals("isi", OpenAiUlosAdvisor.extractContent(chat("isi")));
        assertThrows(DomainException.class, () -> OpenAiUlosAdvisor.extractContent("bukan json"));
        assertThrows(DomainException.class, () -> OpenAiUlosAdvisor.extractContent("null"));
        assertThrows(DomainException.class, () -> OpenAiUlosAdvisor.extractContent("{}"));
        assertThrows(DomainException.class, () -> OpenAiUlosAdvisor.extractContent("{\"choices\":[]}"));
        assertThrows(DomainException.class, () -> OpenAiUlosAdvisor.extractContent("{\"choices\":[{}]}"));
        assertThrows(DomainException.class,
                () -> OpenAiUlosAdvisor.extractContent("{\"choices\":[{\"message\":{}}]}"));
    }

    @Test
    void completionsUrlAcceptsBaseOrFullUrl() {
        assertEquals("https://api.openai.com/v1/chat/completions",
                OpenAiUlosAdvisor.completionsUrl("https://api.openai.com/v1"));
        assertEquals("https://api.openai.com/v1/chat/completions",
                OpenAiUlosAdvisor.completionsUrl(" https://api.openai.com/v1/ "));
        assertEquals("https://x.test/chat/completions",
                OpenAiUlosAdvisor.completionsUrl("https://x.test/chat/completions"));
    }
}
