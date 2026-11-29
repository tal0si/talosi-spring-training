package com.talosi.superfight.arena.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import com.talosi.superfight.arena.dto.ArenaCallbackUpdateRequest;
import com.talosi.superfight.arena.dto.ArenaFight;
import com.talosi.superfight.arena.dto.ArenaMe;
import com.talosi.superfight.arena.dto.ArenaParticipant;
import com.talosi.superfight.arena.dto.ArenaPingResult;
import com.talosi.superfight.arena.dto.ArenaRegisterRequest;
import com.talosi.superfight.arena.dto.ArenaRegisterResponse;

public class ArenaClient {
    private final RestClient client;

    public ArenaClient(String arenaUrl) {
        this(builder(arenaUrl));
    }

    ArenaClient(RestClient.Builder builder) {
        this.client = builder
                .defaultStatusHandler(status -> !status.is2xxSuccessful(),
                        (request, response) -> { throw new ArenaApiException(response.getStatusCode().value()); })
                .build();
    }

    public ArenaRegisterResponse register(ArenaRegisterRequest request, String joinCode) {
        ArenaRegisterResponse result = requireBody(client.post().uri("/api/participants")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers -> {
                    if (joinCode != null && !joinCode.isBlank()) {
                        headers.set("X-Join-Code", joinCode);
                    }
                })
                .body(Objects.requireNonNull(request, "request"))
                .retrieve().body(ArenaRegisterResponse.class));
        if (result.getToken() == null || result.getToken().isBlank()
                || result.getArenaCallToken() == null || result.getArenaCallToken().isBlank()) {
            throw new IllegalStateException("Réponse d'inscription sans les deux tokens requis");
        }
        return result;
    }

    public List<ArenaParticipant> participants() {
        return requireBody(client.get().uri("/api/participants").retrieve()
                .body(new ParameterizedTypeReference<List<ArenaParticipant>>() {}));
    }

    public List<ArenaFight> fights() {
        return requireBody(client.get().uri("/api/fights").retrieve()
                .body(new ParameterizedTypeReference<List<ArenaFight>>() {}));
    }

    public ArenaFight fight(String fightId) {
        return requireBody(client.get().uri("/api/fights/{fightId}", fightId)
                .retrieve().body(ArenaFight.class));
    }

    public ArenaMe me(String token) {
        return requireBody(client.get().uri("/api/me")
                .headers(headers -> headers.setBearerAuth(requireToken(token)))
                .retrieve().body(ArenaMe.class));
    }

    public ArenaMe updateCallback(String token, String callbackUrl) {
        return requireBody(client.put().uri("/api/me/callback")
                .headers(headers -> headers.setBearerAuth(requireToken(token)))
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ArenaCallbackUpdateRequest(callbackUrl))
                .retrieve().body(ArenaMe.class));
    }

    public ArenaPingResult ping(String token) {
        return requireBody(client.post().uri("/api/me/ping")
                .headers(headers -> headers.setBearerAuth(requireToken(token)))
                .retrieve().body(ArenaPingResult.class));
    }

    public void unregister(String token) {
        client.delete().uri("/api/me")
                .headers(headers -> headers.setBearerAuth(requireToken(token)))
                .retrieve().toBodilessEntity();
    }

    private static RestClient.Builder builder(String arenaUrl) {
        URI uri = URI.create(Objects.requireNonNull(arenaUrl, "arenaUrl"));
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null
                || (uri.getPath() != null && !uri.getPath().isEmpty() && !"/".equals(uri.getPath()))) {
            throw new IllegalArgumentException("L'URL de l'arène doit être une URL HTTP(S) de base sans chemin");
        }
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2))
                .followRedirects(HttpClient.Redirect.NEVER).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(15));
        return RestClient.builder().baseUrl(uri.toString()).requestFactory(factory);
    }

    private static String requireToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Le token participant est requis");
        }
        return token;
    }

    private static <T> T requireBody(T body) {
        if (body == null) {
            throw new IllegalStateException("L'arène a renvoyé une réponse sans corps");
        }
        return body;
    }
}
