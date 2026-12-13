package com.task.servicoPedido.config;

import com.task.servicoPedido.request.ItemRequest;
import com.task.servicoPedido.response.ItemBaixadoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Component
public class EstoqueClient {
    private final RestClient restClient;

    public EstoqueClient(@Value("${servicos.estoque.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public List<ItemBaixadoResponse> baixar(List<ItemRequest> itens) {
        try {
            return restClient.post()
                    .uri("/estoque/baixa")
                    .body(itens)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ItemBaixadoResponse>>() {});
        } catch (HttpClientErrorException e) {
            // repassa 404 (produto inexistente) ou 409 (estoque insuficiente)
            throw new ResponseStatusException(e.getStatusCode(), "Estoque: " + e.getStatusText());
        }
    }
}
