package br.unitins.tp1.repository;

import br.unitins.tp1.model.ItemPedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ItemPedidoRepository implements PanacheRepository<ItemPedido> {

    public long countByProduto(Long produtoId) {
        return count("produto.id = ?1", produtoId);
    }
}
