package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Cadastro rapido do cliente no e-commerce: apenas o minimo para criar a conta.
 */
public record CadastroSimplesDTO(
    @NotBlank(message = "O nome deve ser informado.")
    @Size(min = 2, max = 60, message = "O nome deve ter entre 2 e 60 caracteres.")
    String nome,

    @NotBlank(message = "O CPF deve ser informado.")
    @Pattern(regexp = "^\\d{11}$", message = "O CPF deve conter 11 digitos.")
    String cpf,

    @NotBlank(message = "O email deve ser informado.")
    @Email(message = "O email informado e invalido.")
    @Size(max = 100, message = "O email deve ter no maximo 100 caracteres.")
    String email,

    @NotBlank(message = "O login deve ser informado.")
    @Size(min = 3, max = 40, message = "O login deve ter entre 3 e 40 caracteres.")
    String login,

    @NotBlank(message = "A senha deve ser informada.")
    @Size(min = 6, max = 60, message = "A senha deve ter entre 6 e 60 caracteres.")
    String senha) {
}
