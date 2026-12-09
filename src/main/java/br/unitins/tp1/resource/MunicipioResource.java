package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MunicipioDTO;
import br.unitins.tp1.dto.MunicipioResponseDTO;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.service.MunicipioService;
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

@Path("/municipios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM"})
public class MunicipioResource {

    private static final Logger LOG = Logger.getLogger(MunicipioResource.class);

    @Inject
    MunicipioService service;

    // consulta publica: o cliente precisa escolher o municipio no cadastro de endereco
    @GET
    @PermitAll
    public Response listar() {
        LOG.info("Listando municipios");
        return Response.ok(service.findAll().stream()
                .map(MunicipioResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    @PermitAll
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.infof("Buscando municipio por id: %d", id);
        return Response.ok(MunicipioResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    @PermitAll
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.infof("Buscando municipio por nome: %s", LogUtil.limpar(nome));
        return Response.ok(service.findByNome(nome).stream()
                .map(MunicipioResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid MunicipioDTO dto) {
        LOG.infof("Inserindo municipio no estado id: %d", dto.idEstado());
        Municipio municipio = new Municipio();
        municipio.setNome(dto.nome());
        Municipio criado = service.create(municipio, dto.idEstado());
        LOG.infof("Municipio criado com id: %d", criado.getId());
        return Response.status(Response.Status.CREATED)
                .entity(MunicipioResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid MunicipioDTO dto) {
        LOG.infof("Atualizando municipio id: %d", id);
        Municipio municipio = new Municipio();
        municipio.setNome(dto.nome());
        service.update(id, municipio, dto.idEstado());
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo municipio id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }
}
