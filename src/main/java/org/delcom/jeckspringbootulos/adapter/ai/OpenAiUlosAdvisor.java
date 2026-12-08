package org.delcom.jeckspringbootulos.adapter.ai;

import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.repository.IUlosAdviceService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Adapter HTTP untuk layanan yang kompatibel dengan OpenAI (chat completions). */
public class OpenAiUlosAdvisor implements IUlosAdviceService {

    static final String SYSTEM_PROMPT = "Anda penasihat pemilihan ulos untuk acara adat Batak. "
            + "Kembalikan HANYA JSON array: "
            + "[{\"ulosType\":string,\"purpose\":string,\"ownedUlosName\":string|null,\"reason\":string}]. "
            + "Pilih dari koleksi pengguna bila ada; isi ownedUlosName dengan null bila tidak ada yang cocok. "
            + "Jangan menyebut aturan adat yang tidak Anda yakini.";

    record ChatResponse(List<Choice> choices) {
    }

    record Choice(Message message) {
    }

    record Message(String content) {
    }

    private final HttpClient http;
    private final String endpoint;
    private final String apiKey;
    private final String model;

    public OpenAiUlosAdvisor(HttpClient http, String endpoint, String apiKey, String model) {
        this.http = http;
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
    }

    /** Menerima base URL (https://api.openai.com/v1) maupun URL lengkap .../chat/completions. */
    public static String completionsUrl(String endpoint) {
        String base = endpoint.strip();
        if (base.endsWith("/chat/completions")) {
            return base;
        }
        return (base.endsWith("/") ? base.substring(0, base.length() - 1) : base) + "/chat/completions";
    }

    @Override
    public List<UlosSuggestion> advise(AdviceRequest request, List<Ulos> collection) {
        HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(buildBody(request, collection)))
                .build();
        try {
            HttpResponse<String> response = http.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new DomainException("Layanan AI gagal (HTTP " + response.statusCode() + ")");
            }
            return AdviceJsonParser.parse(extractContent(response.body()));
        } catch (IOException e) {
            throw new DomainException("Gagal menghubungi layanan AI", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan", e);
        }
    }

    String buildBody(AdviceRequest request, List<Ulos> collection) {
        String owned = collection.stream()
                .map(u -> "- " + u.name() + " (" + u.type() + ", " + u.condition() + ")")
                .collect(Collectors.joining("\n"));
        String user = "Acara: " + request.event()
                + "\nPeran saya: " + request.role()
                + "\nTanggal: " + request.eventDate()
                + "\nCatatan: " + request.note()
                + "\nKoleksi saya:\n" + owned;
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content", user)));
        return JsonCodec.write(body);
    }

    static String extractContent(String body) {
        ChatResponse parsed;
        try {
            parsed = JsonCodec.read(body, ChatResponse.class);
        } catch (RuntimeException e) {
            throw new DomainException("Respons AI tidak valid", e);
        }
        if (parsed == null || parsed.choices() == null || parsed.choices().isEmpty()
                || parsed.choices().get(0).message() == null
                || parsed.choices().get(0).message().content() == null) {
            throw new DomainException("Respons AI kosong");
        }
        return parsed.choices().get(0).message().content();
    }
}
