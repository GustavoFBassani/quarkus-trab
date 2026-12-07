# Roteiro de Testes — Mini E-Commerce em Microsserviços

Este documento reúne a sequência completa de testes manuais para validar a comunicação entre os 3 microsserviços rodando em memória (H2).

---

## Pré-requisito: Subir os 3 microsserviços

Abra **3 terminais** diferentes, entre na pasta de cada microsserviço e execute `./mvnw quarkus:dev`:

| Microsserviço | Porta | Papel |
| :--- | :--- | :--- |
| `produto-service` | `8081` | Catálogo (DummyJSON) e controle de estoque |
| `pagamento-service` | `8082` | Processamento e consulta de pagamentos |
| `pedido-service` | `8080` | Orquestrador de compras e cancelamentos |

---

## Teste 1: Sincronizar produtos da DummyJSON (`8081`)

Importa os produtos da API externa `https://dummyjson.com/products` via REST Client (`DummyJsonClient`) e salva no banco H2 em memória sem duplicar (`externalId`).

```bash
curl -X POST http://localhost:8081/products/sync
```

Em seguida, consulte o produto `1` para verificar o preço e o estoque inicial:

```bash
curl http://localhost:8081/products/1
```

---

## Teste 2: Criar um pedido via Orquestrador (`8080`)

Envia um pedido de compra para o `pedido-service`, que orquestra todo o fluxo entre os microsserviços:
1. Consulta o produto `1` no `produto-service` (`8081`) e valida se há estoque suficiente.
2. Abate `2` unidades do estoque na porta `8081`.
3. Salva o pedido no banco H2 da porta `8080`.
4. Envia a cobrança (`PIX`) para o `pagamento-service` (`8082`) e atualiza o status do pedido para `PAID`.

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "paymentMethod": "PIX", "items": [{"productId": 1, "quantity": 2}]}'
```

---

## Teste 3: Conferir efeitos nos serviços chamados (`8081` e `8082`)

Valida que a orquestração realmente atualizou os bancos independentes dos outros dois microsserviços:
* O `stock` do produto `1` deve ter diminuído em **2** unidades.
* O pagamento do pedido `1` deve aparecer com `"status": "APPROVED"`.

```bash
curl http://localhost:8081/products/1
curl http://localhost:8082/payments/order/1
```

---

## Teste 4: Cancelar o pedido e repor o estoque (`8080` -> `8081`)

Cancela o pedido `1` no `pedido-service`, que muda o status para `CANCELLED` e chama `increase-stock` no `produto-service` para devolver as 2 unidades ao estoque.

```bash
curl -X PATCH http://localhost:8080/orders/1/cancel
curl http://localhost:8081/products/1
```

---

## Teste 5: Health Checks, Métricas e Tolerância a Falhas

Verifica os endpoints de observabilidade configurados com SmallRye Health e Micrometer Prometheus:

```bash
# Saúde da aplicação (deve retornar "status": "UP")
curl http://localhost:8080/q/health

# Métricas no formato Prometheus
curl http://localhost:8080/q/metrics | head -n 20
```

*(Opcional — Fallback):* Para testar a tolerância a falhas (`@Timeout`, `@Retry`, `@Fallback`), pare o `pagamento-service` (`Ctrl + C` no terminal da `8082`) e execute novamente o **Teste 2**. O `pedido-service` não trava e cria o pedido com `"status": "AWAITING_PAYMENT"`.
