package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.CriarUsuarioDTO;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.MensagemResponseDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AutenticacaoResource {

    private static final Logger LOG = Logger.getLogger(AutenticacaoResource.class);

    @Inject
    UsuarioService usuarioService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    // Login unico para administrador, funcionario e cliente: o perfil vai no token (groups)
    @POST
    @Path("/login")
    @PermitAll
    public Response login(@Valid LoginDTO loginDTO) {
        LOG.infof("Tentativa de login do usuario: %s", LogUtil.limpar(loginDTO.login()));
        Usuario usuario;
        try {
            usuario = usuarioService.autenticar(loginDTO.login(), loginDTO.senha());
        } catch (BadRequestException e) {
            // a senha nunca e registrada
            LOG.warnf("Falha de autenticacao para o login: %s", LogUtil.limpar(loginDTO.login()));
            throw e;
        }
        String token = usuarioService.gerarToken(usuario);
        LOG.infof("Login realizado com sucesso. Usuario id: %d, perfis: %s", usuario.getId(), usuario.getPerfis());

        TokenResponseDTO response = new TokenResponseDTO(
            token,
            usuario.getLogin(),
            usuario.getPerfis(),
            usuario.getId()
        );

        return Response.ok(response).build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({"ADM", "FUNCIONARIO", "CLIENTE"})
    public Response obterDadosUsuario() {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Consultando dados do usuario id: %d", usuario.getId());
        return Response.ok(UsuarioResponseDTO.fromEntity(usuario, usuarioService.obterClienteDoUsuario(usuario))).build();
    }

    // Edicao dos dados do usuario autenticado
    @PUT
    @Path("/me")
    @RolesAllowed({"ADM", "FUNCIONARIO", "CLIENTE"})
    public Response atualizarDadosUsuario(@Valid AtualizarUsuarioDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Atualizando dados do usuario id: %d", usuarioId);
        Usuario usuario = usuarioService.atualizarDados(usuarioId, dto);
        LOG.infof("Dados do usuario id: %d atualizados", usuarioId);
        return Response.ok(UsuarioResponseDTO.fromEntity(usuario, usuarioService.obterClienteDoUsuario(usuario))).build();
    }

    @PUT
    @Path("/alterar-senha")
    @RolesAllowed({"ADM", "FUNCIONARIO", "CLIENTE"})
    public Response alterarSenha(@Valid AlterarSenhaDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuario id: %d solicitou alteracao de senha", usuarioId);
        try {
            usuarioService.alterarSenha(usuarioId, dto.senhaAtual(), dto.novaSenha());
        } catch (BadRequestException e) {
            LOG.warnf("Alteracao de senha recusada para o usuario id: %d (%s)", usuarioId, e.getMessage());
            throw e;
        }
        LOG.infof("Senha do usuario id: %d alterada", usuarioId);
        return Response.ok(new MensagemResponseDTO("Senha alterada com sucesso")).build();
    }

    // Esqueci minha senha: envia um codigo por e-mail
    @POST
    @Path("/esqueci-senha")
    @PermitAll
    public Response esqueciSenha(@Valid EsqueciSenhaDTO dto) {
        // o e-mail informado nao vai para o log
        LOG.info("Solicitacao de recuperacao de senha recebida");
        try {
            boolean enviado = usuarioService.solicitarRecuperacaoSenha(dto.email());
            LOG.debugf("Recuperacao de senha: e-mail cadastrado=%s", enviado);
        } catch (RuntimeException e) {
            LOG.error("Falha ao processar a recuperacao de senha", e);
            throw e;
        }
        // mesma resposta para e-mail existente ou nao (evita descobrir e-mails cadastrados)
        return Response.accepted(new MensagemResponseDTO(
                "Se o e-mail estiver cadastrado, enviaremos um codigo para redefinir a senha.")).build();
    }

    @POST
    @Path("/redefinir-senha")
    @PermitAll
    public Response redefinirSenha(@Valid RedefinirSenhaDTO dto) {
        // o codigo de recuperacao nao vai para o log
        LOG.info("Tentativa de redefinicao de senha com codigo de recuperacao");
        Usuario usuario;
        try {
            usuario = usuarioService.redefinirSenha(dto.codigo(), dto.novaSenha());
        } catch (BadRequestException e) {
            LOG.warn("Redefinicao de senha recusada: codigo invalido ou expirado");
            throw e;
        }
        LOG.infof("Senha redefinida para o usuario id: %d", usuario.getId());
        return Response.ok(new MensagemResponseDTO("Senha redefinida com sucesso")).build();
    }

    // ADM cria contas administrativas (ex.: para um funcionario ja cadastrado)
    @POST
    @Path("/usuarios")
    @RolesAllowed("ADM")
    public Response criarUsuario(@Valid CriarUsuarioDTO dto) {
        LOG.infof("ADM criando usuario %s com perfis %s", LogUtil.limpar(dto.login()), LogUtil.limpar(dto.perfis()));
        Usuario usuario = usuarioService.criarUsuario(
                dto.login(),
                dto.senha(),
                dto.pessoaId(),
                dto.perfis());
        LOG.infof("Usuario criado com id: %d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(UsuarioResponseDTO.fromEntity(usuario, usuarioService.obterClienteDoUsuario(usuario)))
                .build();
    }
}
