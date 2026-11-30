package bra_api.exception;

public class CredenciaisInvalidasException extends RuntimeException {

    // Exibe exceção com descrição
    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}