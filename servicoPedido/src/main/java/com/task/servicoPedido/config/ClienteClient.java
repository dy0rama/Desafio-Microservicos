package com.task.servicoPedido.config;

import com.task.servicoPedido.response.ClienteResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ClienteClient {

    private final RestClient restClient;

    public ClienteClient(@Value("${servicos.cliente.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public ClienteResponse buscar(Long id) {
        try {
            ClienteResponse cliente = restClient.get()
                    .uri("/clientes/{id}", id)
                    .retrieve()
                    .body(ClienteResponse.class);

            if (cliente == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado: " + id);
            }
            return cliente;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado: " + id);
        }
    }
}
