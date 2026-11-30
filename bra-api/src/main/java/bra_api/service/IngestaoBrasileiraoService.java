package bra_api.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import bra_api.dto.AtletaIngestaoDTO;
import bra_api.dto.ClubeIngestaoDTO;
import bra_api.dto.GoleiroIngestaoDTO;
import bra_api.dto.IngestaoLoteRequestDTO;
import bra_api.dto.IngestaoResumoResponseDTO;
import bra_api.dto.LinhaIngestaoDTO;
import bra_api.model.Atleta;
import bra_api.model.Clube;
import bra_api.model.EstatisticaGoleiro;
import bra_api.model.EstatisticaLinha;
import bra_api.repository.AtletaRepository;
import bra_api.repository.ClubeRepository;
import bra_api.repository.EstatisticaGoleiroRepository;
import bra_api.repository.EstatisticaLinhaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class IngestaoBrasileiraoService {

    private final ClubeRepository clubeRepository;
    private final AtletaRepository atletaRepository;
    private final EstatisticaGoleiroRepository estatisticaGoleiroRepository;
    private final EstatisticaLinhaRepository estatisticaLinhaRepository;

    /**
     * Processa o lote completo de clubes, atletas, goleiros e linhas.
     *
     * @param lote payload bruto enviado pela camada de extracao Python
     * @return resumo dos registros processados e associados
     */
    @Transactional
    public IngestaoResumoResponseDTO ingerirLote(IngestaoLoteRequestDTO lote) {
        log.info(
            "Iniciando ingestao UC 03: {} clubes, {} atletas, {} goleiros, "
                + "{} linhas.",
            lote.clubes().size(),
            lote.atletas().size(),
            lote.goleiros().size(),
            lote.linhas().size()
        );

        Map<String, Clube> clubesPorNome = processarClubes(lote);
        Map<String, Atleta> atletasPorChave = processarAtletas(lote, clubesPorNome);
        int goleirosSalvos = processarGoleiros(lote, atletasPorChave);
        int linhasSalvas = processarLinhas(lote, atletasPorChave);

        return new IngestaoResumoResponseDTO(
            Instant.now(),
            clubesPorNome.size(),
            atletasPorChave.size(),
            goleirosSalvos,
            linhasSalvas,
            "Dados do UC 03 ingeridos e associados com sucesso."
        );
    }

    private Map<String, Clube> processarClubes(IngestaoLoteRequestDTO lote) {
        Map<String, Clube> mapaClubes = new HashMap<>();

        for (ClubeIngestaoDTO dto : lote.clubes()) {
            String nomeNormalizado = normalizarChave(dto.nome());
            Clube clube = clubeRepository.findByNome(nomeNormalizado)
                .map(existente -> {
                    existente.atualizarEstatisticas(
                        dto.totalPartidas(),
                        dto.vitorias(),
                        dto.empates(),
                        dto.derrotas(),
                        dto.golsMarcados(),
                        dto.golsSofridos()
                    );
                    return existente;
                })
                .orElseGet(() -> new Clube(
                    nomeNormalizado,
                    dto.totalPartidas(),
                    dto.vitorias(),
                    dto.empates(),
                    dto.derrotas(),
                    dto.golsMarcados(),
                    dto.golsSofridos()
                ));

            Clube salvo = clubeRepository.save(clube);
            mapaClubes.put(nomeNormalizado, salvo);
        }

        return mapaClubes;
    }

    private Map<String, Atleta> processarAtletas(
        IngestaoLoteRequestDTO lote,
        Map<String, Clube> clubesPorNome
    ) {
        Map<String, Atleta> mapaAtletas = new HashMap<>();

        for (AtletaIngestaoDTO dto : lote.atletas()) {
            String nomeClube = normalizarChave(dto.clubeNome());
            Clube clube = resolverClube(nomeClube, clubesPorNome);
            String nomeAtleta = normalizarChave(dto.nome());

            Atleta atleta = atletaRepository.findByNomeAndClubeId(
                    nomeAtleta,
                    clube.getId()
                )
                .map(existente -> {
                    existente.atualizarDados(
                        dto.nacionalidade(),
                        dto.posicoes(),
                        dto.mediaPartidas(),
                        dto.cartaoAmarelo(),
                        dto.cartaoVermelho(),
                        dto.segundoCartaoAmarelo(),
                        dto.faltasCometidas(),
                        dto.faltasSofridas(),
                        clube
                    );
                    return existente;
                })
                .orElseGet(() -> new Atleta(
                    nomeAtleta,
                    dto.nacionalidade(),
                    dto.posicoes(),
                    dto.mediaPartidas(),
                    dto.cartaoAmarelo(),
                    dto.cartaoVermelho(),
                    dto.segundoCartaoAmarelo(),
                    dto.faltasCometidas(),
                    dto.faltasSofridas(),
                    clube
                ));

            Atleta salvo = atletaRepository.save(atleta);
            mapaAtletas.put(chaveAtleta(nomeClube, nomeAtleta), salvo);
        }

        return mapaAtletas;
    }

    private int processarGoleiros(
        IngestaoLoteRequestDTO lote,
        Map<String, Atleta> atletasPorChave
    ) {
        int contador = 0;

        for (GoleiroIngestaoDTO dto : lote.goleiros()) {
            String chave = chaveAtleta(dto.clubeNome(), dto.atletaNome());
            Atleta atleta = atletasPorChave.get(chave);

            if (atleta == null) {
                log.warn(
                    "Goleiro ignorado por ausencia de atleta base: {}",
                    chave
                );
                continue;
            }

            if (!atleta.isGoleiro()) {
                log.warn(
                    "Registro de goleiro ignorado para atleta sem GK: {}",
                    chave
                );
                continue;
            }

            Optional<EstatisticaGoleiro> existenteOpt =
                estatisticaGoleiroRepository.findByAtletaId(atleta.getId());

            EstatisticaGoleiro estatistica = existenteOpt
                .map(existente -> {
                    existente.atualizarMetricas(
                        dto.golsSofridos(),
                        dto.chutesSofridos(),
                        dto.defesas(),
                        dto.porcentagemDefesa(),
                        dto.jogosSemSofrerGols(),
                        dto.penaltisDisputados(),
                        dto.golsSofridosPenalti(),
                        dto.defesasPenalti(),
                        dto.porcentagemDefesaPenalti()
                    );
                    return existente;
                })
                .orElseGet(() -> new EstatisticaGoleiro(
                    dto.golsSofridos(),
                    dto.chutesSofridos(),
                    dto.defesas(),
                    dto.porcentagemDefesa(),
                    dto.jogosSemSofrerGols(),
                    dto.penaltisDisputados(),
                    dto.golsSofridosPenalti(),
                    dto.defesasPenalti(),
                    dto.porcentagemDefesaPenalti(),
                    atleta
                ));

            estatistica.setAtleta(atleta);
            estatisticaGoleiroRepository.save(estatistica);
            contador++;
        }

        return contador;
    }

    private int processarLinhas(
        IngestaoLoteRequestDTO lote,
        Map<String, Atleta> atletasPorChave
    ) {
        int contador = 0;

        for (LinhaIngestaoDTO dto : lote.linhas()) {
            String chave = chaveAtleta(dto.clubeNome(), dto.atletaNome());
            Atleta atleta = atletasPorChave.get(chave);

            if (atleta == null) {
                log.warn(
                    "Linha ignorada por ausencia de atleta base: {}",
                    chave
                );
                continue;
            }

            if (atleta.isGoleiro()) {
                log.warn(
                    "Registro de linha ignorado para atleta GK: {}",
                    chave
                );
                continue;
            }

            Optional<EstatisticaLinha> existenteOpt =
                estatisticaLinhaRepository.findByAtletaId(atleta.getId());

            EstatisticaLinha estatistica = existenteOpt
                .map(existente -> {
                    existente.atualizarMetricas(
                        dto.impedimentos(),
                        dto.cruzamentos(),
                        dto.interceptacoes(),
                        dto.desarmes(),
                        dto.gols(),
                        dto.assistencias(),
                        dto.chutes(),
                        dto.chutesNoGol(),
                        dto.golsPenalti(),
                        dto.tentativasPenalti()
                    );
                    return existente;
                })
                .orElseGet(() -> new EstatisticaLinha(
                    dto.impedimentos(),
                    dto.cruzamentos(),
                    dto.interceptacoes(),
                    dto.desarmes(),
                    dto.gols(),
                    dto.assistencias(),
                    dto.chutes(),
                    dto.chutesNoGol(),
                    dto.golsPenalti(),
                    dto.tentativasPenalti(),
                    atleta
                ));

            estatistica.setAtleta(atleta);
            estatisticaLinhaRepository.save(estatistica);
            contador++;
        }

        return contador;
    }

    private Clube resolverClube(
        String nomeClube,
        Map<String, Clube> clubesPorNome
    ) {
        Clube clube = clubesPorNome.get(nomeClube);
        if (clube != null) {
            return clube;
        }
        return clubeRepository.findByNome(nomeClube)
            .orElseThrow(() -> new IllegalArgumentException(
                "Clube nao encontrado para associacao: " + nomeClube
            ));
    }

    private String normalizarChave(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String chaveAtleta(String clubeNome, String atletaNome) {
        return normalizarChave(clubeNome) + "::" + normalizarChave(atletaNome);
    }
}
