package com.task.servicoEstoque.controller;

import com.task.servicoEstoque.entity.Produto;
import com.task.servicoEstoque.exception.ProdutoNaoEncontradoException;
import com.task.servicoEstoque.repository.ProdutoRepository;
import com.task.servicoEstoque.request.ItemBaixaRequest;
import com.task.servicoEstoque.response.ItemBaixadoResponse;
import com.task.servicoEstoque.service.EstoqueService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EstoqueController {
    private final ProdutoRepository produtoRepository;
    private final EstoqueService estoqueService;

    public EstoqueController(ProdutoRepository produtoRepository,  EstoqueService estoqueService) {
        this.produtoRepository = produtoRepository;
        this.estoqueService = estoqueService;
    }

    @PostMapping("/produtos")
    public Produto criar(@RequestBody Produto produto){
        return produtoRepository.save(produto);
    }

    @GetMapping("/produtos/{id}")
    public Produto buscar(@PathVariable Long id){
        return produtoRepository.findById(id).orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    @PostMapping("/estoque/baixa")
    public List<ItemBaixadoResponse> baixar(@RequestBody List<ItemBaixaRequest> itens) {
        return estoqueService.baixar(itens);
    }
}
