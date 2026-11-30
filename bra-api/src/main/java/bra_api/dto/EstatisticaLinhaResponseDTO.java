package bra_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EstatisticaLinhaResponseDTO(
    Integer impedimentos,
    Integer cruzamentos,
    Integer interceptacoes,
    Integer desarmes,
    Integer gols,
    Integer assistencias,
    Integer chutes,
    Integer chutesNoGol,
    Integer golsPenalti,
    Integer tentativasPenalti
) {
}