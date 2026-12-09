package br.unitins.tp1.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProdutoDTO(
        @NotBlank(message = "O nome deve ser informado.")
        @Size(max = 120, message = "O nome deve ter no maximo 120 caracteres.")
        String nome,
        @Size(max = 1000, message = "A descricao deve ter no maximo 1000 caracteres.")
        String descricao,
        @NotNull(message = "O preco deve ser informado.")
        @DecimalMin(value = "0.01", message = "O preco deve ser maior que zero.")
        @Digits(integer = 8, fraction = 2, message = "O preco deve ter ate 8 digitos inteiros e 2 casas decimais.")
        BigDecimal preco,
        @NotNull(message = "O estoque deve ser informado.")
        @PositiveOrZero(message = "O estoque nao pode ser negativo.")
        Integer estoque,
        @NotNull(message = "O peso deve ser informado.")
        @Positive(message = "O peso deve ser maior que zero.")
        Integer pesoGramas,
        @Size(max = 60, message = "O sabor deve ter no maximo 60 caracteres.")
        String sabor,
        @NotNull(message = "O tamanho da dose deve ser informado.")
        @Positive(message = "O tamanho da dose deve ser maior que zero.")
        Integer doseGramas,
        @NotNull(message = "A proteina por dose deve ser informada.")
        @DecimalMin(value = "0.1", message = "A proteina por dose deve ser maior que zero.")
        @Digits(integer = 4, fraction = 1, message = "A proteina por dose deve ter ate 4 digitos inteiros e 1 casa decimal.")
        BigDecimal proteinaPorDose,
        @NotNull(message = "O tipo de proteina deve ser informado.")
        @Min(value = 1, message = "Tipo de proteina invalido.")
        @Max(value = 7, message = "Tipo de proteina invalido.")
        Integer idTipoProteina,
        @NotNull(message = "A marca deve ser informada.")
        @Positive(message = "Marca invalida.")
        Long idMarca,
        Boolean ativo) {
}
