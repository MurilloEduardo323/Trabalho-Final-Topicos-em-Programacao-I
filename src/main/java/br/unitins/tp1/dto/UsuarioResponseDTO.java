package br.unitins.tp1.dto;

import java.time.LocalDate;
import java.util.Set;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Usuario;

public record UsuarioResponseDTO(
    Long id,
    String login,
    String nome,
    String email,
    String cpf,
    String telefone,
    LocalDate dataNascimento,
    Set<Perfil> perfis
) {

    public static UsuarioResponseDTO fromEntity(Usuario usuario, Cliente cliente) {
        Pessoa pessoa = usuario.getPessoa();
        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getLogin(),
            pessoa != null ? pessoa.getNome() : "",
            pessoa != null ? pessoa.getEmail() : "",
            pessoa != null ? pessoa.getCpf() : "",
            cliente != null ? cliente.getTelefone() : null,
            cliente != null ? cliente.getDataNascimento() : null,
            usuario.getPerfis());
    }
}
