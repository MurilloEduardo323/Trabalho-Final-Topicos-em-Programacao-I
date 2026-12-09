package br.unitins.tp1.exception;

import org.jboss.logging.Logger;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {

    private static final Logger LOG = Logger.getLogger(BadRequestExceptionMapper.class);

    private static final String TYPE = "/problems/bad-request";

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(BadRequestException exception) {
        // quando a causa e o parser de JSON, a mensagem pode conter trechos do corpo enviado
        // (ex.: uma senha em um JSON malformado), entao ela nao vai para o log
        String motivo = exception.getCause() != null
                ? "corpo da requisicao invalido ou malformado"
                : String.valueOf(exception.getMessage()).replaceAll("[\r\n\t]", "_");
        LOG.warnf("400 em %s: %s", caminho(), motivo);
        return ProblemDetailFactory.build(
                Response.Status.BAD_REQUEST,
                TYPE,
                "Requisicao invalida",
                exception.getMessage(),
                uriInfo);
    }

    private String caminho() {
        return uriInfo == null ? "?" : uriInfo.getRequestUri().getPath();
    }
}
