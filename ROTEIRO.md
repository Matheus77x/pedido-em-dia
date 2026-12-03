# Roteiro de apresentação

1. Problema: encomendas espalhadas, dificuldade de saber o que foi combinado e risco de retrabalho.
2. Solução: sistema interno de cadastro manual e acompanhamento da produção. Sem integração externa.
3. Modelagem: duas entidades, Pedido e HistoricoAlteracao. Um pedido pode ter várias alterações, cada alteração pertence a um pedido. Enum limita a situação.
4. Arquitetura: Controller recebe requisições, Service coordena, Domain aplica regras e Repository salva com JPA no H2.
5. Funcionalidades: cadastro, consulta, filtros, edição, atualização da situação e histórico. Mostrar a aplicação em localhost:8080.
6. GitHub: mostrar README, UML e branches reais de cada integrante.

## Demonstração prática

- Cadastre Ana Silva, contato 83999999999, 2 canecas, personalização azul, prazo futuro.
- Clique Editar e mude a personalização para verde. Abra Ver para conferir o histórico.
- Clique Em produção. A edição desaparece. Avance para Pronto e Entregue.
- Filtre por Entregue e pelo prazo. Mostre os cartões atualizados.
- Mostre Pedido.java: alterarDetalhes e avancarSituacao. Mostre as anotações JPA.
- Mostre PedidoController.java: as rotas REST. PedidoService.java: @Transactional. PedidoRepository.java: JpaRepository.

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
Por que não tem DELETE? A documentação prevê preservar os pedidos para consulta.
Por que não tem setters? As mudanças devem respeitar regras de negócio e registrar histórico.
Por que @Transactional? Para que alteração e histórico sejam gravados na mesma transação.
