package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Funcionario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FuncionarioRepository implements PanacheRepository<Funcionario> {

    public List<Funcionario> findByNome(String nome) {
        return find("upper(pessoa.nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public boolean existsByMatricula(String matricula) {
        return count("upper(matricula) = upper(?1)", matricula) > 0;
    }

    public boolean existsByMatriculaAndIdNot(String matricula, Long id) {
        return count("upper(matricula) = upper(?1) and id <> ?2", matricula, id) > 0;
    }

    public java.util.Optional<Funcionario> findByPessoa(Long pessoaId) {
        return find("pessoa.id = ?1", pessoaId).firstResultOptional();
    }
}
