package com.task.servicoEstoque.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EstoqueInsuficienteException extends RuntimeException {
    public EstoqueInsuficienteException(Long id, int disponivel, int solicitado) {
        super("Estoque insuficiente para o produto " + id
                + ": disponível " + disponivel + ", solicitado " + solicitado);
    }
}
