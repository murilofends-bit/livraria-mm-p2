import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Cliente } from '../model/cliente';
import { ClienteService } from '../model/cliente.service';

@Component({
  imports: [CommonModule],
  selector: 'app-cadastro',
  styleUrl: './cadastro.css',
  templateUrl: './cadastro.html',
})
export class Cadastro {
  validado: boolean = false;   // vira true quando clica no botão
  sucesso: boolean = false;
  mensagem: string = "";

  constructor(private clienteService: ClienteService, private cdr: ChangeDetectorRef) {}

  // máscaras: deixam só os números e colocam pontos, traço e parênteses enquanto digita
  mascaraCpf(valor: string): string {
    let n = valor.replace(/\D/g, "").substring(0, 11);   // \D = tudo que não é número
    if (n.length > 9) return n.substring(0, 3) + "." + n.substring(3, 6) + "." + n.substring(6, 9) + "-" + n.substring(9);
    if (n.length > 6) return n.substring(0, 3) + "." + n.substring(3, 6) + "." + n.substring(6);
    if (n.length > 3) return n.substring(0, 3) + "." + n.substring(3);
    return n;
  }

  mascaraTelefone(valor: string): string {
    let n = valor.replace(/\D/g, "").substring(0, 11);
    if (n.length == 11) return "(" + n.substring(0, 2) + ") " + n.substring(2, 7) + "-" + n.substring(7);   // celular
    if (n.length > 6) return "(" + n.substring(0, 2) + ") " + n.substring(2, 6) + "-" + n.substring(6);     // fixo
    if (n.length > 2) return "(" + n.substring(0, 2) + ") " + n.substring(2);
    if (n.length > 0) return "(" + n;
    return n;
  }

  // P2: grava o cliente no banco (só é chamado se a validação do HTML5 passar)
  cadastrar(nome: string, email: string, senha: string, confirma: string, cpf: string, telefone: string) {
    this.mensagem = "";
    if (senha != confirma) {
      this.mensagem = "As senhas não conferem!";
      return;
    }

    let cliente: Cliente = new Cliente();
    cliente.nome = nome;
    cliente.email = email;
    cliente.senha = senha;
    cliente.cpf = cpf;
    cliente.telefone = telefone;

    this.clienteService.gravar(cliente).subscribe({
      next: resposta => {
        if (resposta.codigo > 0) {
          this.sucesso = true;
        } else {
          this.mensagem = "Este e-mail já está cadastrado!";
        }
        this.cdr.markForCheck();
      },
      error: () => {
        this.mensagem = "Não foi possível cadastrar. Confira se o backend está rodando.";
        this.cdr.markForCheck();
      }
    });
  }
}
