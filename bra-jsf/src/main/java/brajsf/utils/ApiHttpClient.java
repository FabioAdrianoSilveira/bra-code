package brajsf.utils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Properties;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@ApplicationScoped
public class ApiHttpClient {

    private String baseUrl;
    private int timeoutSeconds;
    private HttpClient httpClient;

    @PostConstruct
    public void init() {
        Properties props = new Properties();
        try (InputStream is = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("bra-config.properties")) {
            if (is != null) {
                props.load(is);
            } else {
                log.warn("Arquivo bra-config.properties não encontrado. Usando valores padrão.");
            }
        } catch (IOException e) {
            log.error("Erro ao carregar bra-config.properties: {}", e.getMessage(), e);
        }

        String envUrl = System.getenv("BRA_API_BASE_URL");
        this.baseUrl = (envUrl != null && !envUrl.isBlank())
                ? envUrl.trim()
                : props.getProperty("bra.api.base.url", "http://localhost:8081/api/v1").trim();
        this.timeoutSeconds = Integer.parseInt(props.getProperty("bra.api.timeout.seconds", "15"));

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();

        log.info("ApiHttpClient inicializado com baseUrl={} e timeout={}s", baseUrl, timeoutSeconds);
    }

    public HttpResponse<String> get(String path) throws IOException, InterruptedException {
        URI uri = URI.create(baseUrl + path);
        log.debug("Executando GET em {}", uri);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        log.debug("Resposta GET {} -> status={}", uri, response.statusCode());
        return response;
    }

    public HttpResponse<String> post(String path, String jsonBody) throws IOException, InterruptedException {
        URI uri = URI.create(baseUrl + path);
        log.debug("Executando POST em {}", uri);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody == null ? "" : jsonBody, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        log.debug("Resposta POST {} -> status={}", uri, response.statusCode());
        return response;
    }

    public HttpResponse<String> put(String path, String jsonBody) throws IOException, InterruptedException {
        URI uri = URI.create(baseUrl + path);
        log.debug("Executando PUT em {}", uri);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody == null ? "" : jsonBody, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        log.debug("Resposta PUT {} -> status={}", uri, response.statusCode());
        return response;
    }

    public HttpResponse<String> delete(String path) throws IOException, InterruptedException {
        URI uri = URI.create(baseUrl + path);
        log.debug("Executando DELETE em {}", uri);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Accept", "application/json")
                .DELETE()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        log.debug("Resposta DELETE {} -> status={}", uri, response.statusCode());
        return response;
    }
}