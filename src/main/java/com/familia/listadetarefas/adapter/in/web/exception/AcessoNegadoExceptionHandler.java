package com.familia.listadetarefas.adapter.in.web.exception;

import com.familia.listadetarefas.domain.exception.AcessoNegadoException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fica em um arquivo separado de propósito, para não sobrescrever o GlobalExceptionHandler
 * que você já tem. O @Order garante que este rode ANTES do handler genérico (Exception.class),
 * senão o genérico responderia 500 para esta exceção.
 * Quando quiser, dá para mover este método para dentro do GlobalExceptionHandler.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AcessoNegadoExceptionHandler {

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<Object> handleAcessoNegado(AcessoNegadoException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", HttpStatus.FORBIDDEN.value());
        body.put("mensagem", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }
}
