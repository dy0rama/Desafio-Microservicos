package com.task.servicoPagamento.controller;

import com.task.servicoPagamento.entity.Pagamento;
import com.task.servicoPagamento.repository.PagamentoRepository;
import com.task.servicoPagamento.request.PagamentoRequest;
import com.task.servicoPagamento.response.PagamentoResponse;
import com.task.servicoPagamento.service.SimuladorFalha;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PagamentoController {
    private final PagamentoRepository pagamentoRepository;
    private final SimuladorFalha simuladorFalha;

    public PagamentoController(PagamentoRepository pagamentoRepository, SimuladorFalha simuladorFalha) {
        this.pagamentoRepository = pagamentoRepository;
        this.simuladorFalha = simuladorFalha;
    }

    @PostMapping("/pagamentos")
    public PagamentoResponse cobrar(@RequestBody PagamentoRequest pagamentoRequest) {
        if (simuladorFalha.estaAtivo()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Falha simulada no pagamento");
        }

        Pagamento pagamento = pagamentoRepository
                .save(new Pagamento(pagamentoRequest.clienteId(), pagamentoRequest.valor(), "APROVADO"));

        return new PagamentoResponse(pagamento.getId(), pagamento.getStatus());
    }

    @PutMapping("/pagamentos/simulacao/falha")
    public String alternaFalha(@RequestParam boolean ativo){
        simuladorFalha.definir(ativo);

        return "Falha simulada: " + ativo;
    }
}
