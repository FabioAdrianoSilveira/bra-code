package bra_api.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;

import bra_api.dto.AtletaDetalheResponseDTO;
import bra_api.dto.AtletaResumoDTO;
import bra_api.dto.ClubeResumoDTO;
import bra_api.dto.EstatisticaGoleiroResponseDTO;
import bra_api.dto.EstatisticaLinhaResponseDTO;
import bra_api.exception.RecursoNaoEncontradoException;
import bra_api.model.Atleta;
import bra_api.model.Clube;
import bra_api.model.EstatisticaGoleiro;
import bra_api.model.EstatisticaLinha;
import bra_api.model.Torcedor;
import bra_api.repository.AtletaRepository;
import bra_api.repository.ClubeRepository;
import bra_api.repository.EstatisticaGoleiroRepository;
import bra_api.repository.EstatisticaLinhaRepository;
import bra_api.repository.TorcedorRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class EstatisticaConsultaService {

    private final ClubeRepository clubeRepository;
    private final AtletaRepository atletaRepository;
    private final EstatisticaGoleiroRepository estatisticaGoleiroRepository;
    private final EstatisticaLinhaRepository estatisticaLinhaRepository;
    private final TorcedorRepository torcedorRepository;

    // Lista todos os clubes com estatísticas resumidas (UC 03).
    @Transactional(readOnly = true)
    public List<ClubeResumoDTO> listarClubes() {
        return clubeRepository.findAll(Sort.by(Sort.Direction.ASC, "nome"))
            .stream()
            .map(this::converterClubeParaResumo)
            .toList();
    }

    // Lista atletas de um clube com filtro de posição e ordenação (UC 03).
    @Transactional(readOnly = true)
    public List<AtletaResumoDTO> listarAtletasPorClube(
        Long clubeId,
        String posicao,
        Long torcedorId
    ) {
        Clube clube = clubeRepository.findById(clubeId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Clube nao encontrado com ID: " + clubeId
            ));

        Set<Long> idsFavoritos = obterIdsFavoritos(torcedorId);
        String filtroPosicao = normalizarFiltroPosicao(posicao);

        return clube.getAtletas()
            .stream()
            .filter(atleta -> correspondePosicao(atleta, filtroPosicao))
            .sorted(
                Comparator.comparing(
                    (Atleta atleta) -> !idsFavoritos.contains(atleta.getId())
                ).thenComparing(Atleta::getNome, String.CASE_INSENSITIVE_ORDER)
            )
            .map(atleta -> new AtletaResumoDTO(
                atleta.getId(),
                atleta.getNome(),
                atleta.getNacionalidade(),
                List.copyOf(atleta.getPosicoes()),
                atleta.isGoleiro() ? "Goleiro" : "Linha",
                idsFavoritos.contains(atleta.getId())
            ))
            .toList();
    }

    // Consulta estatísticas detalhadas de um atleta, incluindo se está favoritado pelo torcedor (UC 03).
    @Transactional(readOnly = true)
    public AtletaDetalheResponseDTO buscarEstatisticasAtleta(
        Long atletaId,
        Long torcedorId
    ) {
        Atleta atleta = atletaRepository.findById(atletaId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Atleta nao encontrado com ID: " + atletaId
            ));

        Set<Long> idsFavoritos = obterIdsFavoritos(torcedorId);
        boolean favoritado = idsFavoritos.contains(atleta.getId());

        EstatisticaGoleiroResponseDTO goleiroDto = null;
        EstatisticaLinhaResponseDTO linhaDto = null;

        if (atleta.isGoleiro()) {
            goleiroDto = estatisticaGoleiroRepository.findByAtletaId(atletaId)
                .map(this::converterGoleiroParaDto)
                .orElse(null);
        } else {
            linhaDto = estatisticaLinhaRepository.findByAtletaId(atletaId)
                .map(this::converterLinhaParaDto)
                .orElse(null);
        }

        return new AtletaDetalheResponseDTO(
            atleta.getId(),
            atleta.getNome(),
            atleta.getClube().getId(),
            atleta.getClube().getNome(),
            atleta.getNacionalidade(),
            List.copyOf(atleta.getPosicoes()),
            atleta.isGoleiro() ? "Goleiro" : "Linha",
            atleta.getMediaPartidas(),
            atleta.getCartaoAmarelo(),
            atleta.getCartaoVermelho(),
            atleta.getSegundoCartaoAmarelo(),
            atleta.getFaltasCometidas(),
            atleta.getFaltasSofridas(),
            favoritado,
            goleiroDto,
            linhaDto
        );
    }

    // Converte um objeto Clube para seu DTO resumido.
    public ClubeResumoDTO converterClubeParaResumo(Clube clube) {
        return new ClubeResumoDTO(
            clube.getId(),
            clube.getNome(),
            clube.getTotalPartidas(),
            clube.getVitorias(),
            clube.getEmpates(),
            clube.getDerrotas(),
            clube.getGolsMarcados(),
            clube.getGolsSofridos()
        );
    }

    private Set<Long> obterIdsFavoritos(Long torcedorId) {
        if (torcedorId == null) {
            return Collections.emptySet();
        }
        return torcedorRepository.findById(torcedorId)
            .map(Torcedor::getAtletasFavoritos)
            .map(favoritos -> favoritos.stream()
                .map(Atleta::getId)
                .collect(Collectors.toSet()))
            .orElse(Collections.emptySet());
    }

    private String normalizarFiltroPosicao(String posicao) {
        if (posicao == null || posicao.isBlank()) {
            return "TODOS";
        }
        String limpa = posicao.trim().toUpperCase();
        if ("GOLEIRO".equals(limpa) || "GK".equals(limpa)) {
            return "GOLEIRO";
        }
        if ("LINHA".equals(limpa)) {
            return "LINHA";
        }
        throw new IllegalArgumentException(
            "Posicao invalida. Valores aceitos: Goleiro ou Linha."
        );
    }

    private boolean correspondePosicao(Atleta atleta, String filtroPosicao) {
        if ("TODOS".equals(filtroPosicao)) {
            return true;
        }
        if ("GOLEIRO".equals(filtroPosicao)) {
            return atleta.isGoleiro();
        }
        return !atleta.isGoleiro();
    }

    private EstatisticaGoleiroResponseDTO converterGoleiroParaDto(
        EstatisticaGoleiro eg
    ) {
        return new EstatisticaGoleiroResponseDTO(
            eg.getGolsSofridos(),
            eg.getChutesSofridos(),
            eg.getDefesas(),
            eg.getPorcentagemDefesa(),
            eg.getJogosSemSofrerGols(),
            eg.getPenaltisDisputados(),
            eg.getGolsSofridosPenalti(),
            eg.getDefesasPenalti(),
            eg.getPorcentagemDefesaPenalti()
        );
    }

    private EstatisticaLinhaResponseDTO converterLinhaParaDto(
        EstatisticaLinha el
    ) {
        return new EstatisticaLinhaResponseDTO(
            el.getImpedimentos(),
            el.getCruzamentos(),
            el.getInterceptacoes(),
            el.getDesarmes(),
            el.getGols(),
            el.getAssistencias(),
            el.getChutes(),
            el.getChutesNoGol(),
            el.getGolsPenalti(),
            el.getTentativasPenalti()
        );
    }
}