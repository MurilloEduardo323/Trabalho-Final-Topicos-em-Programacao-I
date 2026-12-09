package br.unitins.tp1.dto;

import java.time.LocalDate;

import br.unitins.tp1.model.Cliente;

public record ClienteResponseDTO(
    Long id,
    Long pessoaId,
    String nome,
    String cpf,
    String email,
    String telefone,
    LocalDate dataNascimento) {

    public static ClienteResponseDTO fromEntity(Cliente cliente) {
        return new ClienteResponseDTO(
            cliente.getId(),
            cliente.getPessoa().getId(),
            cliente.getPessoa().getNome(),
            cliente.getPessoa().getCpf(),
            cliente.getPessoa().getEmail(),
            cliente.getTelefone(),
            cliente.getDataNascimento());
    }
}
