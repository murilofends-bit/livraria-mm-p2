package br.com.livrariamm.controller;

import br.com.livrariamm.model.Produto;
import br.com.livrariamm.repository.ProdutoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produto")
public class ProdutoController {

    private final ProdutoRepository repo;

    public ProdutoController(ProdutoRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Produto> listar() {
        return repo.findAll(Sort.by("codigo"));
    }

    @GetMapping("/{codigo}")
    public Produto carregar(@PathVariable int codigo) {
        return repo.findById(codigo).orElse(Produto.vazio());
    }

    @PostMapping
    @Transactional
    public String gravar(@RequestBody Produto obj) {
        Produto novo = new Produto();
        copiar(obj, novo);
        repo.save(novo);
        return "Produto cadastrado com sucesso! Código: " + novo.getCodigo();
    }

    @PutMapping
    @Transactional
    public String alterar(@RequestBody Produto obj) {
        Produto atual = obj.getCodigo() == null ? null : repo.findById(obj.getCodigo()).orElse(null);
        if (atual == null) {
            return "Produto não existe!";
        }
        copiar(obj, atual);
        repo.save(atual);
        return "Produto alterado com sucesso!";
    }

    @DeleteMapping("/{codigo}")
    @Transactional
    public String remover(@PathVariable int codigo) {
        if (!repo.existsById(codigo)) {
            return "Produto não existe!";
        }
        repo.deleteById(codigo);
        return "Produto removido com sucesso!";
    }

    private void copiar(Produto origem, Produto destino) {
        destino.setNome(origem.getNome());
        destino.setAutor(origem.getAutor());
        destino.setDescritivo(origem.getDescritivo());
        destino.setValor(origem.getValor());
        destino.setValorPromo(origem.getValorPromo());
        destino.setEstoque(Math.max(0, origem.getEstoque()));
        destino.setDestaque(origem.getDestaque());
    }
}
