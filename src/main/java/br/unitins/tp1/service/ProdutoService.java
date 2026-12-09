package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Produto;
import br.unitins.tp1.model.TipoProteina;

public interface ProdutoService {

    Produto create(Produto produto, Long idMarca);

    Produto update(Long id, Produto produto, Long idMarca);

    Produto alterarAtivo(Long id, boolean ativo);

    void delete(Long id);

    Produto findById(Long id);

    List<Produto> findByNome(String nome);

    List<Produto> findAll();

    // e-commerce
    List<Produto> buscarVitrine(String nome, TipoProteina tipo, Long idMarca, String sabor);

    Produto findVitrineById(Long id);
}
