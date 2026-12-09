package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes dos CRUDs administrativos.
 */
@QuarkusTest
class CrudResourceTest {

    private String tokenAdmin;

    @BeforeEach
    void prepararCenario() {
        tokenAdmin = TesteUtil.tokenAdmin();
    }

    @Test
    void crudDeMarca() {
        String nome = "Marca " + TesteUtil.sufixo();
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("{\"nome\": \"%s\", \"paisOrigem\": \"Brasil\"}".formatted(nome))
                .when().post("/marcas")
                .then().statusCode(201)
                .body("nome", equalTo(nome))
                .extract().path("id");

        // nome duplicado
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("{\"nome\": \"%s\"}".formatted(nome))
                .when().post("/marcas")
                .then().statusCode(409);

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("{\"nome\": \"%s editada\", \"paisOrigem\": \"Chile\"}".formatted(nome))
                .when().put("/marcas/{id}", id)
                .then().statusCode(204);

        given().when().get("/marcas/{id}", id)
                .then().statusCode(200)
                .body("paisOrigem", equalTo("Chile"));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/marcas/{id}", id)
                .then().statusCode(204);

        given().when().get("/marcas/{id}", id).then().statusCode(404);
    }

    @Test
    void marcaComProdutosNaoPodeSerExcluida() {
        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/marcas/{id}", 1)
                .then().statusCode(409);
    }

    @Test
    void crudDeProdutoComInativacao() {
        long id = TesteUtil.criarProduto(tokenAdmin, "99.90", 3);

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("{\"ativo\": false}")
                .when().patch("/produtos/{id}/ativo", id)
                .then().statusCode(200)
                .body("ativo", equalTo(false));

        // inativo some da loja
        given().when().get("/loja/produtos/{id}", id).then().statusCode(404);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/produtos/{id}", id)
                .then().statusCode(204);
    }

    @Test
    void produtoComTipoInvalidoRetorna400() {
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "X", "preco": 10, "estoque": 1, "pesoGramas": 100, "doseGramas": 10,
                         "proteinaPorDose": 5, "idTipoProteina": 99, "idMarca": 1}
                        """)
                .when().post("/produtos")
                .then().statusCode(400);
    }

    @Test
    void crudDeCliente() {
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Cliente CRUD", "cpf": "%s", "email": "crud-%s@teste.example",
                         "telefone": "63912345678", "dataNascimento": "1995-03-03"}
                        """.formatted(TesteUtil.cpfAleatorio(), TesteUtil.sufixo()))
                .when().post("/clientes")
                .then().statusCode(201)
                .body("nome", equalTo("Cliente CRUD"))
                .extract().path("id");

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().get("/clientes/{id}", id)
                .then().statusCode(200)
                .body("telefone", equalTo("63912345678"));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/clientes/{id}", id)
                .then().statusCode(204);
    }

    @Test
    void crudDeFuncionarioSomenteAdm() {
        String matricula = "F" + TesteUtil.sufixo();
        Integer id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {"nome": "Funcionario CRUD", "cpf": "%s", "email": "func-%s@teste.example",
                         "matricula": "%s", "cargo": "Estoquista", "dataAdmissao": "2025-01-10"}
                        """.formatted(TesteUtil.cpfAleatorio(), TesteUtil.sufixo(), matricula))
                .when().post("/funcionarios")
                .then().statusCode(201)
                .extract().path("id");

        String tokenFuncionario = TesteUtil.login("funcionario", TesteUtil.SENHA_PADRAO);
        given().header("Authorization", "Bearer " + tokenFuncionario)
                .when().get("/funcionarios")
                .then().statusCode(403);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/funcionarios/{id}", id)
                .then().statusCode(204);
    }

    @Test
    void crudDeEstadoEMunicipio() {
        Integer estadoId = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("{\"nome\": \"Estado Teste\", \"sigla\": \"ZZ\", \"idRegiao\": 3}")
                .when().post("/estados")
                .then().statusCode(201)
                .extract().path("id");

        Integer municipioId = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("{\"nome\": \"Cidade Teste\", \"idEstado\": %d}".formatted(estadoId))
                .when().post("/municipios")
                .then().statusCode(201)
                .extract().path("id");

        // estado com municipio nao pode ser excluido
        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/estados/{id}", estadoId)
                .then().statusCode(409);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/municipios/{id}", municipioId)
                .then().statusCode(204);
        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().delete("/estados/{id}", estadoId)
                .then().statusCode(204);
    }
}
