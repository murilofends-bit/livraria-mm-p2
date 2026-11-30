import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Produto } from '../model/produto';
import { ItemCesta } from '../model/item-cesta';
import { ProdutoService } from '../model/produto.service';

@Component({
  imports: [CommonModule],
  selector: 'app-vitrine',
  styleUrl: './vitrine.css',
  templateUrl: './vitrine.html',
})
export class Vitrine {
  lista: Produto[] = [];
  mensagem: string = "";

  constructor(private produtoService: ProdutoService, private cdr: ChangeDetectorRef) {}

  // P2: os livros agora vêm do banco de dados, pela API
  ngOnInit() {
    this.produtoService.listarTodos().subscribe({
      next: resposta => {
        this.lista = resposta;
        this.cdr.markForCheck();   // avisa o Angular para atualizar a tela
      },
      error: () => {
        this.mensagem = "Não foi possível carregar os livros. Confira se o backend está rodando.";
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
