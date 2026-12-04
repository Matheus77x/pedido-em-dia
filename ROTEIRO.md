# Roteiro de apresentação

1. Problema: encomendas espalhadas, alterações que não chegam à produção, entregas sem conferência do pagamento, prazos prometidos sem visão da capacidade e falta de material.
2. Solução: uma fonte única para pedido, itens, valores, pagamentos, situação e histórico.
3. Modelagem: Cliente 1-0..* Pedido; Pedido 1-1..* ItemPedido, 1-0..* Pagamento e 1-1..* HistoricoPedido (composições); ItemPedido 0..*-0..* Material (@ManyToMany). Os enums limitam situação, status do pagamento, forma, tipo de pagamento, canal e tipo de evento.
4. Arquitetura: monolito em camadas. O Controller recebe a requisição, o Service coordena e controla a transação, o Domain aplica as regras e o Repository grava no H2 com JPA.
5. Regras importantes: nada de setters genéricos; a edição só vale antes da produção; não se entrega com saldo; não se produz sem material; não se aceita pagamento maior que o saldo; a capacidade diária é respeitada.

## Demonstração prática

- Na aba Materiais, cadastre "Caneca branca" com estoque 0 e mínimo 5.
- Na aba Pedidos, cadastre a Ana Silva (WhatsApp) com 2 itens: canecas a R$ 35,00 ligadas ao material Caneca branca e chaveiros a R$ 8,00. Aplique R$ 10,00 de desconto e veja o total calculado.
- Abra o pedido e tente → EM PRODUCAO. O sistema recusa por falta de material. Use → AGUARDANDO MATERIAL.
- Clique em Editar detalhes e mude a personalização. Abra de novo e mostre no Histórico o valor antigo, o novo e o responsável.
- Registre um sinal via PIX: o status passa a PARCIAL. Dê entrada no estoque e avance para EM PRODUCAO e depois PRONTO.
- Tente → ENTREGUE: o sistema bloqueia por saldo em aberto. Registre a quitação e então entregue.
- Mostre os cards (recebido, a receber, lucro estimado), os filtros por pagamento e atrasados, e a aba Agenda.
- No código: `Pedido.java` (registrarPagamento, avancarSituacao, alterarDetalhes), as anotações JPA, `PedidoService` (@Transactional, capacidade), `PedidoTest`.

## GitHub

Para um repositório novo vazio, na pasta do projeto:
```
git init
git add .
git commit -m "Adiciona estrutura do Pedido em Dia"
git branch -M main
git remote add origin URL_DO_SEU_REPOSITORIO
git push -u origin main
```
Se a equipe já tem repositório, clone o existente e integre as mudanças sem apagar histórico. A implementação entregue neste pacote é uma referência completa; para cumprir a colaboração, a equipe deve combinar uma base e fazer contribuições reais de cada responsável, em vez de apenas criar branches vazias depois de publicar tudo.

Exemplo de fluxo individual (troque o nome pela funcionalidade real):
```
git switch main
git pull origin main
git switch -c feature/cadastro-encomendas
# realizar e testar a implementação da sua responsabilidade
git add .
git commit -m "Implementa cadastro de encomendas"
git push -u origin feature/cadastro-encomendas
```
No GitHub, abra Compare & pull request, selecione main como base, descreva a mudança e solicite revisão. Entregue o link da branch real, além do link do repositório e UML. Mantenha as branches até a avaliação.

## Perguntas comuns

JPA: especificação Java para mapear objetos em tabelas. Hibernate é a implementação usada pelo Spring Boot.
REST: padrão de comunicação HTTP; POST cria, GET consulta, PATCH altera.
H2: banco relacional embarcado, salva em arquivo e não precisa instalar servidor de banco.
Por que não tem DELETE? Pedidos e pagamentos são preservados para consulta e auditoria; existe o cancelamento com motivo.
Por que não tem setters? As mudanças devem respeitar regras de negócio e registrar histórico.
Por que @Transactional? Para que alteração e histórico sejam gravados na mesma transação.
