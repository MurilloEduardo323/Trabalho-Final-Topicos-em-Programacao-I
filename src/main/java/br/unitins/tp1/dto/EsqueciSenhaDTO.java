package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EsqueciSenhaDTO(
    @NotBlank(message = "O email deve ser informado.")
    @Email(message = "O email informado e invalido.")
    String email
) {}
