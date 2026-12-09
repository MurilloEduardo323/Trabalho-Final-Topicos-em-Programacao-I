package br.unitins.tp1.repository;

import br.unitins.tp1.model.Pessoa;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PessoaRepository implements PanacheRepository<Pessoa> {

    public boolean existsByCpf(String cpf) {
        return count("cpf = ?1", cpf) > 0;
    }

    public boolean existsByCpfAndIdNot(String cpf, Long id) {
        return count("cpf = ?1 and id <> ?2", cpf, id) > 0;
    }

    public boolean existsByEmail(String email) {
        return count("lower(email) = lower(?1)", email) > 0;
    }

    public boolean existsByEmailAndIdNot(String email, Long id) {
        return count("lower(email) = lower(?1) and id <> ?2", email, id) > 0;
    }
}
