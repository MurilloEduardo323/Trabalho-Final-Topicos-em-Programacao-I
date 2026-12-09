# Loja de Suplementos Proteicos — Web Service REST

Trabalho final de **Tópicos em Programação I** (UNITINS): back-end de um e-commerce
de suplementos proteicos (whey, caseína, albumina, proteína vegetal...) feito com
**Quarkus**, **Hibernate ORM com Panache**, **PostgreSQL**, **JWT (RS256)** e **bcrypt**.

## Como executar

Pré-requisitos: JDK 25, Maven e PostgreSQL rodando em `localhost:5432` com o usuário
`topicos1` / senha `123456` e o banco `topicos1db` (mesma configuração da disciplina).

O projeto usa o **schema `suplementos`** dentro do `topicos1db` (e `suplementos_test` nos
testes), criado automaticamente pelo Hibernate. Assim o `drop-and-create` não apaga as
tabelas de outros projetos.

```shell
# 1. gerar o par de chaves do JWT (somente na primeira vez, na raiz do projeto)
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out jwt-private.pem
openssl pkey -in jwt-private.pem -pubout -out jwt-public.pem
cp jwt-public.pem src/main/resources/jwt-public.pem

# 2. subir em modo dev  (no Windows: mvnw.cmd quarkus:dev)
./mvnw quarkus:dev

# 3. rodar os testes      (no Windows: mvnw.cmd test)
./mvnw test
```

> Se a porta 8080 estiver ocupada: `./mvnw quarkus:dev -Dquarkus.http.port=8085`.

A raiz `http://localhost:8080/` redireciona para o **Swagger UI** (`/swagger-ui`). Use o
botão **Authorize** e cole o token retornado por `POST /auth/login`.

### Usuários de exemplo (`import.sql`) — senha `senha123`

| Login | Perfil |
| --- | --- |
| `admin` | ADM |
| `funcionario` | FUNCIONARIO |
| `cliente` | CLIENTE (Ana, com 2 endereços e lista de desejos) |
| `bruno` | CLIENTE |

## Modelo

- **Herança:** todas as entidades estendem `DefaultEntity` (`@MappedSuperclass` com `id`,
  datas e `@Version` para controle de concorrência).
- **Composição:** `Pessoa` → `Endereco` (cascade + orphanRemoval) e `Pedido` → `ItemPedido`.
- **Agregação:** `Produto` → `Marca` (a marca existe independente do produto).
- **Objeto embutido:** `Pedido` guarda uma cópia do endereço (`@Embedded EnderecoEntrega`),
  então o histórico não muda se o cliente editar ou excluir o endereço depois.
- **Enums com converter JPA:** `TipoProteina`, `Perfil`, `Regiao`, `Classificacao`.
  Também `StatusPedido`, `StatusPagamento` e `FormaPagamento`.
- **Relacionamentos:** `@OneToOne` (Cliente/Funcionario ↔ Pessoa), `@ManyToOne`,
  `@OneToMany` e `@ManyToMany` (lista de desejos: `Cliente` ↔ `Produto`).

Diagrama: `src/main/resources/docs/modelo.plantuml`.

## Checklist do trabalho → endpoints

| Item | Endpoint(s) | Acesso |
| --- | --- | --- |
| **5 CRUDs** | `/produtos`, `/marcas`, `/clientes`, `/funcionarios`, `/estados`, `/municipios` | ADM / FUNCIONARIO (consultas de marcas e municípios são públicas) |
| **Busca de produtos (novo DTO)** | `GET /loja/produtos?nome=&tipo=&marca=&sabor=` → `ProdutoLojaResponseDTO` | público |
| **Produto por ID (novo DTO)** | `GET /loja/produtos/{id}` → `ProdutoDetalheLojaResponseDTO` | público |
| **Lista de desejos (JWT)** | `GET /lista-desejos`, `POST` e `DELETE /lista-desejos/{produtoId}` | CLIENTE |
| **Login ADM e cliente** | `POST /auth/login` (perfis vão no claim `groups` do token) | público |
| **Endereços do cliente (JWT)** | `GET`, `POST /enderecos/me`, `PUT` e `DELETE /enderecos/me/{id}` | CLIENTE |
| **Compra (JWT)** | `POST /pedidos` | CLIENTE |
| **Histórico de compras (JWT)** | `GET /pedidos/me`, `GET /pedidos/{id}` | CLIENTE |
| **Edição de dados (JWT)** | `GET` e `PUT /auth/me` | autenticado |
| **Alteração de senha (JWT)** | `PUT /auth/alterar-senha` | autenticado |
| **Esqueci minha senha** | `POST /auth/esqueci-senha` → código por e-mail; `POST /auth/redefinir-senha` | público |
| **Cadastro simples / completo** | `POST /cadastro/simples`, `POST /cadastro/completo` | público |
| **Logs na camada Resource** | todos os `*Resource` (veja abaixo) | — |

