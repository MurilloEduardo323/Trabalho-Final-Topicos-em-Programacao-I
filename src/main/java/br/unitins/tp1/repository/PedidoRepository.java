package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    public List<Pedido> findByComprador(Long usuarioId) {
        return find("""
                select distinct p from Pedido p
                left join fetch p.itens i
                left join fetch i.produto
                left join fetch p.pagamento
                where p.comprador.id = ?1
                order by p.dataPedido desc
                """, usuarioId).list();
    }

    public List<Pedido> findByStatus(StatusPedido status) {
        return findByStatusQuery("where p.status = :status", status);
    }

    public List<Pedido> findAllWithDetails() {
        return findByStatusQuery("", null);
    }

    public Pedido findByIdWithDetails(Long id) {
        return find("""
                select distinct p from Pedido p
                left join fetch p.itens i
                left join fetch i.produto
                left join fetch p.pagamento
                where p.id = ?1
                """, id).firstResult();
    }

    private List<Pedido> findByStatusQuery(String where, StatusPedido status) {
        var query = getEntityManager().createQuery("""
                select distinct p from Pedido p
                left join fetch p.itens i
                left join fetch i.produto
                left join fetch p.pagamento
                %s
                order by p.dataPedido desc
                """.formatted(where), Pedido.class);
        if (status != null) {
            query.setParameter("status", status);
        }
        return query.getResultList();
    }
}
