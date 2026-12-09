package br.unitins.tp1.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.UniqueConstraint;

@Entity 
public class Usuario extends DefaultEntity {
    private static final int CUSTO_BCRYPT = 12;

    @Column(unique = true)
    private String login;
    private String senha;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_perfil",
            joinColumns = @JoinColumn(name = "id_usuario"),
            uniqueConstraints = @UniqueConstraint(columnNames = { "id_usuario", "id_perfil" }))
    @Column(name = "id_perfil", nullable = false)
    private Set<Perfil> perfis = new HashSet<>();

    @JoinColumn(name = "id_pessoa", nullable = false)
    @ManyToOne 
    private Pessoa pessoa;

    // Recuperacao de senha: guardamos apenas o hash SHA-256 do codigo enviado por e-mail
    private String tokenRecuperacaoHash;
    private LocalDateTime tokenRecuperacaoExpiracao;
    
    public Usuario() {
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Set<Perfil> getPerfis() {
        return perfis;
    }

    public void setPerfis(Set<Perfil> perfis) {
        this.perfis = perfis;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        this.pessoa = pessoa;
    }

    public String getTokenRecuperacaoHash() {
        return tokenRecuperacaoHash;
    }

    public void setTokenRecuperacaoHash(String tokenRecuperacaoHash) {
        this.tokenRecuperacaoHash = tokenRecuperacaoHash;
    }

    public LocalDateTime getTokenRecuperacaoExpiracao() {
        return tokenRecuperacaoExpiracao;
    }

    public void setTokenRecuperacaoExpiracao(LocalDateTime tokenRecuperacaoExpiracao) {
        this.tokenRecuperacaoExpiracao = tokenRecuperacaoExpiracao;
    }

    public static String gerarHash(String senha) {
        return BCrypt.withDefaults()
                .hashToString(CUSTO_BCRYPT, senha.toCharArray());
    }

    public static boolean validarSenha(String senha, String hash) {
        return BCrypt.verifyer()
                .verify(senha.toCharArray(), hash)
                .verified;
    }
}
