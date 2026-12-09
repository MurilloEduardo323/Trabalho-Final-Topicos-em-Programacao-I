package br.unitins.tp1.exception;

import org.jboss.logging.Logger;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Resposta unica para JSON malformado ou com tipo errado no corpo da requisicao.
 * A mensagem do Jackson traz trechos do corpo enviado (ex.: uma senha),
 * por isso ela nao vai nem para o log nem para a resposta.
 */
final class JsonInvalido {

    private static final Logger LOG = Logger.getLogger(JsonInvalido.class);

    private static final String TYPE = "/problems/json-invalido";

    private JsonInvalido() {
    }

    static Response responder(Throwable erroJackson, UriInfo uriInfo) {
        String caminho = uriInfo == null ? "?" : uriInfo.getRequestUri().getPath();
        LOG.warnf("400 em %s: JSON invalido (%s)", caminho, erroJackson.getClass().getSimpleName());
        return ProblemDetailFactory.build(
                Response.Status.BAD_REQUEST,
                TYPE,
                "JSON invalido",
                "O corpo da requisicao nao e um JSON valido ou possui campos com tipo incorreto.",
                uriInfo);
    }
}
