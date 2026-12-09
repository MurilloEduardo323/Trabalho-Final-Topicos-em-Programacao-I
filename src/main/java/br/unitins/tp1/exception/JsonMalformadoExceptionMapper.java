package br.unitins.tp1.exception;

import com.fasterxml.jackson.core.JacksonException;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Para JSON malformado o Quarkus lanca uma WebApplicationException(400) cuja causa e
 * o erro do Jackson. So esse caso e tratado aqui; as demais mantem a resposta original.
 */
@Provider
public class JsonMalformadoExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException exception) {
        if (exception.getCause() instanceof JacksonException) {
            return JsonInvalido.responder(exception.getCause(), uriInfo);
        }
        return exception.getResponse();
    }
}
