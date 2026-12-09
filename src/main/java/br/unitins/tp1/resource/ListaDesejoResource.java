package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.ProdutoLojaResponseDTO;
import br.unitins.tp1.service.ListaDesejoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Lista de desejos do cliente autenticado. O cliente e identificado pelo token JWT,
 * entao nao existe id de cliente na URL: cada um so acessa a propria lista.
 */
@Path("/lista-desejos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"CLIENTE"})
public class ListaDesejoResource {

    private static final Logger LOG = Logger.getLogger(ListaDesejoResource.class);

    @Inject
    ListaDesejoService service;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @GET
    public Response listar() {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Listando lista de desejos do usuario id: %d", usuarioId);
        return Response.ok(service.listar(usuarioId).stream()
                .map(ProdutoLojaResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    @Path("/{produtoId}")
    public Response adicionar(@PathParam("produtoId") Long produtoId) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d adicionando produto id: %d na lista de desejos", usuarioId, produtoId);
        return Response.ok(service.adicionar(usuarioId, produtoId).stream()
                .map(ProdutoLojaResponseDTO::fromEntity)
                .toList()).build();
    }

    @DELETE
    @Path("/{produtoId}")
    public Response remover(@PathParam("produtoId") Long produtoId) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d removendo produto id: %d da lista de desejos", usuarioId, produtoId);
        service.remover(usuarioId, produtoId);
        return Response.noContent().build();
    }
}
