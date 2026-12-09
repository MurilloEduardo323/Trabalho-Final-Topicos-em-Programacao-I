package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.exception.ViolationDetail;
import br.unitins.tp1.model.Funcionario;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.repository.FuncionarioRepository;
import br.unitins.tp1.repository.PessoaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class FuncionarioServiceImpl implements FuncionarioService {

    @Inject
    FuncionarioRepository repository;

    @Inject
    PessoaRepository pessoaRepository;

    @Override
    @Transactional
    public Funcionario create(Funcionario funcionario) {
        validarMatriculaDuplicada(funcionario.getMatricula(), null);
        funcionario.setPessoa(resolverPessoa(funcionario.getPessoa()));
        repository.persist(funcionario);
        return funcionario;
    }

    @Override
    @Transactional
    public void update(Long id, Funcionario funcionario) {
        Funcionario novoFuncionario = repository.findById(id);
        if (novoFuncionario == null) {
            throw new NotFoundException("Funcionario nao encontrado.");
        }
        validarMatriculaDuplicada(funcionario.getMatricula(), id);
        Pessoa pessoa;
        if (funcionario.getPessoa().getId() == null) {
            pessoa = novoFuncionario.getPessoa();
            validarDadosPessoais(funcionario.getPessoa().getCpf(), funcionario.getPessoa().getEmail(), pessoa.getId());
            pessoa.setNome(funcionario.getPessoa().getNome());
            pessoa.setCpf(funcionario.getPessoa().getCpf());
            pessoa.setEmail(funcionario.getPessoa().getEmail());
        } else {
            pessoa = resolverPessoa(funcionario.getPessoa());
        }
        novoFuncionario.setPessoa(pessoa);
        novoFuncionario.setMatricula(funcionario.getMatricula());
        novoFuncionario.setCargo(funcionario.getCargo());
        novoFuncionario.setDataAdmissao(funcionario.getDataAdmissao());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Funcionario nao encontrado.");
        }
    }

    @Override
    public Funcionario findById(Long id) {
        Funcionario funcionario = repository.findById(id);
        if (funcionario == null) {
            throw new NotFoundException("Funcionario nao encontrado.");
        }
        return funcionario;
    }

    @Override
    public List<Funcionario> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Funcionario> findAll() {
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

    private void validarMatriculaDuplicada(String matricula, Long idIgnorado) {
        boolean duplicada = idIgnorado == null
                ? repository.existsByMatricula(matricula)
                : repository.existsByMatriculaAndIdNot(matricula, idIgnorado);
        if (duplicada) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("matricula", "Ja existe um funcionario com a matricula informada.")));
        }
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
