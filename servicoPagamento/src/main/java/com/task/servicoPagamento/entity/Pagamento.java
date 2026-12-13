package com.task.servicoPagamento.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_pagamento")
public class Pagamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long clienteId;
    private BigDecimal valor;
    private String status;
    private LocalDateTime criadoEm;

    public Pagamento() {}

    public Pagamento(Long clienteId, BigDecimal valor, String status) {
        this.clienteId = clienteId;
        this.valor = valor;
        this.status = status;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
