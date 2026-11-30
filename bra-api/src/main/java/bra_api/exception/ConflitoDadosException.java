package bra_api.exception;

public class ConflitoDadosException extends RuntimeException {

    // Exibe exceção com descrição
    public ConflitoDadosException(String mensagem) {
        super(mensagem);
    }
}
