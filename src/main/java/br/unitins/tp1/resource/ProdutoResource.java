package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlterarAtivoDTO;
import br.unitins.tp1.dto.ProdutoDTO;
import br.unitins.tp1.dto.ProdutoResponseDTO;
import br.unitins.tp1.model.Produto;
import br.unitins.tp1.model.TipoProteina;
import br.unitins.tp1.service.ProdutoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * CRUD administrativo de produtos (suplementos proteicos).
 * A vitrine publica do e-commerce fica em {@link LojaResource}.
 */
@Path("/produtos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "FUNCIONARIO"})
public class ProdutoResource {

    private static final Logger LOG = Logger.getLogger(ProdutoResource.class);

    @Inject
    ProdutoService service;

    @GET
    public Response listar() {
        LOG.info("Listando produtos (administrativo)");
        return Response.ok(service.findAll().stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.infof("Buscando produto por id: %d", id);
        return Response.ok(ProdutoResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.infof("Buscando produto por nome: %s", LogUtil.limpar(nome));
        return Response.ok(service.findByNome(nome).stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid ProdutoDTO dto) {
        LOG.infof("Inserindo produto: %s", LogUtil.limpar(dto.nome()));
        Produto criado = service.create(toEntity(dto), dto.idMarca());
        LOG.infof("Produto criado com id: %d", criado.getId());
        return Response.status(Response.Status.CREATED)
                .entity(ProdutoResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid ProdutoDTO dto) {
        LOG.infof("Atualizando produto id: %d", id);
        LOG.debugf("Produto %d: preco=%s, estoque=%d", id, dto.preco(), dto.estoque());
        return Response.ok(ProdutoResponseDTO.fromEntity(service.update(id, toEntity(dto), dto.idMarca()))).build();
    }

    @PATCH
    @Path("/{id}/ativo")
    public Response alterarAtivo(@PathParam("id") Long id, @Valid AlterarAtivoDTO dto) {
        LOG.infof("Alterando situacao do produto id: %d para ativo=%s", id, dto.ativo());
        return Response.ok(ProdutoResponseDTO.fromEntity(service.alterarAtivo(id, dto.ativo()))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo produto id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Produto toEntity(ProdutoDTO dto) {
        Produto produto = new Produto();
        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setPreco(dto.preco());
        produto.setEstoque(dto.estoque());
        produto.setPesoGramas(dto.pesoGramas());
        produto.setSabor(dto.sabor());
        produto.setDoseGramas(dto.doseGramas());
        produto.setProteinaPorDose(dto.proteinaPorDose());
        produto.setTipoProteina(TipoProteina.fromId(dto.idTipoProteina()));
        produto.setAtivo(dto.ativo());
        return produto;
    }
}
