import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Produto } from '../model/produto';
import { ItemCesta } from '../model/item-cesta';
import { ProdutoService } from '../model/produto.service';

@Component({
  imports: [CommonModule],
  selector: 'app-resultado-busca',
  styleUrl: './resultado-busca.css',
  templateUrl: './resultado-busca.html',
})
export class ResultadoBusca {
  mensagem: string = "";
  busca: string = "";
  lista: Produto[] = [];

  constructor(private produtoService: ProdutoService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    let texto = localStorage.getItem("busca");
    if (texto != null) {
      this.busca = texto;
    }
    // P2: busca todos os livros na API e depois filtra
    this.produtoService.listarTodos().subscribe({
      next: todos => {
        // NOVO (fora do material): filter, includes e toLowerCase
        // filter = pega só os livros cujo nome ou autor contém o texto buscado
        this.lista = todos.filter(p => p.nome.toLowerCase().includes(this.busca.toLowerCase())
                                    || p.autor.toLowerCase().includes(this.busca.toLowerCase()));
        if (this.lista.length == 0) {
          this.mensagem = "Nenhum livro encontrado!";
        }
        this.cdr.markForCheck();
      },
      error: () => {
        this.mensagem = "Não foi possível buscar os livros. Confira se o backend está rodando.";
        this.cdr.markForCheck();
      }
    });
  }

  mostrarDetalhe(obj: Produto) {
    localStorage.setItem("produto", JSON.stringify(obj));
    location.href = "./detalhe";
  }

  adicionarCesta(obj: Produto) {
    let json = localStorage.getItem("cesta");
    let cesta: ItemCesta[] = [];
    // se a cesta ja existir carrega com os itens atuais
    if (json != null && json != undefined) {
      cesta = JSON.parse(json);
    }
    let existente = cesta.find(i => i.produto.codigo === obj.codigo);
    if (existente) {
      // produto ja existe na cesta: ADICIONA +1
      if (existente.quantidade < obj.estoque) {
        existente.quantidade++;
        existente.valorTotal = existente.valorUnitario * existente.quantidade;
      }
    } else {
      let item: ItemCesta = new ItemCesta(obj);
      cesta.push(item);
    }
    localStorage.setItem("cesta", JSON.stringify(cesta));
    location.href = "./cesta";
  }
}
