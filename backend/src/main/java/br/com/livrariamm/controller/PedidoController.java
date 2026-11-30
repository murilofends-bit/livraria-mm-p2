package br.com.livrariamm.controller;

import br.com.livrariamm.model.ItemPedido;
import br.com.livrariamm.model.Pedido;
import br.com.livrariamm.model.Produto;
import br.com.livrariamm.repository.PedidoRepository;
import br.com.livrariamm.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/pedido")
public class PedidoController {

    private final PedidoRepository repo;
    private final ProdutoRepository produtos;

    public PedidoController(PedidoRepository repo, ProdutoRepository produtos) {
        this.repo = repo;
        this.produtos = produtos;
    }

    @GetMapping("/{codigo}")
    public Pedido carregar(@PathVariable int codigo) {
        return repo.findById(codigo).orElse(Pedido.vazio());
    }

    /**
     * Finaliza a compra: confere o estoque de cada livro, baixa o estoque e grava o pedido.
     * Se algum livro não tiver estoque, nada é gravado (rollback) e a resposta é 409.
     * O preço é sempre o do banco, não o que veio do navegador.
     */
    @PostMapping
    @Transactional
    public String gravar(@RequestBody Pedido obj) {
        if (obj.getItens() == null || obj.getItens().isEmpty()) {
            throw new EstoqueInsuficienteException("O pedido não tem itens!");
        }

        Pedido pedido = new Pedido();
        pedido.setEmail(obj.getEmail());
        pedido.setEntrega(obj.getEntrega());
        pedido.setObs(obj.getObs());
        pedido.setDataPedido(LocalDateTime.now());

        double total = 0;
        for (ItemPedido recebido : obj.getItens()) {
            Produto livro = produtos.findById(recebido.getCodigoProduto()).orElse(null);
            if (livro == null) {
                throw new EstoqueInsuficienteException("O livro de código " + recebido.getCodigoProduto() + " não existe!");
            }
            int qtd = recebido.getQuantidade();
            if (qtd <= 0) {
                throw new EstoqueInsuficienteException("Quantidade inválida para " + livro.getNome() + "!");
            }
            if (livro.getEstoque() < qtd) {
                throw new EstoqueInsuficienteException("Estoque insuficiente: " + livro.getNome()
                        + ". Disponível: " + livro.getEstoque() + ".");
            }
            livro.setEstoque(livro.getEstoque() - qtd);
            produtos.save(livro);

            ItemPedido item = new ItemPedido();
            item.setCodigoProduto(livro.getCodigo());
            item.setNome(livro.getNome());
            item.setQuantidade(qtd);
            item.setValorUnitario(livro.precoVenda());
            item.setValorTotal(livro.precoVenda() * qtd);
            item.setPedido(pedido);
            pedido.getItens().add(item);
            total += item.getValorTotal();
        }

        pedido.setValorTotal(Math.round(total * 100) / 100.0);
        repo.save(pedido);
        return "Pedido gravado com sucesso! Número do pedido: " + pedido.getCodigoPedido();
    }

    /** Altera só a entrega e as observações (itens e valores não mudam). */
    @PutMapping
    @Transactional
    public String alterar(@RequestBody Pedido obj) {
        Pedido atual = obj.getCodigoPedido() == null ? null : repo.findById(obj.getCodigoPedido()).orElse(null);
        if (atual == null) {
            return "Pedido não encontrado!";
        }
        atual.setEntrega(obj.getEntrega());
        atual.setObs(obj.getObs());
        repo.save(atual);
        return "Pedido alterado com sucesso!";
    }

    /** Excluir (cancelar) um pedido devolve os livros para o estoque. */
    @DeleteMapping("/{codigo}")
    @Transactional
    public String remover(@PathVariable int codigo) {
        Pedido pedido = repo.findById(codigo).orElse(null);
        if (pedido == null) {
            return "Pedido não encontrado!";
        }
        for (ItemPedido item : pedido.getItens()) {
            Produto livro = produtos.findById(item.getCodigoProduto()).orElse(null);
            if (livro != null) {
                livro.setEstoque(livro.getEstoque() + item.getQuantidade());
                produtos.save(livro);
            }
        }
        repo.delete(pedido);
        return "Pedido removido com sucesso! Os livros voltaram para o estoque.";
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ResponseEntity<String> semEstoque(EstoqueInsuficienteException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }
}