Gestão da loja (ADM / FUNCIONARIO): `GET /pedidos?status=`, `POST /pedidos/{id}/pagamentos/aprovar`
e `POST /pedidos/{id}/pagamentos/recusar`. O dono do pedido também pode cancelar um pedido aberto
em `POST /pedidos/{id}/cancelar`.

### Regras importantes

- **JWT:** os endpoints do cliente **não recebem id de usuário na URL**. O usuário vem do
  `sub` do token (`UsuarioAutenticadoService`), então cada cliente só enxerga os próprios
  endereços, pedidos e lista de desejos. Recurso de outro cliente responde **404**.
- **DTOs do e-commerce:** a vitrine não expõe `estoque`, `version` nem dados administrativos.
  O detalhe informa só `disponivel` e `ultimasUnidades`. Produtos inativos não aparecem.
- **Compra:** o preço vem do servidor, o estoque é reservado na criação do pedido e devolvido
  no cancelamento ou na recusa do pagamento. O endereço de entrega precisa ser do comprador.
  O `@Version` do produto evita vender a mesma unidade duas vezes: em compras simultâneas
  da última unidade, só uma recebe 201 e as outras recebem 409 (há teste com 8 compradores simultâneos).
- **Integridade:** CPF e e-mail são únicos. Marca com produtos, estado com municípios, município
  com endereços e produto já vendido não podem ser excluídos (409). Produto vendido deve ser
  inativado (`PATCH /produtos/{id}/ativo`). Os limites de preço e proteína seguem as colunas do banco.
- **Recuperação de senha:** é gerado um código aleatório e o banco guarda **apenas o hash SHA-256**,
  com validade de 30 minutos e uso único. A resposta é a mesma para e-mail cadastrado ou não,
  para não revelar quais e-mails existem. Em dev o e-mail é simulado (*mock mailer*) e aparece
  no console, mas um filtro de log (`EmailSimuladoLogFilter`) impede que ele seja gravado no arquivo
  `logs/suplementos.log`. Em produção basta configurar o SMTP no `application.properties`.

### Logs

Cada Resource tem um `org.jboss.logging.Logger`:

- `INFO`: operações (listagens, criação, compra, login com sucesso), registrando só ids.
- `DEBUG`: detalhes (filtros da vitrine, quantidade de endereços, versão no update).
- `WARN`: falhas de segurança ou regra (login inválido, senha atual errada, código de recuperação inválido, pagamento recusado).
- `ERROR`: falha inesperada ao processar a recuperação de senha.

Os *exception mappers* também registram em `WARN` cada erro devolvido ao cliente (400, 404, 409),
com o status, a rota e a mensagem. Em erros de validação vão só os **nomes** dos campos, nunca os
valores. Em JSON malformado a mensagem do Jackson, que traria trechos do corpo enviado (por exemplo
uma senha), não vai nem para o log nem para a resposta.

**Nunca são registrados** senha, token JWT, código de recuperação, CPF ou e-mail. Textos digitados
pelo usuário (login, termos de busca) passam por `LogUtil.limpar`, que remove quebras de linha
(evita forjar linhas falsas no log) e limita o tamanho. O
`quarkus.hibernate-orm.log.bind-parameters` fica desligado para os valores do SQL também não
irem para o log. Os logs saem no console e em `logs/suplementos.log`.

## Roteiro sugerido para o vídeo (até 20 min, com webcam)

1. Modelo e arquitetura (resource → service → repository, DTOs, exceções ProblemDetail): 2 min.
2. CRUDs com o token do `admin`, incluindo um erro de validação (400) e um conflito (409): 4 min.
3. Vitrine pública: busca com filtros e detalhe. Mostrar que o DTO não traz estoque: 2 min.
4. Cadastro simples e completo, e login do cliente: 2 min.
5. Com o token do cliente: endereços, lista de desejos, compra e histórico. Tentar um recurso de outro cliente (404) e uma rota de ADM (403): 4 min.
6. Aprovação do pagamento pelo `funcionario`. Cancelamento devolvendo o estoque: 1 min.
7. Edição de dados, alteração de senha, esqueci senha (código no console) e redefinição: 3 min.
8. Logs no console e no arquivo, mostrando que não aparecem dados sensíveis: 1 min.
9. `./mvnw test` (51 testes): 1 min.
