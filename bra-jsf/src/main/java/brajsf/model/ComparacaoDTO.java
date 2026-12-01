package brajsf.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ComparacaoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private ClubeDTO clubeA;
    private ClubeDTO clubeB;
    private double chanceVitoriaA;
    private double chanceEmpate;
    private double chanceVitoriaB;
}