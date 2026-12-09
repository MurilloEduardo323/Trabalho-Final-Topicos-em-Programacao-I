package br.unitins.tp1.exception;

import org.jboss.logging.Logger;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class BusinessValidationExceptionMapper implements ExceptionMapper<BusinessValidationException> {

    private static final Logger LOG = Logger.getLogger(BusinessValidationExceptionMapper.class);

    private static final String TYPE = "/problems/validation-error";

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(BusinessValidationException exception) {
        // registra apenas o nome dos campos, nunca os valores enviados
        String campos = exception.getViolations() == null ? "" : " campos=" + exception.getViolations().stream()
                .map(ViolationDetail::field).toList();
        LOG.warnf("%d em %s: %s%s", exception.getStatus().getStatusCode(), caminho(), exception.getMessage(), campos);
        return ProblemDetailFactory.build(
                exception.getStatus(),
                TYPE,
                "Erro de validacao",
                exception.getMessage(),
                uriInfo,
                exception.getViolations());
    }

    private String caminho() {
        return uriInfo == null ? "?" : uriInfo.getRequestUri().getPath();
    }
}
