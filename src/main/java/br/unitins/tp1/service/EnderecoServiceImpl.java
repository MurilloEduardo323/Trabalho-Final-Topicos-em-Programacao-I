package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.model.Classificacao;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.MunicipioRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    @Inject
    EnderecoRepository repository;

    @Inject
    MunicipioRepository municipioRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Override
    public List<Endereco> listarDoUsuario(Long usuarioId) {
        return repository.findByPessoa(obterPessoa(usuarioId).getId());
    }

    @Override
    @Transactional
    public Endereco adicionar(Long usuarioId, EnderecoDTO dto) {
        Pessoa pessoa = obterPessoa(usuarioId);
        Endereco endereco = montarEndereco(dto);
        pessoa.adicionarEndereco(endereco);
        repository.persist(endereco);
        return endereco;
    }

    @Override
    @Transactional
    public Endereco atualizar(Long usuarioId, Long enderecoId, EnderecoDTO dto) {
        Endereco endereco = obterDoUsuario(usuarioId, enderecoId);
        Endereco dados = montarEndereco(dto);
        endereco.setLogradouro(dados.getLogradouro());
        endereco.setNumero(dados.getNumero());
        endereco.setComplemento(dados.getComplemento());
        endereco.setBairro(dados.getBairro());
        endereco.setCep(dados.getCep());
        endereco.setMunicipio(dados.getMunicipio());
        endereco.setClassificacao(dados.getClassificacao());
        return endereco;
    }

    @Override
    @Transactional
    public void remover(Long usuarioId, Long enderecoId) {
        Endereco endereco = obterDoUsuario(usuarioId, enderecoId);
        // orphanRemoval em Pessoa.enderecos remove o registro
        endereco.getPessoa().getEnderecos().remove(endereco);
    }

    @Override
    public Endereco montarEndereco(EnderecoDTO dto) {
        // carrega o estado junto: o DTO de resposta usa a sigla da UF depois da transacao
        Municipio municipio = municipioRepository.findByIdComEstado(dto.idMunicipio());
        if (municipio == null) {
            throw new BadRequestException("Municipio informado nao encontrado.");
        }
        Endereco endereco = new Endereco();
        endereco.setLogradouro(dto.logradouro());
        endereco.setNumero(dto.numero());
        endereco.setComplemento(dto.complemento());
        endereco.setBairro(dto.bairro());
        endereco.setCep(dto.cep());
        endereco.setMunicipio(municipio);
        endereco.setClassificacao(dto.idClassificacao() == null
                ? Classificacao.CASA
                : Classificacao.fromId(dto.idClassificacao()));
        return endereco;
    }

    /**
     * So devolve o endereco se ele pertencer ao usuario autenticado.
     * Endereco de outra pessoa responde 404 para nao revelar que ele existe.
     */
    private Endereco obterDoUsuario(Long usuarioId, Long enderecoId) {
        Pessoa pessoa = obterPessoa(usuarioId);
        Endereco endereco = repository.findById(enderecoId);
        if (endereco == null || !endereco.getPessoa().getId().equals(pessoa.getId())) {
            throw new NotFoundException("Endereco nao encontrado.");
        }
        return endereco;
    }

    private Pessoa obterPessoa(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null) {
            throw new NotFoundException("Usuario nao encontrado.");
        }
        return usuario.getPessoa();
    }
}
