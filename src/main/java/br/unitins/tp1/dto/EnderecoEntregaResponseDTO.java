package br.unitins.tp1.dto;

import br.unitins.tp1.model.EnderecoEntrega;

public record EnderecoEntregaResponseDTO(
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cep,
        String municipio,
        String uf) {

    public static EnderecoEntregaResponseDTO fromEntity(EnderecoEntrega entrega) {
        if (entrega == null) {
            return null;
        }
        return new EnderecoEntregaResponseDTO(
                entrega.getLogradouro(),
                entrega.getNumero(),
                entrega.getComplemento(),
                entrega.getBairro(),
                entrega.getCep(),
                entrega.getMunicipio(),
                entrega.getUf());
    }
}
