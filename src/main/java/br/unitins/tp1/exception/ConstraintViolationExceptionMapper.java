package br.unitins.tp1.exception;

import org.jboss.logging.Logger;

import java.util.Comparator;
import java.util.List;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    private static final Logger LOG = Logger.getLogger(ConstraintViolationExceptionMapper.class);

    private static final String TYPE = "/problems/validation-error";

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<ViolationDetail> violations = exception.getConstraintViolations().stream()
                .sorted(Comparator.comparing(violation -> violation.getPropertyPath().toString()))
                .map(this::toViolationDetail)
                .toList();

        // registra apenas o nome dos campos invalidos, nunca os valores (podem conter senha, CPF...)
        LOG.warnf("400 em %s: falha de validacao nos campos %s", caminho(),
                violations.stream().map(ViolationDetail::field).toList());

        return ProblemDetailFactory.build(
                Response.Status.BAD_REQUEST,
                TYPE,
            "Erro de validacao",
            "Um ou mais campos da requisicao sao invalidos.",
                uriInfo,
                violations);
    }

    private ViolationDetail toViolationDetail(ConstraintViolation<?> violation) {
        return new ViolationDetail(extractField(violation), violation.getMessage());
    }

    private String extractField(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath().toString();
        int lastSeparator = path.lastIndexOf('.');
        if (lastSeparator >= 0 && lastSeparator + 1 < path.length()) {
            return path.substring(lastSeparator + 1);
        }
        return path;
    }

    private String caminho() {
        return uriInfo == null ? "?" : uriInfo.getRequestUri().getPath();
    }
}
