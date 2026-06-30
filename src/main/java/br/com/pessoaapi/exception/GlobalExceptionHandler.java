package br.com.pessoaapi.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import io.swagger.v3.oas.annotations.Hidden;


import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * GLOBAL EXCEPTION HANDLER — intercepta exceções lançadas em qualquer lugar
 * da aplicação e converte para respostas HTTP padronizadas.
 *
 * @RestControllerAdvice → combina @ControllerAdvice + @ResponseBody.
 * Qualquer exceção não capturada localmente cai aqui.
 *
 * Usamos ProblemDetail (RFC 7807) — padrão moderno do Spring Boot 3.x.
 * Formato de resposta:
 * {
 *   "type": "about:blank",
 *   "title": "Pessoa não encontrada",
 *   "status": 404,
 *   "detail": "Pessoa não encontrada com ID: 99",
 *   "instance": "/api/v1/pessoas/99",
 *   "timestamp": "2024-01-15T10:30:00Z"
 * }
 *
 * Conexão → Módulo 5 (Exceções): onde capturar, onde lançar.
 * Conexão → Módulo 10 (REST): boas práticas de contrato de erro em APIs.
 */
@Slf4j
@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 404 — Pessoa não encontrada
     */
    @ExceptionHandler(PessoaNaoEncontradaException.class)
    public ProblemDetail handlePessoaNaoEncontrada(PessoaNaoEncontradaException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Pessoa não encontrada");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    /**
     * 409 Conflict — CPF já cadastrado
     */
    @ExceptionHandler(CpfJaCadastradoException.class)
    public ProblemDetail handleCpfDuplicado(CpfJaCadastradoException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflito de dados");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    /**
     * 400 Bad Request — falha na validação do @Valid.
     * Agrupa todos os erros de campo num mapa legível.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidacao(MethodArgumentNotValidException ex) {
        // Stream API (Módulo 4): coletando erros de validação num mapa campo → mensagem
        Map<String, String> erros = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        fe -> fe.getField(),
                        fe -> fe.getDefaultMessage(),
                        (msg1, msg2) -> msg1 + "; " + msg2  // campo com múltiplos erros
                ));

        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Um ou mais campos estão inválidos");
        problem.setTitle("Erro de validação");
        problem.setProperty("erros", erros);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    /**
     * 500 — Qualquer erro inesperado não tratado.
     * Evita vazar stack trace para o cliente.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenerico(Exception ex) {
        log.error("Erro inesperado: {}", ex.getMessage(), ex); // adiciona esse log
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado. Tente novamente.");
        problem.setTitle("Erro interno");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
