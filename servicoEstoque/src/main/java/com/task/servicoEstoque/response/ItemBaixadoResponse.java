package com.task.servicoEstoque.response;

import java.math.BigDecimal;

public record ItemBaixadoResponse(Long produtoId, Integer quantidade, BigDecimal precoUnitario) {}
