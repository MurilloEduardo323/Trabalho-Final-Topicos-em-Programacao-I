package br.unitins.tp1.dto;

import br.unitins.tp1.model.Classificacao;
import br.unitins.tp1.model.Endereco;

public record EnderecoResponseDTO(
    Long id,
    String logradouro,
    String numero,
    String complemento,
    String bairro,
    String cep,
    Long idMunicipio,
    String municipio,
    String uf,
    Classificacao classificacao) {

    public static EnderecoResponseDTO fromEntity(Endereco endereco) {
        return new EnderecoResponseDTO(
            endereco.getId(),
            endereco.getLogradouro(),
            endereco.getNumero(),
            endereco.getComplemento(),
            endereco.getBairro(),
            endereco.getCep(),
            endereco.getMunicipio().getId(),
            endereco.getMunicipio().getNome(),
            endereco.getMunicipio().getEstado().getSigla(),
            endereco.getClassificacao());
    }
}
