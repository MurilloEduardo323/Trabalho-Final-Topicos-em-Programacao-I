package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.Produto;

/**
 * DTO da pagina de detalhes do produto no e-commerce.
 * Traz as informacoes nutricionais, mas nao revela o estoque exato:
 * apenas se esta disponivel e se restam poucas unidades.
 */
public record ProdutoDetalheLojaResponseDTO(
        Long id,
        String nome,
        String descricao,
        String marca,
        String paisOrigemMarca,
        String tipoProteina,
        String sabor,
        Integer pesoGramas,
        Integer doseGramas,
        BigDecimal proteinaPorDose,
        Integer quantidadeDoses,
        BigDecimal preco,
        Boolean disponivel,
        Boolean ultimasUnidades) {

    private static final int LIMITE_ULTIMAS_UNIDADES = 5;

    public static ProdutoDetalheLojaResponseDTO fromEntity(Produto produto) {
        boolean disponivel = produto.disponivel();
        return new ProdutoDetalheLojaResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getMarca().getNome(),
                produto.getMarca().getPaisOrigem(),
                produto.getTipoProteina() != null ? produto.getTipoProteina().getNome() : null,
                produto.getSabor(),
                produto.getPesoGramas(),
                produto.getDoseGramas(),
                produto.getProteinaPorDose(),
                produto.quantidadeDoses(),
                produto.getPreco(),
                disponivel,
                disponivel && produto.getEstoque() <= LIMITE_ULTIMAS_UNIDADES);
    }
}
