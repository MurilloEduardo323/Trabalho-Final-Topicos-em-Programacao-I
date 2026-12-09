package br.unitins.tp1.repository;

import java.util.List;
import java.util.Optional;

import br.unitins.tp1.model.Cliente;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ClienteRepository implements PanacheRepository<Cliente> {

    public List<Cliente> findByNome(String nome) {
        return find("upper(pessoa.nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public Optional<Cliente> findByPessoa(Long pessoaId) {
        return find("pessoa.id = ?1", pessoaId).firstResultOptional();
    }

    public List<Cliente> findComProdutoNaListaDesejos(Long produtoId) {
        return find("select c from Cliente c join c.listaDesejos p where p.id = ?1", produtoId).list();
    }
}
