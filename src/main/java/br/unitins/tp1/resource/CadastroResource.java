package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Cadastro publico de clientes do e-commerce.
 */
@Path("/cadastro")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
public class CadastroResource {

    private static final Logger LOG = Logger.getLogger(CadastroResource.class);

    @Inject
    UsuarioService usuarioService;

    @POST
    @Path("/simples")
    public Response cadastrarSimples(@Valid CadastroSimplesDTO dto) {
        // senha, CPF e e-mail nunca sao registrados no log
        LOG.infof("Cadastro simples solicitado para o login: %s", LogUtil.limpar(dto.login()));
        Usuario usuario = usuarioService.cadastrarSimples(dto);
        LOG.infof("Cliente cadastrado (simples) com usuario id: %d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(UsuarioResponseDTO.fromEntity(usuario, usuarioService.obterClienteDoUsuario(usuario)))
                .build();
    }

    @POST
    @Path("/completo")
    public Response cadastrarCompleto(@Valid CadastroCompletoDTO dto) {
        LOG.infof("Cadastro completo solicitado para o login: %s", LogUtil.limpar(dto.login()));
        LOG.debugf("Cadastro completo com %d endereco(s)", dto.enderecos().size());
        Usuario usuario = usuarioService.cadastrarCompleto(dto);
        LOG.infof("Cliente cadastrado (completo) com usuario id: %d", usuario.getId());
        return Response.status(Response.Status.CREATED)
                .entity(UsuarioResponseDTO.fromEntity(usuario, usuarioService.obterClienteDoUsuario(usuario)))
                .build();
    }
}
