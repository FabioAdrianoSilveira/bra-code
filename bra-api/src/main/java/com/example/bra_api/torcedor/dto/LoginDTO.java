package com.example.bra_api.torcedor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais para autenticação de Torcedor.")
public record LoginDTO(
    @NotBlank(message = "O login (e-mail ou nome) é obrigatório!")
    @Schema(description = "E-mail ou nome de usuário", example = "joao@email.com")
    String login,

    @NotBlank(message = "A senha é obrigatória!")
    @Schema(description = "Senha do usuário", example = "Senha123")
    String senha
) {}

