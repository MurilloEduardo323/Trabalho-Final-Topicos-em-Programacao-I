package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.MockMailbox;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class AutenticacaoResourceTest {

    @Inject
    MockMailbox mailbox;

    @BeforeEach
    void limparCaixaDeEmail() {
        mailbox.clear();
    }

    @Test
    void loginDoAdministradorRetornaTokenRS256ComPerfil() {
        String token = given()
                .contentType(ContentType.JSON)
                .body("{\"login\": \"admin\", \"senha\": \"senha123\"}")
                .when().post("/auth/login")
                .then().statusCode(200)
                .body("login", equalTo("admin"))
                .body("perfis.nome", hasItem("Administrador"))
                .extract().path("token");

        String header = new String(Base64.getUrlDecoder().decode(token.split("\\.")[0]), StandardCharsets.UTF_8);
        assertTrue(header.contains("\"alg\":\"RS256\""));
    }

    @Test
    void loginDoClienteRetornaPerfilCliente() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"login\": \"cliente\", \"senha\": \"senha123\"}")
                .when().post("/auth/login")
                .then().statusCode(200)
                .body("perfis.nome", hasItem("Cliente"));
    }

    @Test
    void loginComSenhaErradaRetorna400() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"login\": \"admin\", \"senha\": \"errada\"}")
                .when().post("/auth/login")
                .then().statusCode(400);
    }

    @Test
    void endpointAdministrativoExigeTokenEPerfil() {
        given().when().get("/produtos").then().statusCode(401);

        String tokenCliente = TesteUtil.novoClienteComToken();
        given().header("Authorization", "Bearer " + tokenCliente)
                .when().get("/produtos")
                .then().statusCode(403);
    }

    @Test
    void cadastroSimplesPermiteLoginEConsultaDosDados() {
        String s = TesteUtil.sufixo();
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"nome": "Joao Simples", "cpf": "%s", "email": "joao-%s@teste.example",
                         "login": "joao-%s", "senha": "senha123"}
                        """.formatted(TesteUtil.cpfAleatorio(), s, s))
                .when().post("/cadastro/simples")
                .then().statusCode(201)
                .body("perfis.nome", hasItem("Cliente"));

        String token = TesteUtil.login("joao-" + s, "senha123");
        given().header("Authorization", "Bearer " + token)
                .when().get("/auth/me")
                .then().statusCode(200)
                .body("nome", equalTo("Joao Simples"))
                .body("login", equalTo("joao-" + s));
    }

    @Test
    void cadastroComLoginRepetidoRetorna409() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"nome": "Repetido", "cpf": "%s", "email": "rep-%s@teste.example",
                         "login": "admin", "senha": "senha123"}
                        """.formatted(TesteUtil.cpfAleatorio(), TesteUtil.sufixo()))
                .when().post("/cadastro/simples")
                .then().statusCode(409);
    }

    @Test
    void cadastroCompletoComDadosInvalidosRetorna400() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"nome\": \"X\", \"cpf\": \"123\", \"email\": \"invalido\"}")
                .when().post("/cadastro/completo")
                .then().statusCode(400)
                .body("title", equalTo("Erro de validacao"));
    }

    @Test
    void usuarioEditaOsPropriosDados() {
        String token = TesteUtil.novoClienteComToken();
        String email = "novo-" + TesteUtil.sufixo() + "@teste.example";

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"nome": "Nome Editado", "email": "%s", "telefone": "63988887777", "dataNascimento": "1999-09-09"}
                        """.formatted(email))
                .when().put("/auth/me")
                .then().statusCode(200)
                .body("nome", equalTo("Nome Editado"))
                .body("email", equalTo(email))
                .body("telefone", equalTo("63988887777"));
    }

    @Test
    void alteracaoDeSenhaExigeSenhaAtualCorreta() {
        String s = TesteUtil.sufixo();
        String login = TesteUtil.cadastrarClienteCompleto("senha-" + s, "senha-" + s + "@teste.example");
        String token = TesteUtil.login(login, "senha123");

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("{\"senhaAtual\": \"errada\", \"novaSenha\": \"novaSenha1\"}")
                .when().put("/auth/alterar-senha")
                .then().statusCode(400);

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("{\"senhaAtual\": \"senha123\", \"novaSenha\": \"novaSenha1\"}")
                .when().put("/auth/alterar-senha")
                .then().statusCode(200);

        TesteUtil.login(login, "novaSenha1");
    }

    @Test
    void recuperacaoDeSenhaEnviaCodigoPorEmailERedefineASenha() {
        String s = TesteUtil.sufixo();
        String email = "esqueci-" + s + "@teste.example";
        String login = TesteUtil.cadastrarClienteCompleto("esqueci-" + s, email);

        given().contentType(ContentType.JSON)
                .body("{\"email\": \"%s\"}".formatted(email))
                .when().post("/auth/esqueci-senha")
                .then().statusCode(202);

        List<Mail> enviados = mailbox.getMailsSentTo(email);
        assertEquals(1, enviados.size());
        Matcher matcher = Pattern.compile("^\\s*([A-Za-z0-9_-]{32})\\s*$", Pattern.MULTILINE)
                .matcher(enviados.getFirst().getText());
        assertTrue(matcher.find());
        String codigo = matcher.group(1);
        assertNotNull(codigo);

        given().contentType(ContentType.JSON)
                .body("{\"codigo\": \"%s\", \"novaSenha\": \"recuperada1\"}".formatted(codigo))
                .when().post("/auth/redefinir-senha")
                .then().statusCode(200);

        TesteUtil.login(login, "recuperada1");

        // o codigo so vale uma vez
        given().contentType(ContentType.JSON)
                .body("{\"codigo\": \"%s\", \"novaSenha\": \"outra123\"}".formatted(codigo))
                .when().post("/auth/redefinir-senha")
                .then().statusCode(400);
    }

    @Test
    void esqueciSenhaComEmailInexistenteRespondeIgualENaoEnviaEmail() {
        given().contentType(ContentType.JSON)
                .body("{\"email\": \"naoexiste@teste.example\"}")
                .when().post("/auth/esqueci-senha")
                .then().statusCode(202);

        assertEquals(0, mailbox.getTotalMessagesSent());
    }
}
