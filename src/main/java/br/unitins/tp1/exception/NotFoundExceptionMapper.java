package br.unitins.tp1.exception;

import org.jboss.logging.Logger;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    private static final Logger LOG = Logger.getLogger(NotFoundExceptionMapper.class);

    private static final String TYPE = "/problems/resource-not-found";

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(NotFoundException exception) {
        LOG.warnf("404 em %s: %s", caminho(), exception.getMessage());
        return ProblemDetailFactory.build(
                Response.Status.NOT_FOUND,
                TYPE,
            "Recurso nao encontrado",
                exception.getMessage(),
                uriInfo);
    }

    private String caminho() {
        return uriInfo == null ? "?" : uriInfo.getRequestUri().getPath();
    }
}
