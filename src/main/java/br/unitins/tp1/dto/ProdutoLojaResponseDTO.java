package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.Produto;

/**
 * DTO da vitrine do e-commerce (listagem/busca).
 * Retorna somente o necessario para montar o "card" do produto:
 * nao expoe estoque, versao, datas nem dados administrativos.
 */
public record ProdutoLojaResponseDTO(
        Long id,
        String nome,
        String marca,
        String tipoProteina,
        String sabor,
        Integer pesoGramas,
        BigDecimal preco,
        Boolean disponivel) {

    public static ProdutoLojaResponseDTO fromEntity(Produto produto) {
        return new ProdutoLojaResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getMarca().getNome(),
                produto.getTipoProteina() != null ? produto.getTipoProteina().getNome() : null,
                produto.getSabor(),
                produto.getPesoGramas(),
                produto.getPreco(),
                produto.disponivel());
    }
}
