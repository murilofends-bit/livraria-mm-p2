import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ItemCesta } from '../model/item-cesta';
import { PedidoService } from '../model/pedido.service';
import { PedidoApi } from '../model/pedido-api';
import { AuthService } from '../model/auth.service';

@Component({
  imports: [CommonModule],
  selector: 'app-pedido',
  styleUrl: './pedido.css',
  templateUrl: './pedido.html',
})
export class Pedido {
  validado: boolean = false;   // vira true quando clica no botão
  sucesso: boolean = false;
  mensagem: string = "";
  erro: string = "";
  resposta: string = "";
  itens: ItemCesta[] = [];
  total: number = 0;
  email: string = "";

  constructor(private pedidoService: PedidoService, private auth: AuthService, private cdr: ChangeDetectorRef) {}

  // máscara do CEP: só números, com o traço depois do 5º número
  mascaraCep(valor: string): string {
    let n = valor.replace(/\D/g, "").substring(0, 8);   // \D = tudo que não é número
    if (n.length > 5) return n.substring(0, 5) + "-" + n.substring(5);
    return n;
  }

  ngOnInit() {
    // P2: para finalizar precisa estar logado
    let cliente = this.auth.usuario();
    if (cliente == null) {
      localStorage.setItem("retorno", "pedido");   // depois do login volta para cá
      location.href = "./login";
      return;
    }
    this.email = cliente.email;

    let json = localStorage.getItem("cesta");
    if (json != null && json != undefined) {
      this.itens = JSON.parse(json);
    }

    if (this.itens.length > 0) {
      this.total = this.itens.reduce((soma, item) => soma + item.valorTotal, 0);
    } else {
      this.mensagem = "Sua cesta está vazia!";
    }
  }

  // P2: grava o pedido na API (só é chamado se todos os campos estiverem certos)
  // a API confere o estoque, baixa o estoque e devolve o número do pedido
  finalizar(cep: string, endereco: string, cidade: string, estado: string, pix: boolean, cartao: boolean) {
    this.erro = "";
    let pagamento = "Boleto";
    if (pix) pagamento = "Pix";
    if (cartao) pagamento = "Cartão de crédito";

    let pedido: PedidoApi = {
      email: this.email,
      entrega: endereco + " - " + cidade + "/" + estado + " - CEP " + cep,
      obs: "Pagamento: " + pagamento,
      itens: this.itens.map(item => ({ codigoProduto: item.produto.codigo, quantidade: item.quantidade }))
    };

    this.pedidoService.gravar(pedido).subscribe({
      next: resposta => {
        this.resposta = resposta;
        this.sucesso = true;
        localStorage.removeItem("cesta");
        this.cdr.markForCheck();
      },
      error: erro => {
        // 409 = a API recusou (ex.: estoque insuficiente) e explica o motivo
        if (erro.status == 409) {
          this.erro = erro.error;
        } else {
          this.erro = "Não foi possível finalizar o pedido. Confira se o backend está rodando.";
        }
        this.cdr.markForCheck();
      }
    });
  }
}
