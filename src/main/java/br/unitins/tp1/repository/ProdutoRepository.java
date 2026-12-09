package br.unitins.tp1.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.unitins.tp1.model.Produto;
import br.unitins.tp1.model.TipoProteina;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProdutoRepository implements PanacheRepository<Produto> {

    public List<Produto> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public long countByMarca(Long marcaId) {
        return count("marca.id = ?1", marcaId);
    }

    /**
     * Busca da vitrine do e-commerce: somente produtos ativos e com filtros opcionais.
     */
    public List<Produto> buscarVitrine(String nome, TipoProteina tipo, Long marcaId, String sabor) {
        StringBuilder query = new StringBuilder("ativo = true");
        Map<String, Object> params = new HashMap<>();

        if (nome != null && !nome.isBlank()) {
            query.append(" and upper(nome) LIKE upper(:nome)");
            params.put("nome", "%" + nome.trim() + "%");
        }
        if (tipo != null) {
            query.append(" and tipoProteina = :tipo");
            params.put("tipo", tipo);
        }
        if (marcaId != null) {
            query.append(" and marca.id = :marcaId");
            params.put("marcaId", marcaId);
        }
        if (sabor != null && !sabor.isBlank()) {
            query.append(" and upper(sabor) LIKE upper(:sabor)");
            params.put("sabor", "%" + sabor.trim() + "%");
        }
        query.append(" order by nome");
        return list(query.toString(), params);
    }
}
