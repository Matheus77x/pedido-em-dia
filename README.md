# Pedido em Dia

Backend Avançado — sistema interno de encomendas personalizadas. Centraliza pedidos antes espalhados por conversas, cadernos e planilhas. O cliente não possui cadastro separado: seus dados ficam no pedido. Não há login, pagamentos, estoque, exclusão nem integração externa.

## Executar no VS Code (Windows)

1. Instale Java JDK 17 ou 21, Apache Maven 3.9 e a extensão Extension Pack for Java no VS Code. Confirme `java -version` e `mvn -v` no terminal. Se instalar agora, reabra o VS Code para atualizar o PATH.
2. Extraia o ZIP e abra a pasta PedidoEmDia (aquela que contém pom.xml).
3. Execute `mvn spring-boot:run` no terminal ou abra iniciar.bat. Na primeira execução o Maven precisa de internet para baixar dependências.
4. Abra http://localhost:8080 no navegador. Não use Live Server: o Spring Boot fornece o servidor e a API.
5. Para parar, pressione Ctrl+C. O H2 cria o banco local na pasta dados, que não deve ser publicada no GitHub.
6. Testes de domínio: `mvn test`.

## Arquitetura escolhida

Monolito em camadas, uma API REST Spring Boot e um banco H2. A equipe precisa de uma implementação pequena e de fácil manutenção. Um único processo facilita execução, compartilhamento e demonstração. A separação das responsabilidades evita misturar regras de negócio com HTTP e banco; microsserviços aumentariam a complexidade sem benefício para o escopo.

- `domain`: entidades Pedido, HistoricoAlteracao, enum Situacao e record DadosPedido para entrada e validação. Métodos alterarDetalhes e avancarSituacao protegem o estado sem setters genéricos.
- `repository`: PedidoRepository, interface Spring Data JPA.
- `service`: PedidoService coordena operações e transações, gravando mudanças e histórico juntos.
- `controller`: PedidoController oferece endpoints REST; TratamentoErros traduz erros de domínio em HTTP 400/409.
- `resources/static`: interface de demonstração em HTML, CSS e JavaScript, que chama a API real.
- `docs`: diagrama UML (PNG e fonte DOT).

## Entidades e regras (etapa 2)

Pedido tem uma coleção de históricos (1 para 0..*), com @OneToMany(mappedBy="pedido", cascade=ALL). HistoricoAlteracao aponta para um Pedido por @ManyToOne e chave estrangeira pedido_id. @Entity identifica as classes persistidas, @Id e @GeneratedValue geram identificadores, @Enumerated(STRING) guarda a situação como texto. O diagrama está em [docs/diagrama-uml.png](docs/diagrama-uml.png). A edição é permitida apenas no estado RECEBIDO, conforme proposta ainda sujeita à validação do proprietário. O fluxo é RECEBIDO → EM_PRODUCAO → PRONTO → ENTREGUE. Atrasado = prazo anterior à data de hoje e não entregue. Não há exclusão.

## API (etapa 3)

| Método | Rota | Objetivo |
|---|---|---|
| POST | /pedidos | Cadastrar |
| GET | /pedidos?situacao=RECEBIDO&dataEntrega=2026-12-10 | Listar e filtrar (parâmetros opcionais) |
| GET | /pedidos/{id} | Consultar |
| PATCH | /pedidos/{id} | Editar detalhes (enviar todos os campos de entrada) |
| PATCH | /pedidos/{id}/situacao | Avançar situação |
| GET | /pedidos/{id}/historico | Consultar histórico |

Exemplo de corpo JSON para cadastro e edição:
```json
{"cliente":"Ana Silva","contato":"83999999999","produto":"Caneca","quantidade":2,"personalizacao":"Nome em azul","dataEntrega":"2026-12-10"}
```
Para avançar: `{"situacao":"EM_PRODUCAO"}`. Respostas: 201 cadastro, 200 consulta/edição, 400 entrada inválida, 404 inexistente, 409 operação não permitida.

## Planejamento e divisão sugerida (ajustar à equipe real)

Prioridade: cadastro → consulta → edição → situação → histórico. Cadastro precede as demais operações; edição e avanço dependem de consulta; histórico depende de alteração. Cada integrante deve assumir e implementar sua parte efetivamente.

| Responsabilidade | Branch sugerida |
|---|---|
| Cadastro e validações | feature/cadastro-encomendas |
| Listagem e consulta | feature/consulta-pedidos |
| Edição de detalhes | feature/edicao-pedidos |
| Avanço de situação | feature/atualizacao-situacao |
| Consulta do histórico | feature/historico-alteracoes |

No GitHub, criar repositório, convidar integrantes em Settings > Collaborators, publicar a base, e combinar a distribuição. Cada integrante deve partir da main atualizada, criar sua branch, desenvolver de verdade, fazer commits, push e abrir Pull Request. Não simular autoria ou commits. Ver ROTEIRO.md para comandos. Se o projeto já estiver publicado, preserve seu histórico e não sobrescreva a main.

## Demonstração

Cadastrar uma caneca com quantidade 2, editar a cor enquanto recebido, abrir histórico, iniciar produção, mostrar que edição não é oferecida e que a API rejeita edição, avançar até entregue, filtrar por situação e data. Os cartões são calculados a partir da API; não há dados fictícios automáticos.

## Limites da versão

Uso acadêmico local, sem autenticação ou controle de concorrência avançado. Filtros simples em memória sobre dados consultados do banco, adequados ao volume pequeno. Para produção real, seria necessário controle de acesso, paginação, concorrência, backups e revisão das regras com o proprietário.
