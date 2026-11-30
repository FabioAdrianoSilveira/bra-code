package bra_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ComparacaoClubesResponseDTO(
    ClubeResumoDTO timeA,
    ClubeResumoDTO timeB,
    ChancesPartidaDTO chancesPartida
) {
}