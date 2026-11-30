import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Produto } from '../model/produto';
import { ItemCesta } from '../model/item-cesta';
import { ProdutoService } from '../model/produto.service';

@Component({
  imports: [CommonModule],
  selector: 'app-detalhe',
  styleUrl: './detalhe.css',
  templateUrl: './detalhe.html',
})
export class Detalhe {
  mensagem: string = "";
  obj: Produto = new Produto();

  constructor(private produtoService: ProdutoService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    let json = localStorage.getItem("produto");
    if (json != null) {
      this.obj = JSON.parse(json);
      // P2: busca o livro de novo na API para mostrar o estoque atualizado
      this.produtoService.carregar(this.obj.codigo).subscribe(resposta => {
        if (resposta.codigo > 0) {
          this.obj = resposta;
        } else {
          this.mensagem = "Produto não encontrado!";
        }
        this.cdr.markForCheck();
      });
    } else {
      this.mensagem = "Produto não encontrado!";
    }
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
