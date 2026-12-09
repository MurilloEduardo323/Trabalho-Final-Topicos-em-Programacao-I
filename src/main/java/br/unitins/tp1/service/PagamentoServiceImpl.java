package br.unitins.tp1.service;

import java.time.LocalDateTime;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.repository.PedidoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PagamentoServiceImpl implements PagamentoService {

    @Inject
    PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public Pedido aprovar(Long pedidoId) {
        Pedido pedido = obterPendente(pedidoId);
        Pagamento pagamento = pedido.getPagamento();
        pagamento.setStatus(StatusPagamento.APROVADO);
        pagamento.setDataPagamento(LocalDateTime.now());
        pedido.setStatus(StatusPedido.PAGO);
        return pedido;
    }

    @Override
    @Transactional
    public Pedido recusar(Long pedidoId) {
        Pedido pedido = obterPendente(pedidoId);
        pedido.getPagamento().setStatus(StatusPagamento.RECUSADO);
        // pagamento recusado cancela o pedido e libera o estoque reservado
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.devolverEstoque();
        pedidoRepository.flush();
        return pedido;
    }

    private Pedido obterPendente(Long pedidoId) {
        Pedido pedido = pedidoRepository.findByIdWithDetails(pedidoId);
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado.");
        }
        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw conflito("O pedido nao esta aberto para receber uma decisao de pagamento.");
        }
        if (pedido.getPagamento() == null || pedido.getPagamento().getStatus() != StatusPagamento.PENDENTE) {
            throw conflito("O pedido nao possui pagamento pendente.");
        }
        return pedido;
    }

    private BusinessValidationException conflito(String mensagem) {
        return new BusinessValidationException(Response.Status.CONFLICT, mensagem, null);
    }
}
