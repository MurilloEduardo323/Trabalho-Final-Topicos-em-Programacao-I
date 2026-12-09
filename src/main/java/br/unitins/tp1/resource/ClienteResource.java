package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.service.ClienteService;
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

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "FUNCIONARIO"})
public class ClienteResource {

    private static final Logger LOG = Logger.getLogger(ClienteResource.class);

    @Inject
    ClienteService service;

    @GET
    public Response listar() {
        LOG.info("Listando clientes");
        return Response.ok(service.findAll().stream()
                .map(ClienteResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.infof("Buscando cliente por id: %d", id);
        return Response.ok(ClienteResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.info("Buscando clientes por nome");
        return Response.ok(service.findByNome(nome).stream()
                .map(ClienteResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid ClienteDTO dto) {
        // CPF e e-mail sao dados pessoais: nao vao para o log
        LOG.info("Inserindo cliente");
        Cliente criado = service.create(toEntity(dto));
        LOG.infof("Cliente criado com id: %d", criado.getId());
        return Response.status(Response.Status.CREATED)
                .entity(ClienteResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid ClienteDTO dto) {
        LOG.infof("Atualizando cliente id: %d", id);
        service.update(id, toEntity(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo cliente id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Cliente toEntity(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setPessoa(criarPessoa(dto.nome(), dto.cpf(), dto.email(), dto.pessoaId()));
        cliente.setTelefone(dto.telefone());
        cliente.setDataNascimento(dto.dataNascimento());
        return cliente;
    }

    private Pessoa criarPessoa(String nome, String cpf, String email, Long pessoaId) {
        Pessoa pessoa = new Pessoa();
        pessoa.setId(pessoaId);
        pessoa.setNome(nome);
        pessoa.setCpf(cpf);
        pessoa.setEmail(email);
        return pessoa;
    }
}
