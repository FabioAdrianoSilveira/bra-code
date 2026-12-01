package brajsf.service;

import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import brajsf.model.AtletaDTO;
import brajsf.model.mapper.ApiResponseMapper;
import brajsf.utils.ApiHttpClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;

@Slf4j
@ApplicationScoped
public class AtletaApiService {

    @Inject
    private ApiHttpClient httpClient;

    @Inject
    private ApiResponseMapper mapper;

    public List<AtletaDTO> listarPorClubeEPosicao(Long clubeId, String posicao, Long torcedorId) {
        log.info("Consultando atletas do clubeId={}, posicao={}, torcedorId={}", clubeId, posicao, torcedorId);
        try {
            StringBuilder path = new StringBuilder(String.format("/clubes/%d/atletas", clubeId));
            List<String> queryParams = new ArrayList<>();
            if (posicao != null && !posicao.isBlank()) {
                queryParams.add("posicao=" + URLEncoder.encode(posicao, StandardCharsets.UTF_8));
            }
            if (torcedorId != null) {
                queryParams.add("torcedorId=" + torcedorId);
            }
            if (!queryParams.isEmpty()) {
                path.append("?").append(String.join("&", queryParams));
            }

            HttpResponse<String> response = httpClient.get(path.toString());
            if (response.statusCode() == 200) {
                List<AtletaResumoApiPayload> resumos = mapper.fromJsonList(
                        response.body(), new TypeReference<List<AtletaResumoApiPayload>>() {});
                List<AtletaDTO> atletas = new ArrayList<>(resumos.size());
                for (AtletaResumoApiPayload r : resumos) {
                    atletas.add(toAtletaDTO(r));
                }
                log.info("Atletas retornados para clubeId={} ({}): {}", clubeId, posicao, atletas.size());
                return atletas;
            }
            log.warn("Falha ao buscar atletas: HTTP {}", response.statusCode());
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Erro ao listar atletas do clubeId={}: {}", clubeId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public AtletaDTO buscarDetalhes(Long atletaId, Long torcedorId) {
        log.info("Buscando estatísticas individuais do atletaId={} (torcedorId={})", atletaId, torcedorId);
        try {
            String path = "/atletas/" + atletaId + "/estatisticas"
                    + (torcedorId != null ? "?torcedorId=" + torcedorId : "");
            HttpResponse<String> response = httpClient.get(path);
            if (response.statusCode() == 200) {
                AtletaDetalheApiPayload detalhe = mapper.fromJson(response.body(), AtletaDetalheApiPayload.class);
                return toAtletaDTO(detalhe);
            }
            log.warn("Atleta id={} não encontrado: HTTP {}", atletaId, response.statusCode());
            return null;
        } catch (Exception e) {
            log.error("Erro ao buscar detalhes do atleta id={}: {}", atletaId, e.getMessage(), e);
            return null;
        }
    }

    public boolean alternarFavorito(Long torcedorId, Long atletaId) {
        return alternarFavorito(torcedorId, atletaId, false);
    }

    public boolean alternarFavorito(Long torcedorId, Long atletaId, boolean jaFavoritado) {
        log.info("{} favorito: torcedorId={}, atletaId={}", jaFavoritado ? "Removendo" : "Adicionando", torcedorId, atletaId);
        try {
            String path = String.format("/torcedores/%d/favoritos/%d", torcedorId, atletaId);
            HttpResponse<String> response = jaFavoritado
                    ? httpClient.delete(path)
                    : httpClient.post(path, "");
            if (response.statusCode() == 200 || response.statusCode() == 204) {
                log.info("Status de favorito atualizado com sucesso para atletaId={}", atletaId);
                return true;
            }
            log.warn("Falha ao alternar favorito: HTTP {}", response.statusCode());
            return false;
        } catch (Exception e) {
            log.error("Erro ao alternar favorito (torcedorId={}, atletaId={}): {}", torcedorId, atletaId, e.getMessage(), e);
            return false;
        }
    }

    private AtletaDTO toAtletaDTO(AtletaResumoApiPayload src) {
        AtletaDTO dto = new AtletaDTO();
        dto.setId(src.getId());
        dto.setNome(src.getNome());
        dto.setNacionalidade(src.getNacionalidade());
        dto.setTipoPosicao(src.getTipoPosicao());
        dto.setSetor(src.getPosicoes() != null ? new ArrayList<>(src.getPosicoes()) : new ArrayList<>());
        dto.setFavoritado(src.isFavoritado());
        return dto;
    }

    private AtletaDTO toAtletaDTO(AtletaDetalheApiPayload src) {
        if (src == null) {
            return null;
        }
        AtletaDTO dto = new AtletaDTO();
        dto.setId(src.getId());
        dto.setNome(src.getNome());
        dto.setNacionalidade(src.getNacionalidade());
        dto.setTipoPosicao(src.getTipoPosicao());
        dto.setSetor(src.getPosicoes() != null ? new ArrayList<>(src.getPosicoes()) : new ArrayList<>());
        dto.setPartidasJogadas(src.getMediaPartidas() != null ? src.getMediaPartidas().floatValue() : 0f);
        dto.setCartaoAmarelo(src.getCartaoAmarelo() != null ? src.getCartaoAmarelo() : 0);
        dto.setSegundoCartaoAmarelo(src.getSegundoCartaoAmarelo() != null ? src.getSegundoCartaoAmarelo() : 0);
        dto.setCartaoVermelho(src.getCartaoVermelho() != null ? src.getCartaoVermelho() : 0);
        dto.setFavoritado(src.isFavoritado());

        if (src.getEstatisticasGoleiro() != null) {
            EstatisticaGoleiroApiPayload g = src.getEstatisticasGoleiro();
            dto.setDefesas(g.getDefesas());
            dto.setGolsSofridos(g.getGolsSofridos());
            dto.setPorcentagemDefesa(g.getPorcentagemDefesa() != null ? g.getPorcentagemDefesa().floatValue() : null);
            dto.setJogosSemSofrerGols(g.getJogosSemSofrerGols());
            dto.setChutesSofridos(g.getChutesSofridos());
        }

        if (src.getEstatisticasLinha() != null) {
            EstatisticaLinhaApiPayload l = src.getEstatisticasLinha();
            dto.setGols(l.getGols());
            dto.setAssistencias(l.getAssistencias());
            dto.setChutes(l.getChutes());
            dto.setChutesNoGol(l.getChutesNoGol());
            dto.setDesarmes(l.getDesarmes());
            dto.setCruzamentos(l.getCruzamentos());
        }
        return dto;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AtletaResumoApiPayload {
        private Long id;
        private String nome;
        private String nacionalidade;
        private List<String> posicoes;
        private String tipoPosicao;
        private boolean favoritado;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AtletaDetalheApiPayload {
        private Long id;
        private String nome;
        private Long clubeId;
        private String clubeNome;
        private String nacionalidade;
        private List<String> posicoes;
        private String tipoPosicao;
        private Double mediaPartidas;
        private Integer cartaoAmarelo;
        private Integer cartaoVermelho;
        private Integer segundoCartaoAmarelo;
        private Integer faltasCometidas;
        private Integer faltasSofridas;
        private boolean favoritado;
        private EstatisticaGoleiroApiPayload estatisticasGoleiro;
        private EstatisticaLinhaApiPayload estatisticasLinha;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EstatisticaGoleiroApiPayload {
        private Integer golsSofridos;
        private Integer chutesSofridos;
        private Integer defesas;
        private Double porcentagemDefesa;
        private Integer jogosSemSofrerGols;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EstatisticaLinhaApiPayload {
        private Integer cruzamentos;
        private Integer desarmes;
        private Integer gols;
        private Integer assistencias;
        private Integer chutes;
        private Integer chutesNoGol;
    }
}
