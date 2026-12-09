package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.ItemPedidoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.EnderecoEntrega;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.Produto;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.PedidoRepository;
import br.unitins.tp1.repository.ProdutoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    @Inject
    PedidoRepository repository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    ProdutoRepository produtoRepository;

    @Inject
    EnderecoRepository enderecoRepository;

    @Override
    @Transactional
    public Pedido criar(Long compradorId, CriarPedidoDTO dto) {
        Usuario comprador = usuarioRepository.findById(compradorId);
        if (comprador == null) {
            throw new NotFoundException("Comprador nao encontrado.");
        }

        // o endereco de entrega precisa ser do proprio comprador
        Endereco endereco = enderecoRepository.findById(dto.enderecoId());
        if (endereco == null || !endereco.getPessoa().getId().equals(comprador.getPessoa().getId())) {
            throw new NotFoundException("Endereco de entrega nao encontrado.");
        }

        Pedido pedido = new Pedido();
        pedido.setNumero("PED-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setComprador(comprador);
        pedido.setEnderecoEntrega(EnderecoEntrega.fromEndereco(endereco));

        Set<Long> produtosInformados = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedidoDTO itemDTO : dto.itens()) {
            if (!produtosInformados.add(itemDTO.produtoId())) {
                throw new BadRequestException("Um produto nao pode aparecer duas vezes no mesmo pedido.");
            }
            Produto produto = produtoRepository.findById(itemDTO.produtoId());
            if (produto == null) {
                throw new NotFoundException("Produto nao encontrado: " + itemDTO.produtoId());
            }
            if (!Boolean.TRUE.equals(produto.getAtivo())) {
                throw conflito("O produto " + produto.getNome() + " nao esta disponivel.");
            }
            if (produto.getEstoque() < itemDTO.quantidade()) {
                throw conflito("Estoque insuficiente para o produto " + produto.getNome()
                        + ". Quantidade disponivel: " + produto.getEstoque() + ".");
            }

            // reserva o estoque (o @Version do produto evita venda duplicada em acessos simultaneos)
            produto.setEstoque(produto.getEstoque() - itemDTO.quantidade());

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemDTO.quantidade());
            item.setValorUnitario(produto.getPreco());
            pedido.adicionarItem(item);
            total = total.add(item.getSubtotal());
        }

        pedido.setValorTotal(total);
        Pagamento pagamento = new Pagamento();
        pagamento.setValor(total);
        pagamento.setForma(dto.formaPagamento());
        pagamento.setStatus(StatusPagamento.PENDENTE);
        pedido.setPagamento(pagamento);
        repository.persist(pedido);
        // forca o UPDATE do estoque aqui: se outro pedido alterou o mesmo produto ao mesmo tempo,
        // o @Version gera OptimisticLockException, tratada pelo mapper como 409
        repository.flush();
        return pedido;
    }

    @Override
    public Pedido buscarVisivel(Long pedidoId, Long usuarioId, boolean podeGerenciar) {
        Pedido pedido = obter(pedidoId);
        if (!podeGerenciar && !pedido.getComprador().getId().equals(usuarioId)) {
            throw new NotFoundException("Pedido nao encontrado.");
        }
        return pedido;
    }

    @Override
    public List<Pedido> listarDoComprador(Long compradorId) {
        return repository.findByComprador(compradorId);
    }

    @Override
    public List<Pedido> listarTodos(StatusPedido status) {
        return status == null
                ? repository.findAllWithDetails()
                : repository.findByStatus(status);
    }

    @Override
    @Transactional
    public Pedido cancelar(Long pedidoId, Long usuarioId, boolean podeGerenciar) {
        Pedido pedido = buscarVisivel(pedidoId, usuarioId, podeGerenciar);
        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw conflito("Somente pedidos abertos podem ser cancelados.");
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.devolverEstoque();
        repository.flush();
        return pedido;
    }

    public Pedido obter(Long id) {
        Pedido pedido = repository.findByIdWithDetails(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado.");
        }
        return pedido;
    }

    private BusinessValidationException conflito(String mensagem) {
        return new BusinessValidationException(Response.Status.CONFLICT, mensagem, null);
    }
}
