package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MarcaDTO;
import br.unitins.tp1.dto.MarcaResponseDTO;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.service.MarcaService;
import jakarta.annotation.security.PermitAll;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/marcas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "FUNCIONARIO"})
public class MarcaResource {

    private static final Logger LOG = Logger.getLogger(MarcaResource.class);

    @Inject
    MarcaService service;

    // consulta publica: usada como filtro na vitrine da loja
    @GET
    @PermitAll
    public Response listar() {
        LOG.info("Listando marcas");
        return Response.ok(service.findAll().stream()
                .map(MarcaResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    @PermitAll
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.infof("Buscando marca por id: %d", id);
        return Response.ok(MarcaResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    @PermitAll
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.infof("Buscando marca por nome: %s", LogUtil.limpar(nome));
        return Response.ok(service.findByNome(nome).stream()
                .map(MarcaResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid MarcaDTO dto) {
        LOG.infof("Inserindo marca: %s", LogUtil.limpar(dto.nome()));
        Marca criada = service.create(toEntity(dto));
        LOG.infof("Marca criada com id: %d", criada.getId());
        return Response.status(Response.Status.CREATED)
                .entity(MarcaResponseDTO.fromEntity(criada))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid MarcaDTO dto) {
        LOG.infof("Atualizando marca id: %d", id);
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo marca id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Marca toEntity(MarcaDTO dto) {
        Marca marca = new Marca();
        marca.setNome(dto.nome());
        marca.setPaisOrigem(dto.paisOrigem());
        marca.setSite(dto.site());
        return marca;
    }
}
