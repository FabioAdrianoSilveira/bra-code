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
@Table(name = "estatisticas_goleiro")
public class EstatisticaGoleiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @PositiveOrZero
    @Column(name = "gols_sofridos", nullable = false)
    private Integer golsSofridos;

    @NotNull
    @PositiveOrZero
    @Column(name = "chutes_sofridos", nullable = false)
    private Integer chutesSofridos;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer defesas;

    @NotNull
    @PositiveOrZero
    @Column(name = "porcentagem_defesa", nullable = false)
    private Double porcentagemDefesa;

    @NotNull
    @PositiveOrZero
    @Column(name = "jogos_sem_sofrer_gols", nullable = false)
    private Integer jogosSemSofrerGols;

    @NotNull
    @PositiveOrZero
    @Column(name = "penaltis_disputados", nullable = false)
    private Integer penaltisDisputados;

    @NotNull
    @PositiveOrZero
    @Column(name = "gols_sofridos_penalti", nullable = false)
    private Integer golsSofridosPenalti;

    @NotNull
    @PositiveOrZero
    @Column(name = "defesas_penalti", nullable = false)
    private Integer defesasPenalti;

    @NotNull
    @PositiveOrZero
    @Column(name = "porcentagem_defesa_penalti", nullable = false)
    private Double porcentagemDefesaPenalti;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atleta_id", nullable = false, unique = true)
    private Atleta atleta;

    public EstatisticaGoleiro(
        Integer golsSofridos,
        Integer chutesSofridos,
        Integer defesas,
        Double porcentagemDefesa,
        Integer jogosSemSofrerGols,
        Integer penaltisDisputados,
        Integer golsSofridosPenalti,
        Integer defesasPenalti,
        Double porcentagemDefesaPenalti,
        Atleta atleta
    ) {
        this.golsSofridos = golsSofridos;
        this.chutesSofridos = chutesSofridos;
        this.defesas = defesas;
        this.porcentagemDefesa = porcentagemDefesa;
        this.jogosSemSofrerGols = jogosSemSofrerGols;
        this.penaltisDisputados = penaltisDisputados;
        this.golsSofridosPenalti = golsSofridosPenalti;
        this.defesasPenalti = defesasPenalti;
        this.porcentagemDefesaPenalti = porcentagemDefesaPenalti;
        this.atleta = atleta;
    }

    // Atualiza as metricas do goleiro.
    public void atualizarMetricas(
        Integer novosGolsSofridos,
        Integer novosChutesSofridos,
        Integer novasDefesas,
        Double novaPorcentagemDefesa,
        Integer novosJogosSemSofrerGols,
        Integer novosPenaltisDisputados,
        Integer novosGolsSofridosPenalti,
        Integer novasDefesasPenalti,
        Double novaPorcentagemDefesaPenalti
    ) {
        this.golsSofridos = novosGolsSofridos;
        this.chutesSofridos = novosChutesSofridos;
        this.defesas = novasDefesas;
        this.porcentagemDefesa = novaPorcentagemDefesa;
        this.jogosSemSofrerGols = novosJogosSemSofrerGols;
        this.penaltisDisputados = novosPenaltisDisputados;
        this.golsSofridosPenalti = novosGolsSofridosPenalti;
        this.defesasPenalti = novasDefesasPenalti;
        this.porcentagemDefesaPenalti = novaPorcentagemDefesaPenalti;
    }
}