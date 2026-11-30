package bra_api.exception;

public class RecursoNaoEncontradoException extends RuntimeException {

    // Exibe exceção com descrição
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
