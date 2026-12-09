package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Endereco;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {

    public List<Endereco> findByPessoa(Long pessoaId) {
        return list("pessoa.id = ?1 order by id", pessoaId);
    }

    public long countByMunicipio(Long municipioId) {
        return count("municipio.id = ?1", municipioId);
    }
}
