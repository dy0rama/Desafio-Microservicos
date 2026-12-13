package com.task.servicoPedido.request;

import java.util.List;

// o que o cliente da API manda para criar um pedido
public record PedidoRequest(Long clienteId, List<ItemRequest> itens) {}
