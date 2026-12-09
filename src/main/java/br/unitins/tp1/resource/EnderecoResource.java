package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.service.EnderecoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Enderecos do cliente autenticado (identificado pelo token JWT).
 */
@Path("/enderecos/me")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"CLIENTE"})
public class EnderecoResource {

    private static final Logger LOG = Logger.getLogger(EnderecoResource.class);

    @Inject
    EnderecoService service;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @GET
    public Response listarMeus() {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Listando enderecos do usuario id: %d", usuarioId);
        return Response.ok(service.listarDoUsuario(usuarioId).stream()
                .map(EnderecoResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response adicionar(@Valid EnderecoDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d cadastrando novo endereco", usuarioId);
        Endereco endereco = service.adicionar(usuarioId, dto);
        LOG.infof("Endereco criado com id: %d", endereco.getId());
        return Response.status(Response.Status.CREATED)
                .entity(EnderecoResponseDTO.fromEntity(endereco))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid EnderecoDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d atualizando endereco id: %d", usuarioId, id);
        return Response.ok(EnderecoResponseDTO.fromEntity(service.atualizar(usuarioId, id, dto))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response remover(@PathParam("id") Long id) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d removendo endereco id: %d", usuarioId, id);
        service.remover(usuarioId, id);
        return Response.noContent().build();
    }
}
