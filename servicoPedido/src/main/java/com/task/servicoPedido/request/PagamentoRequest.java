package com.task.servicoPedido.request;

import java.math.BigDecimal;

// contrato com o cobrar-service
public record PagamentoRequest(Long clienteId, BigDecimal valor) {}
