package bra_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TorcedorAtualizacaoRequestDTO(
    @NotBlank(message = "O nome e obrigatorio.")
    @Size(max = 120, message = "O nome deve ter no maximo 120 caracteres.")
    String nome,

    @NotBlank(message = "O e-mail e obrigatorio.")
    @Email(message = "Informe um e-mail valido.")
    @Size(max = 150, message = "O e-mail deve ter no maximo 150 caracteres.")
    String email,

    @Size(min = 6, max = 100, message = "A nova senha deve ter entre 6 e 100 caracteres.")
    String novaSenha,

    Long clubeCoracaoId
) {
}