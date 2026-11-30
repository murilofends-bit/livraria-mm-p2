import { Component } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-barrabusca',
  styleUrl: './barrabusca.css',
  templateUrl: './barrabusca.html',
})
export class Barrabusca {

  // guarda o texto no localStorage e abre a página de resultado
  buscar(texto: string) {
    if (texto != "") {
      localStorage.setItem("busca", texto);
      location.href = "./resultado-busca";
    }
  }
}
