package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedefinirSenhaDTO(
    @NotBlank(message = "O codigo de recuperacao deve ser informado.")
    String codigo,

    @NotBlank(message = "Nova senha é obrigatória")
    @Size(min = 6, max = 60, message = "A nova senha deve ter entre 6 e 60 caracteres.")
    String novaSenha
) {}
