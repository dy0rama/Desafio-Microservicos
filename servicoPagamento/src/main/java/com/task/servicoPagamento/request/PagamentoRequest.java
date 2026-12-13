package com.task.servicoPagamento.request;

import java.math.BigDecimal;

public record PagamentoRequest(Long clienteId, BigDecimal valor) {
}
