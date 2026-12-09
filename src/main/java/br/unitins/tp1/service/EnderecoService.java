package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.model.Endereco;

public interface EnderecoService {

    List<Endereco> listarDoUsuario(Long usuarioId);

    Endereco adicionar(Long usuarioId, EnderecoDTO dto);

    Endereco atualizar(Long usuarioId, Long enderecoId, EnderecoDTO dto);

    void remover(Long usuarioId, Long enderecoId);

    Endereco montarEndereco(EnderecoDTO dto);
}
