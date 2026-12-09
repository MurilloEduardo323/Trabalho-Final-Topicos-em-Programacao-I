package br.unitins.tp1.service;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class TokenService {

    @Inject
    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    public String gerarToken(Long usuarioId, String login, String... papeis) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(3600); // 1 hora

        Set<String> roles = new HashSet<>();
        for (String papel : papeis) {
            roles.add(papel);
        }

        return Jwt.issuer(issuer)
                .upn(login)
                .subject(usuarioId.toString())
                .groups(roles)
                .expiresAt(expiresAt)
                .issuedAt(now)
                .claim("aud", "suplementos-api")
                .claim("userId", usuarioId)
                .sign();
    }

    public String gerarToken(Long usuarioId, String login, Set<String> papeis) {
        String[] roles = papeis.toArray(new String[0]);
        return gerarToken(usuarioId, login, roles);
    }
}
