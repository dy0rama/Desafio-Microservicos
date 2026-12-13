package com.task.servicoPedido.service;

import com.task.servicoPedido.config.ClienteClient;
import com.task.servicoPedido.config.EstoqueClient;
import com.task.servicoPedido.config.PagamentoClient;
import com.task.servicoPedido.entity.ItemPedido;
import com.task.servicoPedido.entity.Pedido;
import com.task.servicoPedido.enums.StatusPedido;
import com.task.servicoPedido.repository.PedidoRepository;
import com.task.servicoPedido.request.PagamentoRequest;
import com.task.servicoPedido.request.PedidoRequest;
import com.task.servicoPedido.response.ItemBaixadoResponse;
import com.task.servicoPedido.response.PagamentoResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoService {
    private final ClienteClient clienteClient;
    private final EstoqueClient estoqueClient;
    private final PagamentoClient pagamentoClient;
    private final PedidoRepository pedidoRepository;

    public PedidoService(ClienteClient clienteClient, EstoqueClient estoqueClient,
                         PagamentoClient pagamentoClient, PedidoRepository pedidoRepository) {
        this.clienteClient = clienteClient;
        this.estoqueClient = estoqueClient;
        this.pagamentoClient = pagamentoClient;
        this.pedidoRepository = pedidoRepository;
    }

    public Pedido criar(PedidoRequest request) {
        // 1. cliente existe? (lança 404 se não)
        clienteClient.buscar(request.clienteId());

        // 2. baixa o estoque (lança 404/409 se não der) e recebe os preços
        List<ItemBaixadoResponse> baixados = estoqueClient.baixar(request.itens());

        // 3. calcula o total com os preços que o estoque informou
        BigDecimal total = baixados.stream()
                .map(i -> i.precoUnitario().multiply(BigDecimal.valueOf(i.quantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. cobra no pagamento-service
        PagamentoResponse pagamento = pagamentoClient.cobrar(
                new PagamentoRequest(request.clienteId(), total));

        // 5. define o status conforme a resposta do pagamento
        StatusPedido status = "APROVADO".equals(pagamento.status())
                ? StatusPedido.CONFIRMADO
                : StatusPedido.PAGAMENTO_PENDENTE;

        // 6. monta e salva o pedido
        Pedido pedido = new Pedido(request.clienteId(), status, total);
        baixados.forEach(i -> pedido.adicionarItem(
                new ItemPedido(i.produtoId(), i.quantidade(), i.precoUnitario())));

        return pedidoRepository.save(pedido);
    }
}
