package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class EcommerceResourceTest {

    private String tokenAdmin;

    @BeforeEach
    void prepararCenario() {
        tokenAdmin = TesteUtil.tokenAdmin();
    }

    // ---------------- vitrine (novos DTOs) ----------------

    @Test
    void vitrineEPublicaENaoExpoeDadosAdministrativos() {
        given().when().get("/loja/produtos")
                .then().statusCode(200)
                .body("ativo", everyItem(equalTo(null)))
                .body("[0]", not(hasKey("estoque")))
                .body("[0]", not(hasKey("version")))
                .body("[0]", hasKey("disponivel"))
                .body("nome", not(hasItem("Whey Edicao Limitada 900g")));
    }

    @Test
    void vitrineFiltraPorTipoDeProteina() {
        given().queryParam("tipo", 4)
                .when().get("/loja/produtos")
                .then().statusCode(200)
                .body("tipoProteina", everyItem(equalTo("Caseina")));
    }

    @Test
    void detalheDoProdutoTrazInformacaoNutricional() {
        given().when().get("/loja/produtos/{id}", 1)
                .then().statusCode(200)
                .body("proteinaPorDose", equalTo(21.0f))
                .body("quantidadeDoses", equalTo(30))
                .body("$", not(hasKey("estoque")));
    }

    @Test
    void produtoInativoNaoApareceNoDetalheDaLoja() {
        given().when().get("/loja/produtos/{id}", 9)
                .then().statusCode(404);
    }

    // ---------------- lista de desejos ----------------

    @Test
    void clienteGerenciaAPropriaListaDeDesejos() {
        String token = TesteUtil.novoClienteComToken();

        given().header("Authorization", "Bearer " + token)
                .when().post("/lista-desejos/{id}", 3)
                .then().statusCode(200)
                .body("$", hasSize(1));

        given().header("Authorization", "Bearer " + token)
                .when().get("/lista-desejos")
                .then().statusCode(200)
                .body("id", hasItem(3));

        given().header("Authorization", "Bearer " + token)
                .when().delete("/lista-desejos/{id}", 3)
                .then().statusCode(204);

        given().header("Authorization", "Bearer " + token)
                .when().get("/lista-desejos")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void listaDeDesejosExigeAutenticacaoDeCliente() {
        given().when().get("/lista-desejos").then().statusCode(401);
        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().get("/lista-desejos").then().statusCode(403);
    }

    // ---------------- enderecos ----------------

    @Test
    void clienteVeSomenteOsPropriosEnderecos() {
        String tokenA = TesteUtil.novoClienteComToken();
        String tokenB = TesteUtil.novoClienteComToken();
        long enderecoA = TesteUtil.primeiroEndereco(tokenA);

        given().header("Authorization", "Bearer " + tokenA)
                .when().get("/enderecos/me")
                .then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].municipio", equalTo("Palmas"));

        // B tenta remover o endereco de A
        given().header("Authorization", "Bearer " + tokenB)
                .when().delete("/enderecos/me/{id}", enderecoA)
                .then().statusCode(404);
    }

    // ---------------- compra e historico ----------------

    @Test
    void compraCalculaTotalBaixaEstoqueEApareceNoHistorico() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "100.00", 10);
        String token = TesteUtil.novoClienteComToken();
        long enderecoId = TesteUtil.primeiroEndereco(token);

        long pedidoId = criarPedido(token, produtoId, 3, enderecoId);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().get("/produtos/{id}", produtoId)
                .then().statusCode(200)
                .body("estoque", equalTo(7));

        given().header("Authorization", "Bearer " + token)
                .when().get("/pedidos/me")
                .then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].id", equalTo((int) pedidoId))
                .body("[0].valorTotal", equalTo(300.0f))
                .body("[0].enderecoEntrega.municipio", equalTo("Palmas"));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().post("/pedidos/{id}/pagamentos/aprovar", pedidoId)
                .then().statusCode(200)
                .body("status", equalTo("PAGO"))
                .body("pagamento.status", equalTo("APROVADO"));
    }

    @Test
    void cancelamentoDevolveOEstoque() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "50.00", 5);
        String token = TesteUtil.novoClienteComToken();
        long pedidoId = criarPedido(token, produtoId, 5, TesteUtil.primeiroEndereco(token));

        given().header("Authorization", "Bearer " + token)
                .when().post("/pedidos/{id}/cancelar", pedidoId)
                .then().statusCode(200)
                .body("status", equalTo("CANCELADO"));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().get("/produtos/{id}", produtoId)
                .then().body("estoque", equalTo(5));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().post("/pedidos/{id}/pagamentos/aprovar", pedidoId)
                .then().statusCode(409);
    }

    @Test
    void compraComEstoqueInsuficienteRetorna409() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "50.00", 1);
        String token = TesteUtil.novoClienteComToken();

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body(corpoPedido(produtoId, 2, TesteUtil.primeiroEndereco(token)))
                .when().post("/pedidos")
                .then().statusCode(409);
    }

    @Test
    void clienteNaoUsaEnderecoNemVePedidoDeOutroCliente() {
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "80.00", 10);
        String tokenA = TesteUtil.novoClienteComToken();
        String tokenB = TesteUtil.novoClienteComToken();
        long enderecoA = TesteUtil.primeiroEndereco(tokenA);

        // B tenta comprar entregando no endereco de A
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenB)
                .body(corpoPedido(produtoId, 1, enderecoA))
                .when().post("/pedidos")
                .then().statusCode(404);

        long pedidoA = criarPedido(tokenA, produtoId, 1, enderecoA);
        given().header("Authorization", "Bearer " + tokenB)
                .when().get("/pedidos/{id}", pedidoA)
                .then().statusCode(404);

        // cliente nao aprova pagamento
        given().header("Authorization", "Bearer " + tokenA)
                .when().post("/pedidos/{id}/pagamentos/aprovar", pedidoA)
                .then().statusCode(403);
    }

    private long criarPedido(String token, long produtoId, int quantidade, long enderecoId) {
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body(corpoPedido(produtoId, quantidade, enderecoId))
                .when().post("/pedidos")
                .then().statusCode(201)
                .body("status", equalTo("ABERTO"))
                .body("pagamento.status", equalTo("PENDENTE"))
                .extract().path("id");
        return id.longValue();
    }

    private String corpoPedido(long produtoId, int quantidade, long enderecoId) {
        return """
                {
                  "itens": [{"produtoId": %d, "quantidade": %d}],
                  "formaPagamento": "PIX",
                  "enderecoId": %d
                }
                """.formatted(produtoId, quantidade, enderecoId);
    }
}
