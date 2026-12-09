package br.unitins.tp1.dto;

import java.time.LocalDate;

import br.unitins.tp1.model.Funcionario;

public record FuncionarioResponseDTO(
    Long id,
    Long pessoaId,
    String nome,
    String cpf,
    String email,
    String matricula,
    String cargo,
    LocalDate dataAdmissao) {

    public static FuncionarioResponseDTO fromEntity(Funcionario funcionario) {
        return new FuncionarioResponseDTO(
            funcionario.getId(),
            funcionario.getPessoa().getId(),
            funcionario.getPessoa().getNome(),
            funcionario.getPessoa().getCpf(),
            funcionario.getPessoa().getEmail(),
            funcionario.getMatricula(),
            funcionario.getCargo(),
            funcionario.getDataAdmissao());
    }
}
