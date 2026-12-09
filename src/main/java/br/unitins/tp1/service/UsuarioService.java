package br.unitins.tp1.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.exception.ViolationDetail;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.FuncionarioRepository;
import br.unitins.tp1.repository.PessoaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioService {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    PessoaRepository pessoaRepository;

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    FuncionarioRepository funcionarioRepository;

    @Inject
    EnderecoService enderecoService;

    @Inject
    TokenService tokenService;

    @Inject
    Mailer mailer;

    @ConfigProperty(name = "suplementos.recuperacao-senha.validade-minutos", defaultValue = "30")
    long validadeRecuperacaoMinutos;

    // ------------------------------------------------------------------
    // Autenticacao
    // ------------------------------------------------------------------

    public Usuario autenticar(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new BadRequestException("Login ou senha inválidos"));

        if (!Usuario.validarSenha(senha, usuario.getSenha())) {
            throw new BadRequestException("Login ou senha inválidos");
        }

        return usuario;
    }

    public String gerarToken(Usuario usuario) {
        String[] perfis = usuario.getPerfis().stream()
                .map(Perfil::name)
                .toArray(String[]::new);

        return tokenService.gerarToken(usuario.getId(), usuario.getLogin(), perfis);
    }

    // ------------------------------------------------------------------
    // Criacao de usuarios
    // ------------------------------------------------------------------

    @Transactional
    public Usuario criar(Usuario usuario) {
        usuario.setSenha(Usuario.gerarHash(usuario.getSenha()));
        usuarioRepository.persist(usuario);
        return usuario;
    }

    /**
     * ADM cria uma conta para uma pessoa ja cadastrada (ex.: um funcionario).
     */
    @Transactional
    public Usuario criarUsuario(String login, String senha, Long pessoaId, Set<String> perfisSolicitados) {
        validarLoginDisponivel(login);

        Pessoa pessoa = pessoaRepository.findById(pessoaId);
        if (pessoa == null) {
            throw new NotFoundException("Pessoa não encontrada");
        }

        EnumSet<Perfil> perfis = EnumSet.noneOf(Perfil.class);
        for (String perfilSolicitado : perfisSolicitados) {
            if (perfilSolicitado == null || perfilSolicitado.isBlank()) {
                throw new BadRequestException("Perfil inválido");
            }

            try {
                perfis.add(Perfil.valueOf(perfilSolicitado.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Perfil inválido: " + perfilSolicitado);
            }
        }

        if (perfis.contains(Perfil.CLIENTE) && clienteRepository.findByPessoa(pessoaId).isEmpty()) {
            throw new BadRequestException("Para o perfil CLIENTE a pessoa precisa estar cadastrada como cliente");
        }
        if (perfis.contains(Perfil.FUNCIONARIO) && funcionarioRepository.findByPessoa(pessoaId).isEmpty()) {
            throw new BadRequestException("Para o perfil FUNCIONARIO a pessoa precisa estar cadastrada como funcionario");
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(senha);
        usuario.setPessoa(pessoa);
        usuario.setPerfis(perfis);
        return criar(usuario);
    }

    /**
     * Cadastro simples do e-commerce: nome, CPF, e-mail, login e senha.
     */
    @Transactional
    public Usuario cadastrarSimples(CadastroSimplesDTO dto) {
        validarDadosUnicos(dto.login(), dto.cpf(), dto.email());

        Cliente cliente = new Cliente();
        cliente.setPessoa(novaPessoa(dto.nome(), dto.cpf(), dto.email()));
        clienteRepository.persist(cliente);

        return criarUsuarioCliente(dto.login(), dto.senha(), cliente.getPessoa());
    }

    /**
     * Cadastro completo do e-commerce: dados da conta + telefone, data de nascimento e enderecos.
     */
    @Transactional
    public Usuario cadastrarCompleto(CadastroCompletoDTO dto) {
        validarDadosUnicos(dto.login(), dto.cpf(), dto.email());

        Pessoa pessoa = novaPessoa(dto.nome(), dto.cpf(), dto.email());
        for (EnderecoDTO enderecoDTO : dto.enderecos()) {
            pessoa.adicionarEndereco(enderecoService.montarEndereco(enderecoDTO));
        }

        Cliente cliente = new Cliente();
        cliente.setPessoa(pessoa);
        cliente.setTelefone(dto.telefone());
        cliente.setDataNascimento(dto.dataNascimento());
        clienteRepository.persist(cliente);

        return criarUsuarioCliente(dto.login(), dto.senha(), pessoa);
    }

    private Usuario criarUsuarioCliente(String login, String senha, Pessoa pessoa) {
        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(senha);
        usuario.setPessoa(pessoa);
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        return criar(usuario);
    }

    private Pessoa novaPessoa(String nome, String cpf, String email) {
        Pessoa pessoa = new Pessoa();
        pessoa.setNome(nome);
        pessoa.setCpf(cpf);
        pessoa.setEmail(email);
        return pessoa;
    }

    // ------------------------------------------------------------------
    // Dados do usuario autenticado
    // ------------------------------------------------------------------

    public Usuario obterUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return usuario;
    }

    public Cliente obterClienteDoUsuario(Usuario usuario) {
        if (usuario.getPessoa() == null) {
            return null;
        }
        return clienteRepository.findByPessoa(usuario.getPessoa().getId()).orElse(null);
    }

    @Transactional
    public Usuario atualizarDados(Long usuarioId, AtualizarUsuarioDTO dto) {
        Usuario usuario = obterUsuarioById(usuarioId);
        Pessoa pessoa = usuario.getPessoa();

        if (pessoaRepository.existsByEmailAndIdNot(dto.email(), pessoa.getId())) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("email", "O email informado ja esta em uso.")));
        }

        pessoa.setNome(dto.nome());
        pessoa.setEmail(dto.email());

        Cliente cliente = obterClienteDoUsuario(usuario);
        if (cliente != null) {
            cliente.setTelefone(dto.telefone());
            cliente.setDataNascimento(dto.dataNascimento());
        }
        return usuario;
    }

    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = obterUsuarioById(usuarioId);

        if (!Usuario.validarSenha(senhaAtual, usuario.getSenha())) {
            throw new BadRequestException("Senha atual inválida");
        }

        if (senhaAtual.equals(novaSenha)) {
            throw new BadRequestException("Nova senha não pode ser igual à senha atual");
        }

        usuario.setSenha(Usuario.gerarHash(novaSenha));
    }

    // ------------------------------------------------------------------
    // Recuperacao de senha (esqueci minha senha)
    // ------------------------------------------------------------------

    /**
     * Gera um codigo aleatorio, guarda apenas o hash dele com validade e envia o codigo por e-mail.
     * Se o e-mail nao existir, nada acontece (a resposta da API e a mesma, para nao revelar
     * quais e-mails estao cadastrados).
     *
     * @return true se um e-mail foi enviado (usado apenas para log, nunca devolvido ao cliente)
     */
    @Transactional
    public boolean solicitarRecuperacaoSenha(String email) {
        Optional<Usuario> encontrado = usuarioRepository.findByEmail(email);
        if (encontrado.isEmpty()) {
            return false;
        }
        Usuario usuario = encontrado.get();

        String codigo = gerarCodigoRecuperacao();
        usuario.setTokenRecuperacaoHash(sha256(codigo));
        usuario.setTokenRecuperacaoExpiracao(LocalDateTime.now().plusMinutes(validadeRecuperacaoMinutos));

        mailer.send(Mail.withText(usuario.getPessoa().getEmail(),
                "Recuperacao de senha - Loja de Suplementos",
                """
                Ola, %s!

                Recebemos uma solicitacao para redefinir a sua senha.
                Use o codigo abaixo em POST /auth/redefinir-senha (valido por %d minutos):

                %s

                Se voce nao fez essa solicitacao, ignore este e-mail.
                """.formatted(usuario.getPessoa().getNome(), validadeRecuperacaoMinutos, codigo)));
        return true;
    }

    @Transactional
    public Usuario redefinirSenha(String codigo, String novaSenha) {
        Usuario usuario = usuarioRepository.findByTokenRecuperacaoHash(sha256(codigo))
                .orElseThrow(() -> new BadRequestException("Codigo de recuperacao invalido ou expirado."));

        if (usuario.getTokenRecuperacaoExpiracao() == null
                || usuario.getTokenRecuperacaoExpiracao().isBefore(LocalDateTime.now())) {
            usuario.setTokenRecuperacaoHash(null);
            usuario.setTokenRecuperacaoExpiracao(null);
            throw new BadRequestException("Codigo de recuperacao invalido ou expirado.");
        }

        usuario.setSenha(Usuario.gerarHash(novaSenha));
        // o codigo so pode ser usado uma vez
        usuario.setTokenRecuperacaoHash(null);
        usuario.setTokenRecuperacaoExpiracao(null);
        return usuario;
    }

    private String gerarCodigoRecuperacao() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }

    // ------------------------------------------------------------------
    // Validacoes
    // ------------------------------------------------------------------

    private void validarLoginDisponivel(String login) {
        if (usuarioRepository.findByLogin(login).isPresent()) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("login", "Ja existe um usuario com esse login.")));
        }
    }

    private void validarDadosUnicos(String login, String cpf, String email) {
        validarLoginDisponivel(login);
        if (pessoaRepository.existsByCpf(cpf)) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("cpf", "Ja existe um cadastro com o CPF informado.")));
        }
        if (pessoaRepository.existsByEmail(email)) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("email", "Ja existe um cadastro com o email informado.")));
        }
    }
}
