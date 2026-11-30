import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ClienteService } from '../model/cliente.service';

@Component({
  imports: [CommonModule],
  selector: 'app-reenvio',
  styleUrl: './reenvio.css',
  templateUrl: './reenvio.html',
})
export class Reenvio {
  validado: boolean = false;   // vira true quando clica no botão
  sucesso: boolean = false;
  mensagem: string = "";

  constructor(private clienteService: ClienteService, private cdr: ChangeDetectorRef) {}

  // P2: a API gera uma senha temporária (como não enviamos e-mail, ela aparece na tela)
  enviar(email: string) {
    this.clienteService.resetarSenha(email).subscribe({
      next: resposta => {
        this.mensagem = resposta;
        this.sucesso = resposta.includes("Senha temporária definida!");
        this.cdr.markForCheck();
      },
      error: () => {
        this.mensagem = "Não foi possível gerar a senha. Confira se o backend está rodando.";
        this.sucesso = false;
        this.cdr.markForCheck();
      }
    });
  }
}
