package com.task.servicoPedido.config;

import com.task.servicoPedido.request.PagamentoRequest;
import com.task.servicoPedido.response.PagamentoResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PagamentoClient {
    private final RestClient restClient;

    public PagamentoClient(@Value("${servicos.pagamento.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @CircuitBreaker(name = "pagamento", fallbackMethod = "pagamentoFallback")
    public PagamentoResponse cobrar(PagamentoRequest request) {
        return restClient.post()
                .uri("/pagamentos")
                .body(request)
                .retrieve()
                .body(PagamentoResponse.class);
    }

    // Mesmos parâmetros do metodo original + o erro que causou o fallback
    private PagamentoResponse pagamentoFallback(PagamentoRequest request, Throwable erro) {
        System.out.println("Fallback acionado: " + erro.getClass().getSimpleName());
        return new PagamentoResponse(null, "PENDENTE");
    }
}
