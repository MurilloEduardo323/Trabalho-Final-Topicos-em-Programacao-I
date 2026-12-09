package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ConcorrenciaResourceTest {

    private static final int COMPRADORES = 8;

    /**
     * Varios clientes tentam comprar a ultima unidade ao mesmo tempo.
     * Exatamente um consegue (201); os outros recebem 409 (estoque insuficiente ou
     * conflito de versao do @Version), nunca 500, e o estoque nunca fica negativo.
     */
    @RepeatedTest(3)
    void ultimaUnidadeNaoEVendidaDuasVezes() throws Exception {
        String tokenAdmin = TesteUtil.tokenAdmin();
        long produtoId = TesteUtil.criarProduto(tokenAdmin, "10.00", 1);

        List<String> tokens = new ArrayList<>();
        List<Long> enderecos = new ArrayList<>();
        for (int i = 0; i < COMPRADORES; i++) {
            String token = TesteUtil.novoClienteComToken();
            tokens.add(token);
            enderecos.add(TesteUtil.primeiroEndereco(token));
        }

        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(COMPRADORES);
        try {
            List<Future<Integer>> respostas = new ArrayList<>();
            for (int i = 0; i < COMPRADORES; i++) {
                String token = tokens.get(i);
                long enderecoId = enderecos.get(i);
                respostas.add(executor.submit(() -> comprar(largada, token, produtoId, enderecoId)));
            }
            largada.countDown();

            List<Integer> status = new ArrayList<>();
            for (Future<Integer> resposta : respostas) {
                status.add(resposta.get());
            }
            assertEquals(1, status.stream().filter(s -> s == 201).count(), "status: " + status);
            assertEquals(COMPRADORES - 1, status.stream().filter(s -> s == 409).count(), "status: " + status);
        } finally {
            executor.shutdown();
        }

        int estoque = given().header("Authorization", "Bearer " + tokenAdmin)
                .when().get("/produtos/{id}", produtoId)
                .then().statusCode(200)
                .extract().path("estoque");
        assertEquals(0, estoque);
    }

    @Test
    void logUtilRemoveQuebrasDeLinhaELimitaTamanho() {
        assertEquals("admin_INFO falso", LogUtil.limpar("admin\nINFO falso"));
        assertEquals(83, LogUtil.limpar("x".repeat(200)).length());
        assertEquals(null, LogUtil.limpar(null));
    }

    private int comprar(CountDownLatch largada, String token, long produtoId, long enderecoId) throws InterruptedException {
        largada.await();
        return given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"itens": [{"produtoId": %d, "quantidade": 1}], "formaPagamento": "PIX", "enderecoId": %d}
                        """.formatted(produtoId, enderecoId))
                .when().post("/pedidos")
                .then().extract().statusCode();
    }
}
