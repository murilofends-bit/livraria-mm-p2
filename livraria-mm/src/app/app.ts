import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { Barrabusca } from './barrabusca/barrabusca';
import { ItemCesta } from './model/item-cesta';
import { AuthService } from './model/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, CommonModule, Barrabusca],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  quantidade: number = 0;
  nome: string = "";   // nome do cliente logado (P2)

  constructor(private auth: AuthService) {}

  // soma a quantidade de livros da cesta para mostrar no menu
  ngOnInit() {
    let json = localStorage.getItem("cesta");
    if (json != null && json != undefined) {
      let itens: ItemCesta[] = JSON.parse(json);
      this.quantidade = itens.reduce((soma, item) => soma + item.quantidade, 0);
    }

    // P2: cliente logado fica guardado no localStorage "cliente"
    let cliente = this.auth.usuario();
    if (cliente != null) {
      this.nome = cliente.nome.split(" ")[0];
    }
  }

  sair() {
    this.auth.sair();
    location.href = "./vitrine";
  }
}
