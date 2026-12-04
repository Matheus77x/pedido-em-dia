# Pedido em Dia

Projeto da disciplina de Backend Avançado.

Sistema interno para uma pequena empresa que produz produtos personalizados sob encomenda. Hoje os pedidos chegam por WhatsApp, Instagram e presencialmente e ficam anotados em cadernos, planilhas e conversas. A ideia do sistema é concentrar tudo em um lugar só: o que foi combinado com o cliente, em que etapa está a produção, quanto já foi pago e o que mudou no pedido.

## O que o sistema faz

- Cadastro de pedidos com um ou mais itens, cada um com quantidade, personalização, preço e custo
- Cálculo do valor do pedido: subtotal dos itens, desconto, total, valor pago, saldo e lucro estimado
- Controle de pagamentos (sinal, parcial e quitação) com status PENDENTE, PARCIAL ou PAGO
- Acompanhamento da situação: RECEBIDO, AGUARDANDO_MATERIAL, EM_PRODUCAO, PRONTO, ENTREGUE ou CANCELADO
- Histórico do pedido com tudo que aconteceu: criação, alterações, mudanças de situação, pagamentos e cancelamento, com data e responsável
- Cadastro de materiais com estoque
- Limite de pedidos por dia e agenda com a ocupação dos próximos dias
- Resumo geral com faturamento, valor recebido, valor a receber e lucro estimado

### Regras principais

- O pedido só pode ser editado antes de entrar em produção. Assim a produção não trabalha com informação antiga.
- Não é possível marcar como ENTREGUE se ainda houver saldo a pagar.
- Não é possível começar a produção se faltar algum material do pedido. Nesse caso ele vai para AGUARDANDO_MATERIAL.
- O pagamento não pode ser maior que o saldo.
- Não é possível cadastrar pedido em uma data que já atingiu o limite diário (configurado em `application.properties`).
- Pedidos não são apagados. Quando necessário, o pedido é cancelado com um motivo.

Ficou de fora desta versão: login, integração com WhatsApp e Instagram, pagamento online e baixa automática do estoque por quantidade usada.

## Arquitetura

Escolhemos um **monolito em camadas** com Spring Boot, Spring Data JPA e banco H2.

A empresa é pequena e precisa de algo simples de manter e barato de rodar. Uma aplicação única com banco embarcado roda em qualquer computador, sem precisar de servidor. O sistema tem poucas entidades e todas giram em torno do pedido, então dividir em microsserviços só deixaria tudo mais complicado. A divisão em camadas também é a forma que a equipe já conhece e facilita dividir o trabalho entre os integrantes.

Organização das pastas em `src/main/java/br/com/pedidoemdia`:

- `domain`: entidades e regras de negócio (Cliente, Pedido, ItemPedido, Material, Pagamento, HistoricoPedido e os enums)
- `dto`: dados de entrada e de saída da API
- `repository`: acesso ao banco com Spring Data JPA
- `service`: regras que dependem do banco e controle de transação
- `controller`: endpoints REST e tratamento de erros
- `resources/static`: tela simples em HTML e JavaScript para testar o sistema

As entidades não têm setters. Toda mudança passa por métodos como `alterarDetalhes`, `avancarSituacao`, `registrarPagamento` e `cancelar`, que validam a regra e gravam o histórico.

## Diagrama de classes

![Diagrama UML](docs/diagrama-uml.png)

O diagrama também está em [PDF](docs/diagrama-uml.pdf).

Relacionamentos:

- Cliente 1 para 0..* Pedido (`@OneToMany` / `@ManyToOne`)
- Pedido 1 para 1..* ItemPedido (`@OneToMany` com cascade e orphanRemoval)
- Pedido 1 para 0..* Pagamento (`@OneToMany`)
- Pedido 1 para 1..* HistoricoPedido (`@OneToMany`)
- ItemPedido 0..* para 0..* Material (`@ManyToMany` com a tabela `item_material`)

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | /pedidos | Cadastrar pedido |
| GET | /pedidos | Listar (filtros: situacao, statusPagamento, dataEntrega, cliente, atrasados) |
| GET | /pedidos/{id} | Ver o pedido completo |
| PUT | /pedidos/{id} | Editar itens, data, desconto e observações |
| PATCH | /pedidos/{id}/situacao | Mudar a situação |
| POST | /pedidos/{id}/cancelamento | Cancelar |
| POST | /pedidos/{id}/pagamentos | Registrar pagamento |
| GET | /pedidos/{id}/pagamentos | Listar pagamentos |
| GET | /pedidos/{id}/historico | Histórico do pedido |
| POST / GET | /clientes | Cadastrar e listar clientes |
| GET | /clientes/{id}/pedidos | Pedidos de um cliente |
| POST / GET | /materiais | Cadastrar e listar materiais |
| POST | /materiais/{id}/movimentos | Entrada ou saída de estoque |
| GET | /relatorios/resumo | Resumo geral |
| GET | /relatorios/agenda | Ocupação por dia |

Exemplo de cadastro:

```json
{
  "cliente": "Ana Silva",
  "contato": "83999999999",
  "canalOrigem": "WHATSAPP",
  "dataEntrega": "2026-12-20",
  "desconto": 10.00,
  "responsavel": "Helena",
  "itens": [
    { "produto": "Caneca", "quantidade": 20, "personalizacao": "Nome dos noivos",
      "valorUnitario": 35.00, "custoUnitario": 12.00 }
  ]
}
```

Exemplo de pagamento: `{ "valor": 200.00, "forma": "PIX", "responsavel": "Helena" }`

## Como executar

É preciso ter Java 17 ou superior e Maven.

```
mvn spring-boot:run
```

No Windows também dá para usar o `iniciar.bat`. Depois é só abrir http://localhost:8080.

Para rodar os testes: `mvn test`

## Divisão da equipe

| Funcionalidade | Branch |
|---|---|
| Cadastro de encomendas | feature/cadastro-encomendas |
| Consulta de pedidos | feature/consulta-pedidos |
| Controle de pagamentos | feature/controle-pagamentos |
| Situação e materiais | feature/situacao-materiais |
| Histórico e relatórios | feature/historico-relatorios |
