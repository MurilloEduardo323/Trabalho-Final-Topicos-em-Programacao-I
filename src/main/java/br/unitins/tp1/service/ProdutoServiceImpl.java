package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.model.Produto;
import br.unitins.tp1.model.TipoProteina;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.ItemPedidoRepository;
import br.unitins.tp1.repository.MarcaRepository;
import br.unitins.tp1.repository.ProdutoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class ProdutoServiceImpl implements ProdutoService {

    @Inject
    ProdutoRepository repository;

    @Inject
    MarcaRepository marcaRepository;

    @Inject
    ItemPedidoRepository itemPedidoRepository;

    @Inject
    ClienteRepository clienteRepository;

    @Override
    @Transactional
    public Produto create(Produto produto, Long idMarca) {
        produto.setId(null);
        produto.setMarca(buscarMarca(idMarca));
        produto.setAtivo(produto.getAtivo() == null ? true : produto.getAtivo());
        repository.persist(produto);
        return produto;
    }

    @Override
    @Transactional
    public Produto update(Long id, Produto produto, Long idMarca) {
        Produto existente = findById(id);
        existente.setNome(produto.getNome());
        existente.setDescricao(produto.getDescricao());
        existente.setPreco(produto.getPreco());
        existente.setEstoque(produto.getEstoque());
        existente.setPesoGramas(produto.getPesoGramas());
        existente.setSabor(produto.getSabor());
        existente.setDoseGramas(produto.getDoseGramas());
        existente.setProteinaPorDose(produto.getProteinaPorDose());
        existente.setTipoProteina(produto.getTipoProteina());
        existente.setMarca(buscarMarca(idMarca));
        if (produto.getAtivo() != null) {
            existente.setAtivo(produto.getAtivo());
        }
        return existente;
    }

    @Override
    @Transactional
    public Produto alterarAtivo(Long id, boolean ativo) {
        Produto produto = findById(id);
        produto.setAtivo(ativo);
        return produto;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Produto produto = findById(id);
        if (itemPedidoRepository.countByProduto(id) > 0) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "O produto ja foi vendido e nao pode ser excluido. Inative-o pelo PATCH /produtos/{id}/ativo.",
                    null);
        }
        // remove o produto das listas de desejos antes de excluir
        for (Cliente cliente : clienteRepository.findComProdutoNaListaDesejos(id)) {
            cliente.getListaDesejos().remove(produto);
        }
        repository.delete(produto);
    }

    @Override
    public Produto findById(Long id) {
        Produto produto = repository.findById(id);
        if (produto == null) {
            throw new NotFoundException("Produto nao encontrado.");
        }
        return produto;
    }

    @Override
    public List<Produto> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Produto> findAll() {
        return repository.listAll();
    }

    @Override
    public List<Produto> buscarVitrine(String nome, TipoProteina tipo, Long idMarca, String sabor) {
        return repository.buscarVitrine(nome, tipo, idMarca, sabor);
    }

    @Override
    public Produto findVitrineById(Long id) {
        Produto produto = repository.findById(id);
        // produto inativo nao aparece para o cliente
        if (produto == null || !Boolean.TRUE.equals(produto.getAtivo())) {
            throw new NotFoundException("Produto nao encontrado.");
        }
        return produto;
    }

    private Marca buscarMarca(Long idMarca) {
        Marca marca = marcaRepository.findById(idMarca);
        if (marca == null) {
            throw new BadRequestException("Marca informada nao encontrada.");
        }
        return marca;
    }
}
