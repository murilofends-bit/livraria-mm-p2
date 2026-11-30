import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../model/auth.service';

@Component({
  imports: [CommonModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  validado: boolean = false;   // vira true quando clica no botão
  mensagem: string = "";

  constructor(private auth: AuthService, private cdr: ChangeDetectorRef) {}

  // P2: confere e-mail e senha no banco (só é chamado se a validação do HTML5 passar)
  entrar(email: string, senha: string) {
    this.mensagem = "";
    this.auth.entrar(email, senha).subscribe({
      next: sucesso => {
        if (sucesso) {
          // se veio do "Finalizar" da cesta, volta para o pedido
          let retorno = localStorage.getItem("retorno");
          localStorage.removeItem("retorno");
          location.href = retorno != null ? "./" + retorno : "./vitrine";
        } else {
          this.mensagem = "E-mail ou senha inválidos!";
          this.cdr.markForCheck();
        }
      },
      error: () => {
        this.mensagem = "Não foi possível entrar. Confira se o backend está rodando.";
        this.cdr.markForCheck();
      }
    });
  }
}
