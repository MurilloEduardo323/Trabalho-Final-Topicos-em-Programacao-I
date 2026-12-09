package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Marca;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MarcaRepository implements PanacheRepository<Marca> {

    public List<Marca> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public boolean existsByNome(String nome) {
        return count("upper(nome) = upper(?1)", nome) > 0;
    }

    public boolean existsByNomeAndIdNot(String nome, Long id) {
        return count("upper(nome) = upper(?1) and id <> ?2", nome, id) > 0;
    }
}
