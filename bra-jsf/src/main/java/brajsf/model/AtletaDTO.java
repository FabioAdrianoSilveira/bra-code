package brajsf.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AtletaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private String nacionalidade;
    private String tipoPosicao; // "Goleiro" ou "Linha"
    private List<String> setor = new ArrayList<>();
    private float partidasJogadas;
    private int cartaoAmarelo;
    private int segundoCartaoAmarelo;
    private int cartaoVermelho;
    private boolean favoritado;

    // Campos específicos de Goleiro
    private Integer defesas;
    private Integer golsSofridos;
    private Float porcentagemDefesa;
    private Integer jogosSemSofrerGols;
    private Integer chutesSofridos;

    // Campos específicos de Linha
    private Integer gols;
    private Integer assistencias;
    private Integer chutes;
    private Integer chutesNoGol;
    private Integer desarmes;
    private Integer cruzamentos;

    public boolean isGoleiro() {
        return "Goleiro".equalsIgnoreCase(tipoPosicao) || defesas != null || porcentagemDefesa != null;
    }

    public String getSetorFormatado() {
        return (setor == null || setor.isEmpty()) ? "-" : String.join(", ", setor);
    }

    public String getNomeExibicaoSelect() {
        return favoritado ? "★ " + nome : nome;
    }
}
