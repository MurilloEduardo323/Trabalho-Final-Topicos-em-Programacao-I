package br.unitins.tp1.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Usado pelo ADM para criar contas administrativas (ADM / FUNCIONARIO)
 * para uma pessoa ja cadastrada.
 */
public record CriarUsuarioDTO(
    @NotBlank(message = "O login deve ser informado.")
    String login,

    @NotBlank(message = "A senha deve ser informada.")
    @Size(min = 6, max = 60, message = "A senha deve ter entre 6 e 60 caracteres.")
    String senha,

    @NotNull(message = "A pessoa deve ser informada.")
    Long pessoaId,

    @NotEmpty(message = "Informe ao menos um perfil.")
    Set<String> perfis
) {
}
