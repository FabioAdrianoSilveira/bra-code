package bra_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "estatisticas_linha")
public class EstatisticaLinha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer impedimentos;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer cruzamentos;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer interceptacoes;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer desarmes;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer gols;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer assistencias;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer chutes;

    @NotNull
    @PositiveOrZero
    @Column(name = "chutes_no_gol", nullable = false)
    private Integer chutesNoGol;

    @NotNull
    @PositiveOrZero
    @Column(name = "gols_penalti", nullable = false)
    private Integer golsPenalti;

    @NotNull
    @PositiveOrZero
    @Column(name = "tentativas_penalti", nullable = false)
    private Integer tentativasPenalti;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atleta_id", nullable = false, unique = true)
    private Atleta atleta;

    public EstatisticaLinha(
        Integer impedimentos,
        Integer cruzamentos,
        Integer interceptacoes,
        Integer desarmes,
        Integer gols,
        Integer assistencias,
        Integer chutes,
        Integer chutesNoGol,
        Integer golsPenalti,
        Integer tentativasPenalti,
        Atleta atleta
    ) {
        this.impedimentos = impedimentos;
        this.cruzamentos = cruzamentos;
        this.interceptacoes = interceptacoes;
        this.desarmes = desarmes;
        this.gols = gols;
        this.assistencias = assistencias;
        this.chutes = chutes;
        this.chutesNoGol = chutesNoGol;
        this.golsPenalti = golsPenalti;
        this.tentativasPenalti = tentativasPenalti;
        this.atleta = atleta;
    }

    // Atualiza as métricas do jogador de linha.
    public void atualizarMetricas(
        Integer novosImpedimentos,
        Integer novosCruzamentos,
        Integer novasInterceptacoes,
        Integer novosDesarmes,
        Integer novosGols,
        Integer novasAssistencias,
        Integer novosChutes,
        Integer novosChutesNoGol,
        Integer novosGolsPenalti,
        Integer novasTentativasPenalti
    ) {
        this.impedimentos = novosImpedimentos;
        this.cruzamentos = novosCruzamentos;
        this.interceptacoes = novasInterceptacoes;
        this.desarmes = novosDesarmes;
        this.gols = novosGols;
        this.assistencias = novasAssistencias;
        this.chutes = novosChutes;
        this.chutesNoGol = novosChutesNoGol;
        this.golsPenalti = novosGolsPenalti;
        this.tentativasPenalti = novasTentativasPenalti;
    }
}