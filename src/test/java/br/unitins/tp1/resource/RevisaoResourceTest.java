package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Casos de borda encontrados na revisao: erros de banco viravam 500,
 * fluxos sem cobertura e regras de seguranca.
 */
@QuarkusTest
class RevisaoResourceTest {

    private String tokenAdmin;

    @BeforeEach
    void prepararCenario() {
        tokenAdmin = TesteUtil.tokenAdmin();
    }

    @Test
    void municipioComEnderecosNaoPodeSerExcluido() {
        // Palmas (id 1) possui enderecos de clientes
        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/municipios/{id}", 1)
                .then().statusCode(409);
    }

    @Test
    void precoComMaisDeDuasCasasDecimaisRetorna400() {
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Preco Invalido", "preco": 123456789.999, "estoque": 1, "pesoGramas": 900,
                         "doseGramas": 30, "proteinaPorDose": 21.0, "idTipoProteina": 1, "idMarca": 1}
                        """)
                .when().post("/produtos")
                .then().statusCode(400);
    }

    @Test
    void proteinaPorDoseForaDoLimiteRetorna400() {
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Dose Invalida", "preco": 10.00, "estoque": 1, "pesoGramas": 900,
                         "doseGramas": 30, "proteinaPorDose": 123456.78, "idTipoProteina": 1, "idMarca": 1}
                        """)
                .when().post("/produtos")
                .then().statusCode(400);
    }

    @Test
    void funcionarioNaoPodeUsarCpfDeOutraPessoa() {
        String matricula = "F" + TesteUtil.sufixo();
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Func Cpf", "cpf": "%s", "email": "fcpf-%s@teste.example",
                         "matricula": "%s", "cargo": "Vendedor"}
                        """.formatted(TesteUtil.cpfAleatorio(), TesteUtil.sufixo(), matricula))
                .when().post("/funcionarios")
                .then().statusCode(201)
                .extract().path("id");

        // 11111111111 e o CPF do administrador
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Func Cpf", "cpf": "11111111111", "email": "fcpf2-%s@teste.example",
                         "matricula": "%s", "cargo": "Vendedor"}
                        """.formatted(TesteUtil.sufixo(), matricula))
                .when().put("/funcionarios/{id}", id)
                .then().statusCode(409);
    }

    @Test
    void clienteNaoPodeSerCadastradoComEmailJaUsado() {
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Email Repetido", "cpf": "%s", "email": "ana.cliente@email.example"}
                        """.formatted(TesteUtil.cpfAleatorio()))
                .when().post("/clientes")
                .then().statusCode(409);
    }

    @Test
    void clienteComListaDeDesejosPodeSerExcluido() {
        String s = TesteUtil.sufixo();
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Cliente Lista", "cpf": "%s", "email": "lista-%s@teste.example"}
                        """.formatted(TesteUtil.cpfAleatorio(), s))
                .when().post("/clientes")
                .then().statusCode(201)
                .extract().path("id");

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/clientes/{id}", id)
                .then().statusCode(204);
    }

    @Test
    void produtoNaListaDeDesejosPodeSerExcluido() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "10.00", 5);
        String token = TesteUtil.novoClienteComToken();
        given().header("Authorization", "Bearer " + token)
                .when().post("/lista-desejos/{id}", produtoId)
                .then().statusCode(200);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/produtos/{id}", produtoId)
                .then().statusCode(204);

        given().header("Authorization", "Bearer " + token)
                .when().get("/lista-desejos")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void produtoJaVendidoNaoPodeSerExcluido() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "10.00", 5);
        String token = TesteUtil.novoClienteComToken();
        criarPedido(token, produtoId, 1, TesteUtil.primeiroEndereco(token));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/produtos/{id}", produtoId)
                .then().statusCode(409);
    }

    @Test
    void recusaDoPagamentoCancelaPedidoEDevolveEstoque() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "40.00", 4);
        String token = TesteUtil.novoClienteComToken();
        long pedidoId = criarPedido(token, produtoId, 4, TesteUtil.primeiroEndereco(token));

        String tokenFuncionario = TesteUtil.login("funcionario", TesteUtil.SENHA_PADRAO);
        given().header("Authorization", "Bearer " + tokenFuncionario)
                .when().post("/pedidos/{id}/pagamentos/recusar", pedidoId)
                .then().statusCode(200)
                .body("status", equalTo("CANCELADO"))
                .body("pagamento.status", equalTo("RECUSADO"));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().get("/produtos/{id}", produtoId)
                .then().body("estoque", equalTo(4));
    }

    @Test
    void pedidoComProdutoRepetidoRetorna400() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "10.00", 5);
        String token = TesteUtil.novoClienteComToken();
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"itens": [{"produtoId": %d, "quantidade": 1}, {"produtoId": %d, "quantidade": 1}],
                         "formaPagamento": "PIX", "enderecoId": %d}
                        """.formatted(produtoId, produtoId, TesteUtil.primeiroEndereco(token)))
                .when().post("/pedidos")
                .then().statusCode(400);
    }

    @Test
    void administradorNaoFazCompra() {
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("{\"itens\": [{\"produtoId\": 1, \"quantidade\": 1}], \"formaPagamento\": \"PIX\", \"enderecoId\": 1}")
                .when().post("/pedidos")
                .then().statusCode(403);
    }

    @Test
    void clienteAdicionaEditaERemoveEndereco() {
        String token = TesteUtil.novoClienteComToken();
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"logradouro": "Rua Nova", "numero": "1", "bairro": "Centro", "cep": "74000000",
                         "idMunicipio": 5, "idClassificacao": 2}
                        """)
                .when().post("/enderecos/me")
                .then().statusCode(201)
                .body("uf", equalTo("GO"))
                .extract().path("id");

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"logradouro": "Rua Editada", "numero": "2", "bairro": "Centro", "cep": "74000000",
                         "idMunicipio": 5}
                        """)
                .when().put("/enderecos/me/{id}", id)
                .then().statusCode(200)
                .body("logradouro", equalTo("Rua Editada"));

        given().header("Authorization", "Bearer " + token)
                .when().delete("/enderecos/me/{id}", id)
                .then().statusCode(204);

        given().header("Authorization", "Bearer " + token)
                .when().get("/enderecos/me")
                .then().body("$", hasSize(1));
    }

    @Test
    void enderecoUsadoEmPedidoPodeSerRemovidoSemAlterarHistorico() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "10.00", 5);
        String token = TesteUtil.novoClienteComToken();
        long enderecoId = TesteUtil.primeiroEndereco(token);
        long pedidoId = criarPedido(token, produtoId, 1, enderecoId);

        given().header("Authorization", "Bearer " + token)
                .when().delete("/enderecos/me/{id}", enderecoId)
                .then().statusCode(204);

        given().header("Authorization", "Bearer " + token)
                .when().get("/pedidos/{id}", pedidoId)
                .then().statusCode(200)
                .body("enderecoEntrega.logradouro", equalTo("Quadra 103 Norte"));
    }

    @Test
    void listaDeTiposDeProteinaEPublica() {
        given().when().get("/loja/produtos/tipos-proteina")
                .then().statusCode(200)
                .body("$", hasSize(7))
                .body("[0].nome", equalTo("Whey Protein Concentrado"));
    }

    @Test
    void openApiDeclaraEsquemaDeSegurancaJwt() {
        given().queryParam("format", "json")
                .when().get("/q/openapi")
                .then().statusCode(200)
                .body("components.securitySchemes", hasKey("jwt"));
    }

    @Test
    void contaAdministrativaDeFuncionarioExigeCadastroDeFuncionario() {
        // pessoa 3 (Ana) e cliente, nao funcionaria
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"login": "func-%s", "senha": "senha123", "pessoaId": 3, "perfis": ["FUNCIONARIO"]}
                        """.formatted(TesteUtil.sufixo()))
                .when().post("/auth/usuarios")
                .then().statusCode(400);
    }

    @Test
    void tokenInvalidoRetorna401() {
        given().header("Authorization", "Bearer abc.def.ghi")
                .when().get("/auth/me")
                .then().statusCode(401);
    }

    @Test
    void jsonInvalidoRetornaProblemDetailSemEcoarOCorpo() {
        // JSON malformado: a mensagem do Jackson traria o trecho com a senha
        given().contentType(ContentType.JSON)
                .body("{\"login\": \"cliente\", \"senha\": SenhaSemAspas}")
                .when().post("/auth/login")
                .then().statusCode(400)
                .body("type", equalTo("/problems/json-invalido"))
                .body(not(containsString("SenhaSemAspas")));

        // tipo errado no campo
        given().contentType(ContentType.JSON)
                .body("{\"login\": \"cliente\", \"senha\": [\"SenhaEmLista\"]}")
                .when().post("/auth/login")
                .then().statusCode(400)
                .body("type", equalTo("/problems/json-invalido"))
                .body(not(containsString("senha")));
    }

    private long criarPedido(String token, long produtoId, int quantidade, long enderecoId) {
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"itens": [{"produtoId": %d, "quantidade": %d}], "formaPagamento": "PIX", "enderecoId": %d}
                        """.formatted(produtoId, quantidade, enderecoId))
                .when().post("/pedidos")
                .then().statusCode(201)
                .extract().path("id");
        return id.longValue();
    }
}
