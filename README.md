# Desafio: Arquitetura de Microsserviços

Sistema de pedidos com 4 microsserviços em Java 21 e Spring Boot 4, 
demonstrando database per service (simulado por schemas) e Circuit Breaker com fallback.

## Arquitetura

| Serviço | Porta | Domínio | Schema MySQL | Tabelas |
|---|---|---|---|---|
| cliente-service | 8081 | Clientes | clientedb | tb_cliente |
| estoque-service | 8082 | Produtos e estoque | estoquedb | tb_produto |
| pagamento-service | 8083 | Cobrança | pagamentodb | tb_pagamento |
| pedido-service | 8080 | Pedidos (orquestrador) | pedidodb | tb_pedido, tb_item_pedido |

```mermaid
sequenceDiagram
    participant C as Cliente da API
    participant P as pedido-service
    participant CL as cliente-service
    participant E as estoque-service
    participant PG as pagamento-service
    C->>P: POST /pedidos
    P->>CL: GET /clientes/{id}
    P->>E: POST /estoque/baixa
    P->>PG: POST /pagamentos (Circuit Breaker)
    PG-->>P: APROVADO (ou fallback: PENDENTE)
    P-->>C: Pedido CONFIRMADO / PAGAMENTO_PENDENTE
```

## Isolamento de dados

Cada serviço tem seu próprio schema e suas próprias tabelas. Não existe nenhuma 
chave estrangeira entre domínios: `tb_pedido` guarda `cliente_id` e `produto_id` 
como colunas simples. A única relação do projeto é `tb_pedido` → `tb_item_pedido`, 
dentro do mesmo serviço.

## Circuit Breaker

Implementado com Resilience4j no `PagamentoClient` (pedido-service → pagamento-service).
- Janela de 5 chamadas, mínimo de 3 para avaliar, abre com 50% de falhas
- Fica aberto por 10s, depois HALF_OPEN com 2 chamadas de teste
- **Fallback:** devolve status `PENDENTE`, e o pedido é salvo como `PAGAMENTO_PENDENTE`

## Como rodar

Pré-requisitos: Java 21, Maven, Docker (ou MySQL local).

1. `docker compose up -d` e criar os schemas:
   `CREATE DATABASE clientedb; CREATE DATABASE estoquedb; CREATE DATABASE pagamentodb; CREATE DATABASE pedidodb;`
2. Subir cada serviço (`mvn spring-boot:run` dentro da pasta de cada um).
3. Credenciais de banco usadas: `root/root` (apenas ambiente local de estudo).

## Exemplos de uso

[coloque aqui os exemplos de cadastro de cliente, produto e criação de pedido]

## Demonstração do Circuit Breaker

1. Pedido normal → `CONFIRMADO` (circuito CLOSED)
2. Ligar falha: `PUT :8083/pagamentos/simulacao/falha?ativo=true`
3. Enviar 3 pedidos → `PAGAMENTO_PENDENTE` (fallback), circuito OPEN
4. Desligar a falha e enviar pedido → continua PENDENTE (circuito aberto não chama o serviço)
5. Após 10s → HALF_OPEN → 2 pedidos OK → CLOSED

![Circuito aberto](docs/circuit-open.png)
![Eventos](docs/circuit-events.png)

## Limitações conhecidas

- Se o pagamento falha, o estoque já baixado **não é estornado** automaticamente 
  (seria necessário um padrão de compensação/Saga, fora do escopo do desafio).
- Os serviços usam URLs fixas, sem service discovery.
- Entidades expostas diretamente em alguns controllers (sem DTOs de resposta).
