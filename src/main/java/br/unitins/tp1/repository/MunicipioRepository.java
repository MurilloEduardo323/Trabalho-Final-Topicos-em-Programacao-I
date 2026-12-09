package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Municipio;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MunicipioRepository implements PanacheRepository<Municipio> {

    public List<Municipio> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public long countByEstado(Long estadoId) {
        return count("estado.id = ?1", estadoId);
    }

    public Municipio findByIdComEstado(Long id) {
        return find("select m from Municipio m join fetch m.estado where m.id = ?1", id).firstResult();
    }
}
