package brajsf.service;

import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import brajsf.model.ClubeDTO;
import brajsf.model.ComparacaoDTO;
import brajsf.model.mapper.ApiResponseMapper;
import brajsf.utils.ApiHttpClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;

@Slf4j
@ApplicationScoped
public class ClubeApiService {

    @Inject
    private ApiHttpClient httpClient;

    @Inject
    private ApiResponseMapper mapper;

    public List<ClubeDTO> listarClubes() {
        log.info("Buscando lista dos 20 clubes da Série A na API.");
        try {
            HttpResponse<String> response = httpClient.get("/clubes");
            if (response.statusCode() == 200) {
                List<ClubeDTO> clubes = mapper.fromJsonList(response.body(), new TypeReference<List<ClubeDTO>>() {});
                log.info("Total de clubes carregados: {}", clubes.size());
                return clubes;
            }
            log.warn("Falha ao listar clubes: HTTP {}", response.statusCode());
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Erro ao buscar clubes da Série A: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public ComparacaoDTO compararClubes(Long clubeAId, Long clubeBId) {
        log.info("Solicitando comparação entre timeAId={} e timeBId={}", clubeAId, clubeBId);
        try {
            String path = String.format("/clubes/comparacao?timeAId=%d&timeBId=%d", clubeAId, clubeBId);
            HttpResponse<String> response = httpClient.get(path);
            if (response.statusCode() == 200) {
                ComparacaoApiPayload payload = mapper.fromJson(response.body(), ComparacaoApiPayload.class);
                ComparacaoDTO dto = toComparacaoDTO(payload);
                log.info("Comparação recebida: A={}%, Empate={}%, B={}%",
                        dto.getChanceVitoriaA(), dto.getChanceEmpate(), dto.getChanceVitoriaB());
                return dto;
            }
            log.warn("Falha na comparação de clubes ({} vs {}): HTTP {}", clubeAId, clubeBId, response.statusCode());
            throw new IllegalArgumentException("Não foi possível calcular a comparação entre os clubes selecionados.");
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao comparar clubes {} e {}: {}", clubeAId, clubeBId, e.getMessage(), e);
            throw new RuntimeException("Erro de comunicação ao comparar clubes.", e);
        }
    }

    private ComparacaoDTO toComparacaoDTO(ComparacaoApiPayload payload) {
        if (payload == null) {
            return null;
        }
        ComparacaoDTO dto = new ComparacaoDTO();
        dto.setClubeA(payload.getTimeA());
        dto.setClubeB(payload.getTimeB());
        if (payload.getChancesPartida() != null) {
            ChancesPartidaPayload chances = payload.getChancesPartida();
            dto.setChanceVitoriaA(chances.getChanceVitoriaTimeA() != null ? chances.getChanceVitoriaTimeA() : 0.0);
            dto.setChanceEmpate(chances.getChanceEmpate() != null ? chances.getChanceEmpate() : 0.0);
            dto.setChanceVitoriaB(chances.getChanceVitoriaTimeB() != null ? chances.getChanceVitoriaTimeB() : 0.0);
        }
        return dto;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ComparacaoApiPayload {
        private ClubeDTO timeA;
        private ClubeDTO timeB;
        private ChancesPartidaPayload chancesPartida;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChancesPartidaPayload {
        private Double golsEsperadosTimeA;
        private Double golsEsperadosTimeB;
        private Double chanceVitoriaTimeA;
        private Double chanceEmpate;
        private Double chanceVitoriaTimeB;
    }
}
