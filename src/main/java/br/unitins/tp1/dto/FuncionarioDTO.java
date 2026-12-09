package br.unitins.tp1.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FuncionarioDTO(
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

    @NotBlank(message = "A matricula deve ser informada.")
    @Size(min = 3, max = 20, message = "A matricula deve ter entre 3 e 20 caracteres.")
    String matricula,

    @NotBlank(message = "O cargo deve ser informado.")
    @Size(max = 60, message = "O cargo deve ter no maximo 60 caracteres.")
    String cargo,

    @PastOrPresent(message = "A data de admissao nao pode estar no futuro.")
    LocalDate dataAdmissao,

    Long pessoaId) {
}
