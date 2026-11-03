package com.example.bra_api.torcedor.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta padrão com mensagem para operações da API.")
public record MensagemRespostaDTO(
    @Schema(description = "Mensagem descritiva da operação")
    String mensagem,

    @Schema(description = "Indica se a operação foi bem-sucedida")
    boolean sucesso
) {
    public static MensagemRespostaDTO ok(String msg) {
        return new MensagemRespostaDTO(msg, true);
    }

    public static MensagemRespostaDTO erro(String msg) {
        return new MensagemRespostaDTO(msg, false);
    }
}

