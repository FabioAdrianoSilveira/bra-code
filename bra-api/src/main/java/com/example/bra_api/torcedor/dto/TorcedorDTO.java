package com.example.bra_api.torcedor.dto;

import com.example.bra_api.torcedor.model.Torcedor;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object para manipulação de Torcedores na API.
 */
@Schema(description = "Dados do Torcedor para cadastro, atualização e resposta.")
public record TorcedorDTO(
    @Schema(description = "Identificador único do torcedor", example = "1")
    Long id,

    @NotBlank(message = "O nome é obrigatório!")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres.")
    @Schema(description = "Nome completo do torcedor", example = "João Silva")
    String nome,

    @NotBlank(message = "O e-mail é obrigatório!")
    @Email(message = "Formato de e-mail inválido!")
    @Schema(description = "Endereço de e-mail do torcedor (único)", example = "joao@email.com")
    String email,

    @NotBlank(message = "A senha é obrigatória!")
    @Size(min = 4, max = 50, message = "A senha deve ter pelo menos 4 caracteres.")
    @Schema(description = "Senha de acesso do torcedor", example = "Senha123")
    String senha,

    @NotBlank(message = "O clube é obrigatório!")
    @Schema(description = "Clube de coração do torcedor", example = "Flamengo")
    String clube
) {

    public static TorcedorDTO from(Torcedor torcedor) {
        if (torcedor == null) return null;
        return new TorcedorDTO(
            torcedor.getId(),
            torcedor.getNome(),
            torcedor.getEmail(),
            torcedor.getSenha(),
            torcedor.getClube()
        );
    }

    public Torcedor toEntity() {
        return new Torcedor(id, nome, email, senha, clube);
    }
}

