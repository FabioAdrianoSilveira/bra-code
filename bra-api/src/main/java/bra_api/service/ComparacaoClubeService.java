package bra_api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bra_api.dto.ChancesPartidaDTO;
import bra_api.dto.ComparacaoClubesResponseDTO;
import bra_api.exception.RecursoNaoEncontradoException;
import bra_api.model.Clube;
import bra_api.repository.ClubeRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ComparacaoClubeService {

    private static final int MAX_GOLS_SIMULADOS = 8;
    private static final double LAMBDA_MINIMO = 0.05;

    private final ClubeRepository clubeRepository;
    private final EstatisticaConsultaService consultaService;

    /**
     * Compara as metricas gerais de dois clubes distintos e calcula as
     * chances de vitoria do Time A, empate e vitoria do Time B.
     *
     * @param timeAId identificador do Time A
     * @param timeBId identificador do Time B
     * @return DTO com metricas lado a lado e probabilidades da partida
     */
    @Transactional(readOnly = true)
    public ComparacaoClubesResponseDTO compararClubes(
        Long timeAId,
        Long timeBId
    ) {
        if (timeAId.equals(timeBId)) {
            throw new IllegalArgumentException(
                "Selecione dois clubes diferentes para realizar a comparacao."
            );
        }

        Clube timeA = clubeRepository.findById(timeAId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Time A nao encontrado com ID: " + timeAId
            ));

        Clube timeB = clubeRepository.findById(timeBId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Time B nao encontrado com ID: " + timeBId
            ));

        ChancesPartidaDTO chances = calcularChancesPoissonSimplificado(
            timeA,
            timeB
        );

        return new ComparacaoClubesResponseDTO(
            consultaService.converterClubeParaResumo(timeA),
            consultaService.converterClubeParaResumo(timeB),
            chances
        );
    }

    private ChancesPartidaDTO calcularChancesPoissonSimplificado(
        Clube timeA,
        Clube timeB
    ) {
        double mediaGolsMarcadosA = calcularMediaPorPartida(
            timeA.getGolsMarcados(),
            timeA.getTotalPartidas()
        );
        double mediaGolsSofridosA = calcularMediaPorPartida(
            timeA.getGolsSofridos(),
            timeA.getTotalPartidas()
        );

        double mediaGolsMarcadosB = calcularMediaPorPartida(
            timeB.getGolsMarcados(),
            timeB.getTotalPartidas()
        );
        double mediaGolsSofridosB = calcularMediaPorPartida(
            timeB.getGolsSofridos(),
            timeB.getTotalPartidas()
        );

        // Versao simplificada de Poisson: media entre poder ofensivo de um time e vulnerabilidade defensiva do adversario.
        double lambdaA = Math.max(
            LAMBDA_MINIMO,
            (mediaGolsMarcadosA + mediaGolsSofridosB) / 2.0
        );
        double lambdaB = Math.max(
            LAMBDA_MINIMO,
            (mediaGolsMarcadosB + mediaGolsSofridosA) / 2.0
        );

        double[] distA = calcularDistribuicaoPoisson(lambdaA);
        double[] distB = calcularDistribuicaoPoisson(lambdaB);

        double probVitoriaA = 0.0;
        double probEmpate = 0.0;
        double probVitoriaB = 0.0;

        for (int golsA = 0; golsA <= MAX_GOLS_SIMULADOS; golsA++) {
            for (int golsB = 0; golsB <= MAX_GOLS_SIMULADOS; golsB++) {
                double probPlacar = distA[golsA] * distB[golsB];
                if (golsA > golsB) {
                    probVitoriaA += probPlacar;
                } else if (golsA == golsB) {
                    probEmpate += probPlacar;
                } else {
                    probVitoriaB += probPlacar;
                }
            }
        }

        double somaTotal = probVitoriaA + probEmpate + probVitoriaB;
        double pctA = arredondar((probVitoriaA / somaTotal) * 100.0);
        double pctEmpate = arredondar((probEmpate / somaTotal) * 100.0);
        double pctB = arredondar(100.0 - pctA - pctEmpate);

        if (pctB < 0.0) {
            pctB = 0.0;
        }

        return new ChancesPartidaDTO(
            arredondar(lambdaA),
            arredondar(lambdaB),
            pctA,
            pctEmpate,
            pctB
        );
    }

    private double[] calcularDistribuicaoPoisson(double lambda) {
        double[] probabilidades = new double[MAX_GOLS_SIMULADOS + 1];
        double expNegLambda = Math.exp(-lambda);
        double fatorial = 1.0;

        for (int k = 0; k <= MAX_GOLS_SIMULADOS; k++) {
            if (k > 0) {
                fatorial *= k;
            }
            probabilidades[k] = (Math.pow(lambda, k) * expNegLambda) / fatorial;
        }

        return probabilidades;
    }

    private double calcularMediaPorPartida(Integer totalGols, Integer partidas) {
        if (partidas == null || partidas <= 0 || totalGols == null) {
            return 1.0;
        }
        return (double) totalGols / partidas;
    }

    private double arredondar(double valor) {
        return BigDecimal.valueOf(valor)
            .setScale(1, RoundingMode.HALF_UP)
            .doubleValue();
    }
}