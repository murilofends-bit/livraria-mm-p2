# Livraria M&M (P2 - Programação Web)

Livraria virtual com 10 livros best-sellers. Front-end em Angular e Bootstrap (P1), agora ligado a uma
API RESTful com banco de dados (P2): backend em Spring Boot + MySQL, na pasta `backend/`.

## Como rodar

1. Suba o backend primeiro (veja `backend/README.md`). Ele fica em http://localhost:8081.
2. Depois, nesta pasta:

```
npm install
ng serve
```

Abra http://localhost:4200. É preciso de internet, porque o Bootstrap é carregado pelo CDN no `index.html`.

Cliente de teste já cadastrado: **teste@livraria.com** / **Teste@123**.

## P2: o que fala com a API

Seguindo o projeto modelo da disciplina, as chamadas à API ficam em **services** (`src/app/model`),
com `HttpClient`, e as telas usam os services com `subscribe`:

| Service | Endereço | Métodos |
|---|---|---|
| `produto.service.ts` | `http://localhost:8081/api/produto` | `listarTodos`, `carregar`, `gravar`, `alterar`, `remover` |
| `cliente.service.ts` | `http://localhost:8081/api/cliente` | `carregar`, `gravar`, `alterar`, `remover`, `resetarSenha`, `alterarSenha` |
| `pedido.service.ts` | `http://localhost:8081/api/pedido` | `carregar`, `gravar`, `alterar`, `remover` |
| `auth.service.ts` | `http://localhost:8081/api/cliente/login` | `entrar`, `usuario`, `sair` |

O que cada tela usa:

| Tela | Rota da API | O que faz |
|---|---|---|
| vitrine | `GET /api/produto` | Carrega os livros do banco |
| resultado-busca | `GET /api/produto` | Carrega os livros e filtra pelo título ou autor |
| detalhe | `GET /api/produto/{codigo}` | Mostra o livro com o estoque atualizado |
| login | `POST /api/cliente/login` | Confere e-mail e senha; o cliente fica no localStorage "cliente" |
| cadastro | `POST /api/cliente` | Grava o cliente (avisa se o e-mail já existe) |
| reenvio | `PATCH /api/cliente/resetarSenha` | Gera uma senha temporária e mostra na tela |
| pedido | `POST /api/pedido` | Grava o pedido; a API confere e **baixa o estoque** |

- Para finalizar o pedido é preciso estar logado (se não estiver, vai para o login e depois volta).
- Se faltar estoque, a API recusa o pedido e a tela mostra o motivo (ex.: "Estoque insuficiente: 1984. Disponível: 2.").
- Depois do login, o menu mostra "Olá, nome" e o botão Sair.
- O Angular deste projeto roda sem zone.js, por isso depois de cada resposta da API chamamos
  `this.cdr.markForCheck()` para a tela atualizar.

## Páginas (componentes)

| Rota | Componente | O que faz |
|---|---|---|
| `/` e `/vitrine` | vitrine | Livros em 2 colunas; clicar na capa abre o detalhe e o botão Comprar vai para a cesta |
| `/detalhe` | detalhe | Capa, título, autor, descrição, ficha técnica e botão Comprar (localStorage "produto") |
| `/cesta` | cesta | Tabela com item, quantidade e valor, total, e os botões Limpar cesta e Finalizar (localStorage "cesta") |
| `/resultado-busca` | resultado-busca | "Pesquisa por: ..." com os livros encontrados (pelo título ou pelo autor) |
| `/login` | login | "Já tenho cadastro" (e-mail, senha, Entrar e Esqueci minha senha) e "Ainda não tenho cadastro" (Clique aqui) |
| `/cadastro` | cadastro | Nome, e-mail, senha e confirmação, CPF e telefone, com validação |
| `/reenvio` | reenvio | Reenvio de senha com validação |
| `/pedido` | pedido | Resumo do pedido e formulário de entrega e pagamento com validação |

## Onde está cada atividade

- **CSS geral** (seletor por tag, por id e por apelido/classe, cascata e media queries): `src/styles.css`
- **Cadastro de clientes e detalhe de produtos**: `src/app/cadastro` e `src/app/detalhe`
- **Cesta com localStorage**: `adicionarCesta()` em `vitrine.ts` e `detalhe.ts` (se o produto já existe, ADICIONA +1) e o componente `cesta` (mostra os detalhes, a quantidade, o valor total e a soma da cesta)

## Topo (em todas as páginas, seguindo o mockup)

Logo, barra de busca com o botão "ok", ícone do usuário (que leva ao login/cadastro) e o menu.

A busca é a única parte que usa algo fora das aulas, marcado com "NOVO" no código:
- `#txtBusca` para ler o texto digitado (`barrabusca.html`)
- `filter`, `includes` e `toLowerCase` para filtrar os livros (`resultado-busca.ts`)

## Cadastro, login e pedido

Os formulários usam `(submit)`, que só acontece quando a validação do HTML5 passa. Aí a tela chama a API:
- `$event.preventDefault()` impede o navegador de recarregar a página enquanto espera a resposta
- os campos são lidos com `#txtCampo` (como na barra de busca)
- `[class.was-validated]="validado"`: os campos só ficam vermelhos ou verdes depois de clicar no botão (NOVO)

## Validação dos formulários

HTML5 (`required`, `type="email"` e `pattern`) com as classes do Bootstrap `was-validated` e `invalid-feedback`:
- Telefone: `99999-9999`
- CPF: `000.000.000-00`
- CEP: `99999-999`
- Senha: obrigatória (tipo password)

## Design responsivo

Media queries no `styles.css`:
- Até 768px: capas ocupando o card inteiro e o detalhe em uma coluna
- Até 420px: 1 livro por linha

## Imagens

As capas ficam em `public/1.jpg` a `public/10.jpg`. O número de cada arquivo é o código do livro no banco
(o backend cadastra os 10 livros na ordem, com os códigos 1 a 10).
