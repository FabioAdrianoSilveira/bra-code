package bra_api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TorcedorResponseDTO(
    Long id,
    String nome,
    String email,
    ClubeResumoDTO clubeCoracao,
    List<Long> atletasFavoritosIds
) {
}