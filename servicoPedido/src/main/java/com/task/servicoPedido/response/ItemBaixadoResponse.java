package com.task.servicoPedido.response;

import java.math.BigDecimal;

// o que o estoque-service devolve após a baixa
public record ItemBaixadoResponse(Long produtoId, Integer quantidade, BigDecimal precoUnitario) {}
