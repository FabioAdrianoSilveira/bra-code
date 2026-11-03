package brajsf.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

import brajsf.model.Torcedor;
import brajsf.model.TorcedorMapper;
import brajsf.utils.JsonUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.log4j.Log4j;

/**
 * Serviço de comunicação HTTP com a API de Torcedores (bra-api).
 * Segue o modelo da aula de LP2 (AlunoService).
 */
@Log4j
@Getter
@Setter
public class TorcedorService implements Serializable {

    private static final long serialVersionUID = 1L;

    public List<Torcedor> buscarTodos() {
        HttpClient httpClient = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(JsonUtils.TORCEDOR_API)).GET().build();

        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

            int statusCode = response.statusCode();
            log.info("buscarTodos HTTP status: " + statusCode);

            if (statusCode >= 200 && statusCode < 300) {
                return TorcedorMapper.toList(response.body());
            } else {
                log.error("Erro na resposta HTTP buscarTodos: " + statusCode);
                return List.of();
            }
        } catch (IOException | InterruptedException e) {
            log.error("Falha ao comunicar com bra-api", e);
            throw new RuntimeException("Não foi possível conectar à API de torcedores: " + e.getMessage(), e);
        }
    }

    public void salvar(Torcedor torcedor) {
        HttpClient httpClient = HttpClient.newHttpClient();
        try {
            String json = JsonUtils.toJson(torcedor);
            HttpRequest request = HttpRequest.newBuilder(URI.create(JsonUtils.TORCEDOR_API))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            log.info("salvar HTTP status: " + statusCode);

            if (statusCode == 400) {
                String body = response.body();
                if (body != null && body.contains("E-mail já cadastrado")) {
                    throw new RuntimeException("E-mail já cadastrado no sistema.");
                }
                throw new RuntimeException("Dados inválidos para cadastro.");
            }

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException("Falha ao salvar torcedor. HTTP: " + statusCode);
            }
        } catch (IOException | InterruptedException e) {
            log.error("Erro na requisição salvar", e);
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public void atualizar(Torcedor torcedor) {
        if (torcedor == null || torcedor.getId() == null) {
            throw new IllegalArgumentException("Torcedor sem identificador para atualização.");
        }
        HttpClient httpClient = HttpClient.newHttpClient();
        try {
            String json = JsonUtils.toJson(torcedor);
            HttpRequest request = HttpRequest.newBuilder(URI.create(JsonUtils.TORCEDOR_API + "/" + torcedor.getId()))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            log.info("atualizar HTTP status: " + statusCode);

            if (statusCode == 400 && response.body() != null && response.body().contains("E-mail já cadastrado")) {
                throw new RuntimeException("E-mail já cadastrado no sistema.");
            }

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException("Falha ao atualizar torcedor. HTTP: " + statusCode);
            }
        } catch (IOException | InterruptedException e) {
            log.error("Erro na requisição atualizar", e);
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public void excluir(Long id, String senha) {
        if (id == null) {
            throw new IllegalArgumentException("Id inválido para exclusão.");
        }
        HttpClient httpClient = HttpClient.newHttpClient();
        try {
            String url = JsonUtils.TORCEDOR_API + "/" + id;
            if (senha != null && !senha.isBlank()) {
                url += "?senha=" + URLEncoder.encode(senha, StandardCharsets.UTF_8);
            }

            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            log.info("excluir HTTP status: " + statusCode);

            if (statusCode == 400 && response.body() != null && response.body().contains("Senha incorreta")) {
                throw new RuntimeException("Senha incorreta para confirmação de exclusão.");
            }

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException("Falha ao excluir torcedor. HTTP: " + statusCode);
            }
        } catch (IOException | InterruptedException e) {
            log.error("Erro na requisição excluir", e);
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}

