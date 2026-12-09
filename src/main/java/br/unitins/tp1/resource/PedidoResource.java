package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.service.PagamentoService;
import br.unitins.tp1.service.PedidoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "FUNCIONARIO", "CLIENTE"})
public class PedidoResource {

    private static final Logger LOG = Logger.getLogger(PedidoResource.class);

    @Inject
    PedidoService pedidoService;

    @Inject
    PagamentoService pagamentoService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @Inject
    SecurityIdentity identity;

    // Compra de produtos
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"CLIENTE"})
    public Response criar(@Valid CriarPedidoDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d iniciando compra com %d item(ns), pagamento %s",
                usuarioId, dto.itens().size(), dto.formaPagamento());
        Pedido pedido = pedidoService.criar(usuarioId, dto);
        LOG.infof("Pedido %s criado (id: %d) com valor total %s", pedido.getNumero(), pedido.getId(), pedido.getValorTotal());
        return Response.status(Response.Status.CREATED)
                .entity(PedidoResponseDTO.fromEntity(pedido))
                .build();
    }

    // Historico de compras do cliente autenticado
    @GET
    @Path("/me")
    @RolesAllowed({"CLIENTE"})
    public Response listarMeus() {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Consultando historico de compras do usuario id: %d", usuarioId);
        return Response.ok(pedidoService.listarDoComprador(usuarioId).stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @RolesAllowed({"ADM", "FUNCIONARIO"})
    public Response listar(@QueryParam("status") StatusPedido status) {
        LOG.infof("Listando todos os pedidos (status: %s)", status == null ? "TODOS" : status);
        return Response.ok(pedidoService.listarTodos(status).stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d consultando pedido id: %d", usuarioId, id);
        return Response.ok(PedidoResponseDTO.fromEntity(
                pedidoService.buscarVisivel(id, usuarioId, podeGerenciar()))).build();
    }

    @POST
    @Path("/{id}/cancelar")
    public Response cancelar(@PathParam("id") Long id) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d cancelando pedido id: %d", usuarioId, id);
        return Response.ok(PedidoResponseDTO.fromEntity(
                pedidoService.cancelar(id, usuarioId, podeGerenciar()))).build();
    }

    @POST
    @Path("/{id}/pagamentos/aprovar")
    @RolesAllowed({"ADM", "FUNCIONARIO"})
    public Response aprovarPagamento(@PathParam("id") Long id) {
        LOG.infof("Aprovando pagamento do pedido id: %d", id);
        return Response.ok(PedidoResponseDTO.fromEntity(pagamentoService.aprovar(id))).build();
    }

    @POST
    @Path("/{id}/pagamentos/recusar")
    @RolesAllowed({"ADM", "FUNCIONARIO"})
    public Response recusarPagamento(@PathParam("id") Long id) {
        LOG.warnf("Recusando pagamento do pedido id: %d", id);
        return Response.ok(PedidoResponseDTO.fromEntity(pagamentoService.recusar(id))).build();
    }

    private boolean podeGerenciar() {
        return identity.hasRole("ADM") || identity.hasRole("FUNCIONARIO");
    }
}
