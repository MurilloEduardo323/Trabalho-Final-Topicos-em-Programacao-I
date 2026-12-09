package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.exception.ViolationDetail;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.repository.MarcaRepository;
import br.unitins.tp1.repository.ProdutoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class MarcaServiceImpl implements MarcaService {

    @Inject
    MarcaRepository repository;

    @Inject
    ProdutoRepository produtoRepository;

    @Override
    @Transactional
    public Marca create(Marca marca) {
        validarNomeDuplicado(marca.getNome(), null);
        repository.persist(marca);
        return marca;
    }

    @Override
    @Transactional
    public void update(Long id, Marca marca) {
        Marca marcaExistente = findById(id);
        validarNomeDuplicado(marca.getNome(), id);
        marcaExistente.setNome(marca.getNome());
        marcaExistente.setPaisOrigem(marca.getPaisOrigem());
        marcaExistente.setSite(marca.getSite());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (produtoRepository.countByMarca(id) > 0) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "A marca possui produtos cadastrados e nao pode ser excluida.",
                    null);
        }
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Marca nao encontrada.");
        }
    }

    @Override
    public Marca findById(Long id) {
        Marca marca = repository.findById(id);
        if (marca == null) {
            throw new NotFoundException("Marca nao encontrada.");
        }
        return marca;
    }

    @Override
    public List<Marca> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Marca> findAll() {
        return repository.listAll();
    }

    private void validarNomeDuplicado(String nome, Long idIgnorado) {
        boolean duplicado = idIgnorado == null
                ? repository.existsByNome(nome)
                : repository.existsByNomeAndIdNot(nome, idIgnorado);

        if (duplicado) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("nome", "Ja existe uma marca cadastrada com o nome informado.")));
        }
    }
}
