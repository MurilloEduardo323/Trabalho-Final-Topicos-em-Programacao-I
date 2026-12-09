package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import io.restassured.http.ContentType;

/**
 * Metodos auxiliares para montar cenarios nos testes.
 */
final class TesteUtil {

    static final String SENHA_PADRAO = "senha123";

    private TesteUtil() {
    }

    static String cpfAleatorio() {
        StringBuilder cpf = new StringBuilder();
        for (int i = 0; i < 11; i++) {
            cpf.append(ThreadLocalRandom.current().nextInt(10));
        }
        return cpf.toString();
    }

    static String sufixo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    static String login(String login, String senha) {
        return given()
                .contentType(ContentType.JSON)
                .body("""
                        {"login": "%s", "senha": "%s"}
                        """.formatted(login, senha))
                .when().post("/auth/login")
                .then().statusCode(200)
                .extract().path("token");
    }

    static String tokenAdmin() {
        return login("admin", SENHA_PADRAO);
    }

    /**
     * Cria um cliente pelo cadastro completo (com um endereco em Palmas) e devolve o login.
     */
    static String cadastrarClienteCompleto(String login, String email) {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "nome": "Cliente Teste",
                          "cpf": "%s",
                          "email": "%s",
                          "login": "%s",
                          "senha": "%s",
                          "telefone": "63999990000",
                          "dataNascimento": "2000-01-15",
                          "enderecos": [
                            {
                              "logradouro": "Quadra 103 Norte",
                              "numero": "12",
                              "bairro": "Plano Diretor Norte",
                              "cep": "77001000",
                              "idMunicipio": 1,
                              "idClassificacao": 1
                            }
                          ]
                        }
                        """.formatted(cpfAleatorio(), email, login, SENHA_PADRAO))
                .when().post("/cadastro/completo")
                .then().statusCode(201);
        return login;
    }

    static String novoClienteComToken() {
        String s = sufixo();
        String login = cadastrarClienteCompleto("cli-" + s, "cli-" + s + "@teste.example");
        return login(login, SENHA_PADRAO);
    }

    static long primeiroEndereco(String token) {
        return given()
                .header("Authorization", "Bearer " + token)
                .when().get("/enderecos/me")
                .then().statusCode(200)
                .extract().jsonPath().getLong("[0].id");
    }

    /**
     * Cria um produto novo (ativo) para o teste nao depender do estoque dos dados iniciais.
     */
    static long criarProduto(String tokenAdmin, String preco, int estoque) {
        Integer id = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {
                          "nome": "Whey Teste %s",
                          "descricao": "Produto de teste",
                          "preco": %s,
                          "estoque": %d,
                          "pesoGramas": 900,
                          "sabor": "Chocolate",
                          "doseGramas": 30,
                          "proteinaPorDose": 21.0,
                          "idTipoProteina": 1,
                          "idMarca": 1
                        }
                        """.formatted(sufixo(), preco, estoque))
                .when().post("/produtos")
                .then().statusCode(201)
                .extract().path("id");
        return id.longValue();
    }
}
