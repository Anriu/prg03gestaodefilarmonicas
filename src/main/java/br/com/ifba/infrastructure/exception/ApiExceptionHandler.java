package br.com.ifba.infrastructure.exception;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Tratamento global de exceções: intercepta as exceções lançadas pelos
 * controllers e devolve uma resposta JSON padronizada ({@link ErrorResponse}).
 *
 * <p>Estender {@link ResponseEntityExceptionHandler} faz com que os erros do
 * próprio Spring (JSON malformado, parâmetro com tipo errado...) também
 * recebam o status correto.</p>
 *
 * @author anriu
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Define se o stack trace deve ser enviado ao cliente.
     * Padrão {@code false}: detalhes internos ficam só no log.
     */
    @Value("${server.error.include-exception:false}")
    private boolean printStackTrace;

    /**
     * Regra de negócio violada → 400 (Bad Request).
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Object> handleBusinessException(
            final BusinessException businessException,
            final WebRequest request) {

        final String mensagemErro = businessException.getMessage();

        logger.error(mensagemErro, businessException);

        return construirMensagemDeErro(businessException, mensagemErro, HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Recurso inexistente → 404 (Not Found).
     */
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<Object> handleNotFoundException(
            final NotFoundException notFoundException,
            final WebRequest request) {

        final String mensagemErro = notFoundException.getMessage();

        logger.error(mensagemErro, notFoundException);

        return construirMensagemDeErro(notFoundException, mensagemErro, HttpStatus.NOT_FOUND, request);
    }

    /**
     * Login inválido ou usuário não autenticado → 401 (Unauthorized).
     */
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<Object> handleUnauthorizedException(
            final UnauthorizedException unauthorizedException,
            final WebRequest request) {

        final String mensagemErro = unauthorizedException.getMessage();

        logger.warn(mensagemErro);

        return construirMensagemDeErro(unauthorizedException, mensagemErro, HttpStatus.UNAUTHORIZED, request);
    }

    /**
     * Usuário sem permissão para o registro pedido → 403 (Forbidden).
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<Object> handleForbiddenException(
            final ForbiddenException forbiddenException,
            final WebRequest request) {

        final String mensagemErro = forbiddenException.getMessage();

        logger.warn(mensagemErro);

        return construirMensagemDeErro(forbiddenException, mensagemErro, HttpStatus.FORBIDDEN, request);
    }

    /**
     * Violação de chave estrangeira (ex.: excluir peça usada numa farda) → 409 (Conflict).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<Object> handleDataIntegrityViolationException(
            final DataIntegrityViolationException exception,
            final WebRequest request) {

        final String mensagemErro =
                "Operação não permitida: o registro está vinculado a outros cadastros.";

        logger.error(mensagemErro, exception);

        return construirMensagemDeErro(exception, mensagemErro, HttpStatus.CONFLICT, request);
    }

    /**
     * Qualquer outro erro inesperado → 500 (Internal Server Error).
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Object> handleAllUncaughtException(
            final Exception exception,
            final WebRequest request) {

        final String mensagemErro = "Ocorreu um erro inesperado no servidor.";

        logger.error(mensagemErro, exception);

        return construirMensagemDeErro(exception, mensagemErro, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    /**
     * Falha nas validações dos DTOs (anotações do Bean Validation + {@code @Valid}) → 400.
     *
     * <p>Sobrescreve o tratamento padrão do Spring, que devolve uma resposta grande e
     * confusa. Aqui cada erro vira uma String "campo: mensagem" na lista {@code errors}.</p>
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException exception,
            final HttpHeaders headers,
            final HttpStatusCode statusCode,
            final WebRequest request) {

        List<String> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .toList();

        logger.warn("Campos inválidos: " + errors);

        ErrorResponse errorResponse =
                new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Cheque o(s) campo(s) com erro(s).");
        errorResponse.setErrors(errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Erros tratados pelo próprio Spring (JSON malformado, enum inválido, parâmetro
     * com tipo errado...). Sobrescrito para que também usem o formato {@link ErrorResponse},
     * em vez do formato padrão do Spring.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            final Exception exception,
            final Object body,
            final HttpHeaders headers,
            final HttpStatusCode statusCode,
            final WebRequest request) {

        String mensagemErro;
        if (exception instanceof HttpMessageNotReadableException) {
            mensagemErro = "Corpo da requisição inválido: verifique o JSON enviado (tipos, valores de enum e datas).";
        } else if (body instanceof ProblemDetail problemDetail && problemDetail.getDetail() != null) {
            mensagemErro = problemDetail.getDetail();
        } else {
            mensagemErro = exception.getMessage();
        }

        logger.warn(mensagemErro, exception);

        ErrorResponse errorResponse = new ErrorResponse(statusCode.value(), mensagemErro);
        return ResponseEntity.status(statusCode).headers(headers).body(errorResponse);
    }

    /**
     * Constrói a resposta de erro. Reutilizado por todos os handlers da classe.
     *
     * @param exception  exceção capturada.
     * @param message    mensagem enviada ao cliente.
     * @param httpStatus status HTTP da resposta.
     * @param request    requisição que gerou o erro.
     * @return resposta com o {@link ErrorResponse} no corpo.
     */
    private ResponseEntity<Object> construirMensagemDeErro(
            final Exception exception,
            final String message,
            final HttpStatus httpStatus,
            final WebRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(httpStatus.value(), message);

        if (this.printStackTrace) {
            StringWriter stackTrace = new StringWriter();
            exception.printStackTrace(new PrintWriter(stackTrace));
            errorResponse.setStackTrace(stackTrace.toString());
        }

        return ResponseEntity.status(httpStatus).body(errorResponse);
    }
}
