package br.unitins.tp1.service;

import br.unitins.tp1.model.Pedido;

public interface PagamentoService {

    Pedido aprovar(Long pedidoId);

    Pedido recusar(Long pedidoId);
}
