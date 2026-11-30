package bra_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChancesPartidaDTO(
    Double golsEsperadosTimeA,
    Double golsEsperadosTimeB,
    Double chanceVitoriaTimeA,
    Double chanceEmpate,
    Double chanceVitoriaTimeB
) {
}