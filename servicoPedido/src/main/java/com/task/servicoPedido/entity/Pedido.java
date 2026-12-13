package com.task.servicoPedido.entity;

import com.task.servicoPedido.enums.StatusPedido;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_pedido")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long clienteId;

    @Enumerated(EnumType.STRING)
    private StatusPedido status;

    private BigDecimal valorTotal;
    private LocalDateTime criadoEm;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "pedido_id")
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {}

    public Pedido(Long clienteId, StatusPedido status, BigDecimal valorTotal) {
        this.clienteId = clienteId;
        this.status = status;
        this.valorTotal = valorTotal;
        this.criadoEm = LocalDateTime.now();
    }

    public void adicionarItem(ItemPedido item) {
        itens.add(item);
    }

    public Long getId() {
        return id;
    }
    public Long getClienteId() {
        return clienteId;
    }
    public StatusPedido getStatus() {
        return status;
    }
    public BigDecimal getValorTotal() {
        return valorTotal;
    }
    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
    public List<ItemPedido> getItens() {
        return itens;
    }
}
