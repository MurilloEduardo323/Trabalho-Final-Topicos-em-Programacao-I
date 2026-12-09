package br.unitins.tp1.dto;

import java.util.List;

import br.unitins.tp1.model.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CriarPedidoDTO(
        @NotEmpty(message = "O pedido deve possuir ao menos um item.")
        List<@Valid ItemPedidoDTO> itens,
        @NotNull(message = "A forma de pagamento deve ser informada.")
        FormaPagamento formaPagamento,
        @NotNull(message = "O endereco de entrega deve ser informado.")
        @Positive(message = "O endereco informado e invalido.")
        Long enderecoId) {
}
