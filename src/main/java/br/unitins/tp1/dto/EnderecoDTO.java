package br.unitins.tp1.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EnderecoDTO(
    @NotBlank(message = "O logradouro deve ser informado.")
    @Size(max = 120, message = "O logradouro deve ter no maximo 120 caracteres.")
    String logradouro,

    @NotBlank(message = "O numero deve ser informado.")
    @Size(max = 10, message = "O numero deve ter no maximo 10 caracteres.")
    String numero,

    @Size(max = 60, message = "O complemento deve ter no maximo 60 caracteres.")
    String complemento,

    @NotBlank(message = "O bairro deve ser informado.")
    @Size(max = 60, message = "O bairro deve ter no maximo 60 caracteres.")
    String bairro,

    @NotBlank(message = "O CEP deve ser informado.")
    @Pattern(regexp = "^\\d{8}$", message = "O CEP deve conter 8 digitos.")
    String cep,

    @NotNull(message = "O municipio deve ser informado.")
    @Positive(message = "Municipio invalido.")
    Long idMunicipio,

    @Min(value = 1, message = "Classificacao invalida.")
    @Max(value = 3, message = "Classificacao invalida.")
    Integer idClassificacao) {
}
