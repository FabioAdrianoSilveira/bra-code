package bra_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record LinhaIngestaoDTO(
    @NotBlank @JsonProperty("atleta_nome") String atletaNome,
    @NotBlank @JsonProperty("clube_nome") String clubeNome,
    @NotNull @PositiveOrZero Integer impedimentos,
    @NotNull @PositiveOrZero Integer cruzamentos,
    @NotNull @PositiveOrZero Integer interceptacoes,
    @NotNull @PositiveOrZero Integer desarmes,
    @NotNull @PositiveOrZero Integer gols,
    @NotNull @PositiveOrZero Integer assistencias,
    @NotNull @PositiveOrZero Integer chutes,
    @NotNull @PositiveOrZero @JsonProperty("chutes_no_gol") Integer chutesNoGol,
    @NotNull @PositiveOrZero @JsonProperty("gols_penalti") Integer golsPenalti,
    @NotNull @PositiveOrZero
    @JsonProperty("tentativas_penalti") Integer tentativasPenalti
) {
}
