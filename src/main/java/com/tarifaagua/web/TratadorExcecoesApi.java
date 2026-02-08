package com.tarifaagua.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.tarifaagua.domain.ValidadorTabelaTarifaria;
import com.tarifaagua.service.CalculoTarifarioService;
import com.tarifaagua.service.ConsumoForaDasFaixasException;
import com.tarifaagua.service.TabelaTarifariaService;
import com.tarifaagua.web.dto.RespostaErro;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class TratadorExcecoesApi {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarValidacao(MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        List<RespostaErro.ViolacaoCampo> violacoes = ex.getBindingResult().getAllErrors().stream()
                .map(error -> {
                    if (error instanceof FieldError fieldError) {
                        return new RespostaErro.ViolacaoCampo(fieldError.getField(), fieldError.getDefaultMessage());
                    }
                    return new RespostaErro.ViolacaoCampo(error.getObjectName(), error.getDefaultMessage());
                })
                .toList();

        RespostaErro body = RespostaErro.of(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                "Requisição inválida",
                request.getRequestURI(),
                violacoes);
        return org.springframework.http.ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarJsonInvalido(HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        RespostaErro body = RespostaErro.of(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                "JSON inválido: " + mostSpecificMessage(ex),
                request.getRequestURI(),
                List.of());
        return org.springframework.http.ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ValidadorTabelaTarifaria.ExcecaoValidacao.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarValidacaoTabelaTarifaria(
            ValidadorTabelaTarifaria.ExcecaoValidacao ex, HttpServletRequest request) {
        RespostaErro body = RespostaErro.of(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                ex.getMessage(),
                request.getRequestURI(),
                List.of());
        return org.springframework.http.ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(CalculoTarifarioService.TabelaTarifariaVigenteNaoEncontradaException.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarSemTabelaVigente(
            CalculoTarifarioService.TabelaTarifariaVigenteNaoEncontradaException ex, HttpServletRequest request) {
        RespostaErro body = RespostaErro.of(
                HttpStatus.CONFLICT.value(),
                "Conflito",
                ex.getMessage(),
                request.getRequestURI(),
                List.of());
        return org.springframework.http.ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(CalculoTarifarioService.CategoriaNaoEncontradaException.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarCategoriaNaoEncontrada(
            CalculoTarifarioService.CategoriaNaoEncontradaException ex, HttpServletRequest request) {
        RespostaErro body = RespostaErro.of(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                ex.getMessage(),
                request.getRequestURI(),
                List.of());
        return org.springframework.http.ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(TabelaTarifariaService.TabelaTarifariaNaoEncontradaException.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarTabelaNaoEncontrada(
            TabelaTarifariaService.TabelaTarifariaNaoEncontradaException ex, HttpServletRequest request) {
        RespostaErro body = RespostaErro.of(
                HttpStatus.NOT_FOUND.value(),
                "Não encontrado",
                ex.getMessage(),
                request.getRequestURI(),
                List.of());
        return org.springframework.http.ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(Exception.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarErroGenerico(Exception ex,
            HttpServletRequest request) {
        RespostaErro body = RespostaErro.of(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro interno",
                "Erro inesperado",
                request.getRequestURI(),
                List.of());
        return org.springframework.http.ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(ConsumoForaDasFaixasException.class)
    public org.springframework.http.ResponseEntity<RespostaErro> tratarConsumoForaDasFaixas(
            ConsumoForaDasFaixasException ex, HttpServletRequest request) {
        RespostaErro body = RespostaErro.of(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                ex.getMessage(),
                request.getRequestURI(),
                List.of());
        return org.springframework.http.ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    private static String mostSpecificMessage(Throwable ex) {
        Throwable cur = ex;
        while (cur.getCause() != null) {
            cur = cur.getCause();
        }
        return cur.getMessage();
    }
}
