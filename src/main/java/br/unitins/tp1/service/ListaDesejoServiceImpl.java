package br.unitins.tp1.service;

import java.util.Comparator;
import java.util.List;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Produto;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.ProdutoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejoServiceImpl implements ListaDesejoService {

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    ProdutoRepository produtoRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public List<Produto> listar(Long usuarioId) {
        return ordenar(obterCliente(usuarioId));
    }

    @Override
    @Transactional
    public List<Produto> adicionar(Long usuarioId, Long produtoId) {
        Cliente cliente = obterCliente(usuarioId);
        Produto produto = produtoRepository.findById(produtoId);
        if (produto == null || !Boolean.TRUE.equals(produto.getAtivo())) {
            throw new NotFoundException("Produto nao encontrado.");
        }
        // Set: adicionar o mesmo produto duas vezes nao duplica
        cliente.getListaDesejos().add(produto);
        return ordenar(cliente);
    }

    @Override
    @Transactional
    public void remover(Long usuarioId, Long produtoId) {
        Cliente cliente = obterCliente(usuarioId);
        boolean removido = cliente.getListaDesejos().removeIf(produto -> produto.getId().equals(produtoId));
        if (!removido) {
            throw new NotFoundException("Produto nao esta na lista de desejos.");
        }
    }

    private List<Produto> ordenar(Cliente cliente) {
        return cliente.getListaDesejos().stream()
                .sorted(Comparator.comparing(Produto::getNome))
                .toList();
    }

    private Cliente obterCliente(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null) {
            throw new NotFoundException("Usuario nao encontrado.");
        }
        return clienteRepository.findByPessoa(usuario.getPessoa().getId())
                .orElseThrow(() -> new NotFoundException("Cliente nao encontrado para o usuario autenticado."));
    }
}
