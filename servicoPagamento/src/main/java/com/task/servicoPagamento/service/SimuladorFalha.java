package com.task.servicoPagamento.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class SimuladorFalha {
    private final AtomicBoolean ativo = new AtomicBoolean(false);

    public boolean estaAtivo() { return ativo.get(); }

    public void definir(boolean valor) { ativo.set(valor); }
}