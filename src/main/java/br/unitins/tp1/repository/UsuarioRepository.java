package br.unitins.tp1.repository;

import java.util.Optional;

import br.unitins.tp1.model.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public Optional<Usuario> findByLogin(String login) {
        return find("login", login).firstResultOptional();
    }

    public Optional<Usuario> findByEmail(String email) {
        return find("lower(pessoa.email) = lower(?1)", email).firstResultOptional();
    }

    public Optional<Usuario> findByTokenRecuperacaoHash(String hash) {
        return find("tokenRecuperacaoHash", hash).firstResultOptional();
    }
}
