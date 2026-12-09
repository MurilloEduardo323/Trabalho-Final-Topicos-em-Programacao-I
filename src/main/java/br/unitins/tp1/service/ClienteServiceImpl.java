package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.exception.ViolationDetail;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.PessoaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class ClienteServiceImpl implements ClienteService {

    @Inject
    ClienteRepository repository;

    @Inject
    PessoaRepository pessoaRepository;

    @Override
    @Transactional
    public Cliente create(Cliente cliente) {
        Pessoa pessoa = resolverPessoa(cliente.getPessoa());
        if (pessoa.getId() != null && repository.findByPessoa(pessoa.getId()).isPresent()) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "A pessoa informada ja esta cadastrada como cliente.", null);
        }
        cliente.setPessoa(pessoa);
        repository.persist(cliente);
        return cliente;
    }

    @Override
    @Transactional
    public void update(Long id, Cliente cliente) {
        Cliente novoCliente = repository.findById(id);
        if (novoCliente == null) {
            throw new NotFoundException("Cliente nao encontrado.");
        }
        Pessoa pessoa;
        if (cliente.getPessoa().getId() == null) {
            pessoa = novoCliente.getPessoa();
            validarDadosPessoais(cliente.getPessoa().getCpf(), cliente.getPessoa().getEmail(), pessoa.getId());
            pessoa.setNome(cliente.getPessoa().getNome());
            pessoa.setCpf(cliente.getPessoa().getCpf());
            pessoa.setEmail(cliente.getPessoa().getEmail());
        } else {
            pessoa = resolverPessoa(cliente.getPessoa());
        }
        novoCliente.setPessoa(pessoa);
        novoCliente.setTelefone(cliente.getTelefone());
        novoCliente.setDataNascimento(cliente.getDataNascimento());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Cliente nao encontrado.");
        }
    }

    @Override
    public Cliente findById(Long id) {
        Cliente cliente = repository.findById(id);
        if (cliente == null) {
            throw new NotFoundException("Cliente nao encontrado.");
        }
        return cliente;
    }

    @Override
    public List<Cliente> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Cliente> findAll() {
        return repository.listAll();
    }

    private Pessoa resolverPessoa(Pessoa pessoa) {
        if (pessoa.getId() == null) {
            validarDadosPessoais(pessoa.getCpf(), pessoa.getEmail(), null);
            return pessoa;
        }

        Pessoa pessoaExistente = pessoaRepository.findById(pessoa.getId());
        if (pessoaExistente == null) {
            throw new NotFoundException("Pessoa nao encontrada.");
        }
        return pessoaExistente;
    }

    private void validarDadosPessoais(String cpf, String email, Long pessoaIgnorada) {
        boolean cpfDuplicado = pessoaIgnorada == null
                ? pessoaRepository.existsByCpf(cpf)
                : pessoaRepository.existsByCpfAndIdNot(cpf, pessoaIgnorada);
        if (cpfDuplicado) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("cpf", "Ja existe uma pessoa cadastrada com o CPF informado.")));
        }
        boolean emailDuplicado = pessoaIgnorada == null
                ? pessoaRepository.existsByEmail(email)
                : pessoaRepository.existsByEmailAndIdNot(email, pessoaIgnorada);
        if (emailDuplicado) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("email", "Ja existe uma pessoa cadastrada com o email informado.")));
        }
    }
}
