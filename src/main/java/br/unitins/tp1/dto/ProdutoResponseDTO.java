package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.Produto;
import br.unitins.tp1.model.TipoProteina;

/**
 * DTO do CRUD administrativo: devolve todos os dados do produto, inclusive estoque.
 */
public record ProdutoResponseDTO(
        Long id,
        Long version,
        String nome,
        String descricao,
        BigDecimal preco,
        Integer estoque,
        Integer pesoGramas,
        String sabor,
        Integer doseGramas,
        BigDecimal proteinaPorDose,
        TipoProteina tipoProteina,
        MarcaResponseDTO marca,
        Boolean ativo) {

    public static ProdutoResponseDTO fromEntity(Produto produto) {
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getVersion(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getEstoque(),
                produto.getPesoGramas(),
                produto.getSabor(),
                produto.getDoseGramas(),
                produto.getProteinaPorDose(),
                produto.getTipoProteina(),
                MarcaResponseDTO.fromEntity(produto.getMarca()),
                produto.getAtivo());
    }
}
