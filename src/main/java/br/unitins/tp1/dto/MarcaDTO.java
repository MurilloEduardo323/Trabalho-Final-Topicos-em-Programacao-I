package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MarcaDTO(
    @NotBlank(message = "O nome deve ser informado.")
    @Size(min = 2, max = 60, message = "O nome deve ter entre 2 e 60 caracteres.")
    String nome,

    @Size(max = 60, message = "O pais de origem deve ter no maximo 60 caracteres.")
    String paisOrigem,

    @Size(max = 120, message = "O site deve ter no maximo 120 caracteres.")
    String site) {
}
