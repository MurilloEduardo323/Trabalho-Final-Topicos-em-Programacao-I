package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Produto;

public interface ListaDesejoService {

    List<Produto> listar(Long usuarioId);

    List<Produto> adicionar(Long usuarioId, Long produtoId);

    void remover(Long usuarioId, Long produtoId);
}
