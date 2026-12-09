package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;

public record AlterarAtivoDTO(
        @NotNull(message = "O indicador ativo deve ser informado.")
        Boolean ativo) {
}
