package bra_api.config;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import bra_api.exception.ConflitoDadosException;
import bra_api.exception.CredenciaisInvalidasException;
import bra_api.exception.RecursoNaoEncontradoException;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String BASE_PROBLEM_URL =
        "https://brasileriao-analyst.local/problems/";

    /**
     * Trata falhas de validacao de argumentos no corpo da requisicao.
     *
     * @param ex excecao de validacao Bean Validation
     * @return ProblemDetail com status 400 e lista de erros por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Um ou mais campos do payload sao invalidos."
        );
        problem.setTitle("Bad Request");
        problem.setType(URI.create(BASE_PROBLEM_URL + "validacao"));

        List<String> erros = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(erro -> erro.getField() + ": " + erro.getDefaultMessage()
                + " (valor rejeitado: " + erro.getRejectedValue() + ")")
            .toList();

        problem.setProperty("erros", erros);
        return problem;
    }

    /**
     * Trata falhas de autenticacao no login (UC 02).
     *
     * @param ex excecao de credenciais invalidas
     * @return ProblemDetail com status 401
     */
    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ProblemDetail handleUnauthorized(CredenciaisInvalidasException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED,
            ex.getMessage()
        );
        problem.setTitle("Unauthorized");
        problem.setType(URI.create(BASE_PROBLEM_URL + "autenticacao"));
        return problem;
    }

    /**
     * Trata recursos nao encontrados no banco de dados.
     *
     * @param ex excecao de recurso nao encontrado
     * @return ProblemDetail com status 404
     */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail handleNotFound(RecursoNaoEncontradoException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            ex.getMessage()
        );
        problem.setTitle("Not Found");
        problem.setType(URI.create(BASE_PROBLEM_URL + "recurso-nao-encontrado"));
        return problem;
    }

    /**
     * Trata conflitos de dados unicos (como e-mail duplicado no UC 01).
     *
     * @param ex excecao de conflito
     * @return ProblemDetail com status 409
     */
    @ExceptionHandler(ConflitoDadosException.class)
    public ProblemDetail handleConflict(ConflitoDadosException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            ex.getMessage()
        );
        problem.setTitle("Conflict");
        problem.setType(URI.create(BASE_PROBLEM_URL + "conflito-dados"));
        return problem;
    }

    /**
     * Trata violacoes de regras de negocio e inconsistencias semanticas.
     *
     * @param ex excecao de argumento invalido ou violacao de constraint
     * @return ProblemDetail com status 422
     */
    @ExceptionHandler({
        IllegalArgumentException.class,
        ConstraintViolationException.class
    })
    public ProblemDetail handleSemanticError(RuntimeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNPROCESSABLE_CONTENT,
            ex.getMessage()
        );
        problem.setTitle("Unprocessable Content");
        problem.setType(URI.create(BASE_PROBLEM_URL + "regra-negocio"));
        return problem;
    }

    /**
     * Trata falhas inesperadas no servidor.
     *
     * @param ex excecao generica nao tratada
     * @return ProblemDetail com status 500
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Erro interno ao processar a requisicao."
        );
        problem.setTitle("Internal Server Error");
        problem.setType(URI.create(BASE_PROBLEM_URL + "erro-interno"));
        return problem;
    }
}