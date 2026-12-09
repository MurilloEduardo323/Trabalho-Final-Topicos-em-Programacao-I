package br.unitins.tp1.resource;

import java.util.List;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.ProdutoDetalheLojaResponseDTO;
import br.unitins.tp1.dto.ProdutoLojaResponseDTO;
import br.unitins.tp1.model.TipoProteina;
import br.unitins.tp1.service.ProdutoService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Vitrine publica do e-commerce. Nao exige login e usa DTOs proprios,
 * que nao expoem estoque nem dados administrativos.
 */
@Path("/loja/produtos")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
public class LojaResource {

    private static final Logger LOG = Logger.getLogger(LojaResource.class);

    @Inject
    ProdutoService service;

    @GET
    public Response buscar(@QueryParam("nome") String nome,
            @QueryParam("tipo") Integer idTipoProteina,
            @QueryParam("marca") Long idMarca,
            @QueryParam("sabor") String sabor) {
        LOG.info("Buscando produtos na vitrine da loja");
        LOG.debugf("Filtros da vitrine: nome=%s, tipo=%s, marca=%s, sabor=%s", LogUtil.limpar(nome), idTipoProteina, idMarca, LogUtil.limpar(sabor));

        TipoProteina tipo = idTipoProteina == null ? null : TipoProteina.fromId(idTipoProteina);
        List<ProdutoLojaResponseDTO> produtos = service.buscarVitrine(nome, tipo, idMarca, sabor).stream()
                .map(ProdutoLojaResponseDTO::fromEntity)
                .toList();

        LOG.debugf("Vitrine retornou %d produto(s)", produtos.size());
        return Response.ok(produtos).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.infof("Exibindo detalhes do produto id: %d na loja", id);
        return Response.ok(ProdutoDetalheLojaResponseDTO.fromEntity(service.findVitrineById(id))).build();
    }

    @GET
    @Path("/tipos-proteina")
    public Response listarTiposProteina() {
        LOG.debug("Listando tipos de proteina");
        return Response.ok(TipoProteina.values()).build();
    }
}
