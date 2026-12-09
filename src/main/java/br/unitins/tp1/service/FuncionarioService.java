package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Funcionario;

public interface FuncionarioService {
    Funcionario create(Funcionario funcionario);
    void update(Long id, Funcionario funcionario);
    void delete(Long id);
    Funcionario findById(Long id);
    List<Funcionario> findByNome(String nome);
    List<Funcionario> findAll();
}
