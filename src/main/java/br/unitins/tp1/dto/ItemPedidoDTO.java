package br.unitins.tp1.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoDTO(
        @NotNull(message = "O produto deve ser informado.")
        @Positive(message = "O produto informado e invalido.")
        Long produtoId,
        @NotNull(message = "A quantidade deve ser informada.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        @Max(value = 20, message = "A quantidade maxima por item e 20.")
        Integer quantidade) {
}
