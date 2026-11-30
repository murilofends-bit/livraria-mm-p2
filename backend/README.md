# Livraria M&M — Backend (API)

API RESTful da **Livraria M&M**, feita em **Spring Boot 3 + Spring Data JPA + MySQL**.
Guarda livros, clientes e pedidos e **controla o estoque**.

## Como rodar

Precisa de **Java 17+**, **Maven** e **MySQL** rodando.

1. Confira usuário e senha do MySQL em `src/main/resources/application.properties`
   (está `root` / `root123`). O banco `livraria_mm` é criado sozinho.
2. Nesta pasta (a que tem o `pom.xml`):

```bash
mvn spring-boot:run
```

A API sobe em **http://localhost:8081**. Na primeira vez ela cadastra os 10 livros (códigos 1 a 10,
os mesmos das capas do front) e o cliente de teste **teste@livraria.com / Teste@123**.

Para zerar tudo: `DROP DATABASE livraria_mm;` e suba a API de novo.

## Rotas

| Método | Rota | O que faz |
|---|---|---|
| GET | `/api/produto` | Lista os livros |
| GET | `/api/produto/{codigo}` | Um livro (código 0 se não existe) |
| POST | `/api/produto` | Cadastra livro |
| PUT | `/api/produto` | Altera livro |
| DELETE | `/api/produto/{codigo}` | Exclui livro |
| GET | `/api/cliente/{codigo}` | Um cliente (código 0 se não existe) |
| POST | `/api/cliente` | Cadastra cliente (código 0 se o e-mail já existe) |
| PUT | `/api/cliente` | Altera cliente |
| DELETE | `/api/cliente/{codigo}` | Exclui cliente |
| POST | `/api/cliente/login` | `{email, senha}` → cliente, ou código 0 se inválido |
| PATCH | `/api/cliente/resetarSenha` | `{email}` → gera senha temporária e devolve na mensagem |
| PATCH | `/api/cliente/alterarSenha` | `{email, cpf: senhaAtual, senha: novaSenha}` |
| GET | `/api/pedido/{codigo}` | Um pedido com os itens |
| POST | `/api/pedido` | Finaliza a compra (veja abaixo) |
| PUT | `/api/pedido` | Altera entrega e observações |
| DELETE | `/api/pedido/{codigo}` | Exclui o pedido e devolve os livros ao estoque |

As rotas seguem o padrão do projeto base da disciplina.

## Estoque

No `POST /api/pedido` a API, numa única transação:

1. confere cada item: o livro existe e tem estoque suficiente;
2. baixa o estoque;
3. grava o pedido com o **preço do banco** (o promocional, se houver), não o que veio do navegador.

Se algum item falhar, nada é gravado e a resposta é **409** com o motivo, que o front mostra na tela.

As senhas são salvas criptografadas (BCrypt) e nunca voltam no JSON.

## Estrutura

```
src/main/java/br/com/livrariamm/
├── LivrariaMmApplication.java
├── config/       CORS (libera localhost:4200), BCrypt e carga inicial dos livros
├── controller/   ProdutoController, ClienteController, PedidoController
├── model/        Produto, Cliente, Pedido, ItemPedido (@Entity)
└── repository/   interfaces JpaRepository
```
