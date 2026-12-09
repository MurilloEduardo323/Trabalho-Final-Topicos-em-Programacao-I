package br.unitins.tp1.resource;

import java.net.URI;

import org.jboss.logging.Logger;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/")
@PermitAll
public class DevRootResource {

    private static final Logger LOG = Logger.getLogger(DevRootResource.class);

    @GET
    public Response redirectToSwaggerUi() {
        LOG.debug("Redirecionando a raiz para o Swagger UI");
        return Response.temporaryRedirect(URI.create("/swagger-ui/")).build();
    }
}
