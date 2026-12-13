package com.task.servicoEstoque.service;

import com.task.servicoEstoque.entity.Produto;
import com.task.servicoEstoque.exception.ProdutoNaoEncontradoException;
import com.task.servicoEstoque.repository.ProdutoRepository;
import com.task.servicoEstoque.request.ItemBaixaRequest;
import com.task.servicoEstoque.response.ItemBaixadoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EstoqueService {
    private final ProdutoRepository produtoRepository;

    public EstoqueService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public List<ItemBaixadoResponse> baixar(List<ItemBaixaRequest> itens){
        return itens.stream().map(item -> {
            Produto produto = produtoRepository.findById(item.produtoId())
                    .orElseThrow(() -> new ProdutoNaoEncontradoException(item.produtoId()));

            produto.baixar(item.quantidade());

            return new ItemBaixadoResponse(produto.getId(), item.quantidade(), produto.getPreco());
        }).toList();
    }
}
