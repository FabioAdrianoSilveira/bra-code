package brajsf.service;

import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import brajsf.model.ClubeDTO;
import brajsf.model.TorcedorDTO;
import brajsf.model.mapper.ApiResponseMapper;
import brajsf.utils.ApiHttpClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ApplicationScoped
public class TorcedorApiService {

    @Inject
    private ApiHttpClient httpClient;

    @Inject
    private ApiResponseMapper mapper;

    public TorcedorDTO autenticar(String email, String senha) {
        log.info("Solicitando autenticação na API para o e-mail: {}", email);
        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("email", email);
            payload.put("senha", senha);

            HttpResponse<String> response = httpClient.post("/auth/login", mapper.toJson(payload));
            if (response.statusCode() == 200) {
                LoginResponsePayload loginResponse = mapper.fromJson(response.body(), LoginResponsePayload.class);
                TorcedorDTO torcedor = toTorcedorDTO(loginResponse != null ? loginResponse.getTorcedor() : null);
                if (torcedor != null) {
                    log.info("Autenticação bem-sucedida para torcedor id={}", torcedor.getId());
                }
                return torcedor;
            }
            log.warn("Falha na autenticação para {} - HTTP {}", email, response.statusCode());
            return null;
        } catch (Exception e) {
            log.error("Erro de comunicação ao autenticar torcedor {}: {}", email, e.getMessage(), e);
            throw new RuntimeException("Não foi possível conectar ao servidor de autenticação.", e);
        }
    }

    public TorcedorDTO cadastrar(TorcedorDTO dto) {
        log.info("Enviando cadastro de novo torcedor: email={}", dto.getEmail());
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("nome", dto.getNome());
            payload.put("email", dto.getEmail());
            payload.put("senha", dto.getSenha());
            payload.put("clubeCoracaoId", dto.getClubeCoracaoId());

            HttpResponse<String> response = httpClient.post("/torcedores", mapper.toJson(payload));
            if (response.statusCode() == 201 || response.statusCode() == 200) {
                TorcedorApiPayload apiResponse = mapper.fromJson(response.body(), TorcedorApiPayload.class);
                TorcedorDTO criado = toTorcedorDTO(apiResponse);
                log.info("Torcedor cadastrado com sucesso: id={}", criado != null ? criado.getId() : null);
                return criado;
            }
            log.warn("Falha no cadastro de torcedor ({}): HTTP {} - {}", dto.getEmail(), response.statusCode(), response.body());
            throw new IllegalArgumentException(extrairMensagemErro(response.body(), "Não foi possível concluir o cadastro."));
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro inesperado ao cadastrar torcedor: {}", e.getMessage(), e);
            throw new RuntimeException("Erro de comunicação ao cadastrar torcedor.", e);
        }
    }

    public TorcedorDTO buscarPorId(Long torcedorId) {
        log.info("Consultando perfil do torcedor id={}", torcedorId);
        try {
            HttpResponse<String> response = httpClient.get("/torcedores/" + torcedorId);
            if (response.statusCode() == 200) {
                TorcedorApiPayload apiResponse = mapper.fromJson(response.body(), TorcedorApiPayload.class);
                return toTorcedorDTO(apiResponse);
            }
            log.warn("Torcedor id={} não encontrado: HTTP {}", torcedorId, response.statusCode());
            return null;
        } catch (Exception e) {
            log.error("Erro ao buscar torcedor id={}: {}", torcedorId, e.getMessage(), e);
            throw new RuntimeException("Erro de comunicação ao consultar perfil do torcedor.", e);
        }
    }

    public TorcedorDTO atualizar(TorcedorDTO dto) {
        log.info("Atualizando cadastro do torcedor id={}", dto.getId());
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("nome", dto.getNome());
            payload.put("email", dto.getEmail());
            payload.put("clubeCoracaoId", dto.getClubeCoracaoId());
            if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
                payload.put("novaSenha", dto.getSenha());
            }

            HttpResponse<String> response = httpClient.put("/torcedores/" + dto.getId(), mapper.toJson(payload));
            if (response.statusCode() == 200) {
                TorcedorApiPayload apiResponse = mapper.fromJson(response.body(), TorcedorApiPayload.class);
                TorcedorDTO atualizado = toTorcedorDTO(apiResponse);
                log.info("Cadastro atualizado com sucesso para id={}", atualizado != null ? atualizado.getId() : null);
                return atualizado;
            }
            log.warn("Falha ao atualizar torcedor id={}: HTTP {}", dto.getId(), response.statusCode());
            throw new IllegalArgumentException(extrairMensagemErro(response.body(), "Não foi possível atualizar os dados."));
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro inesperado ao atualizar torcedor id={}: {}", dto.getId(), e.getMessage(), e);
            throw new RuntimeException("Erro de comunicação ao atualizar cadastro.", e);
        }
    }

    public void excluir(Long torcedorId) {
        log.info("Solicitando exclusão da conta do torcedor id={}", torcedorId);
        try {
            HttpResponse<String> response = httpClient.delete("/torcedores/" + torcedorId);
            if (response.statusCode() == 204 || response.statusCode() == 200) {
                log.info("Conta do torcedor id={} excluída com sucesso.", torcedorId);
                return;
            }
            log.warn("Falha ao excluir conta id={}: HTTP {}", torcedorId, response.statusCode());
            throw new IllegalArgumentException(extrairMensagemErro(response.body(), "Não foi possível excluir a conta selecionada."));
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro inesperado ao excluir conta id={}: {}", torcedorId, e.getMessage(), e);
            throw new RuntimeException("Erro de comunicação ao excluir conta.", e);
        }
    }

    public static TorcedorDTO toTorcedorDTO(TorcedorApiPayload src) {
        if (src == null) {
            return null;
        }
        TorcedorDTO dto = new TorcedorDTO();
        dto.setId(src.getId());
        dto.setNome(src.getNome());
        dto.setEmail(src.getEmail());
        if (src.getClubeCoracao() != null) {
            dto.setClubeCoracaoId(src.getClubeCoracao().getId());
            dto.setClubeCoracaoNome(src.getClubeCoracao().getNome());
        }
        dto.setAtletasFavoritosIds(src.getAtletasFavoritosIds() != null
                ? new ArrayList<>(src.getAtletasFavoritosIds())
                : new ArrayList<>());
        return dto;
    }

    private String extrairMensagemErro(String body, String fallback) {
        if (body == null || body.isBlank()) {
            return fallback;
        }
        try {
            Map<?, ?> map = mapper.fromJson(body, Map.class);
            if (map.get("erros") instanceof List<?> erros && !erros.isEmpty()) {
                return String.valueOf(erros.get(0));
            }
            if (map.get("detail") != null && !map.get("detail").toString().isBlank()) {
                return map.get("detail").toString();
            }
            if (map.get("message") != null && !map.get("message").toString().isBlank()) {
                return map.get("message").toString();
            }
            if (map.get("erro") != null && !map.get("erro").toString().isBlank()) {
                return map.get("erro").toString();
            }
        } catch (Exception ignored) {
            log.debug("Corpo de erro não está em formato JSON padrão.");
        }
        return fallback;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LoginResponsePayload {
        private TorcedorApiPayload torcedor;
        private String mensagem;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TorcedorApiPayload {
        private Long id;
        private String nome;
        private String email;
        private ClubeDTO clubeCoracao;
        private List<Long> atletasFavoritosIds;
    }
}
