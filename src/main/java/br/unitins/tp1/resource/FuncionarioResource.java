package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.FuncionarioDTO;
import br.unitins.tp1.dto.FuncionarioResponseDTO;
import br.unitins.tp1.model.Funcionario;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.service.FuncionarioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/funcionarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM"})
public class FuncionarioResource {

    private static final Logger LOG = Logger.getLogger(FuncionarioResource.class);

    @Inject
    FuncionarioService service;

    @GET
    public Response listar() {
        LOG.info("Listando funcionarios");
        return Response.ok(service.findAll().stream()
                .map(FuncionarioResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.infof("Buscando funcionario por id: %d", id);
        return Response.ok(FuncionarioResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.info("Buscando funcionarios por nome");
        return Response.ok(service.findByNome(nome).stream()
                .map(FuncionarioResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid FuncionarioDTO dto) {
        LOG.infof("Inserindo funcionario com matricula: %s", LogUtil.limpar(dto.matricula()));
        Funcionario criado = service.create(toEntity(dto));
        LOG.infof("Funcionario criado com id: %d", criado.getId());
        return Response.status(Response.Status.CREATED)
                .entity(FuncionarioResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid FuncionarioDTO dto) {
        LOG.infof("Atualizando funcionario id: %d", id);
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo funcionario id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Funcionario toEntity(FuncionarioDTO dto) {
        Funcionario funcionario = new Funcionario();
        Pessoa pessoa = new Pessoa();
        pessoa.setId(dto.pessoaId());
        pessoa.setNome(dto.nome());
        pessoa.setCpf(dto.cpf());
        pessoa.setEmail(dto.email());
        funcionario.setPessoa(pessoa);
        funcionario.setMatricula(dto.matricula());
        funcionario.setCargo(dto.cargo());
        funcionario.setDataAdmissao(dto.dataAdmissao());
        return funcionario;
    }
}
