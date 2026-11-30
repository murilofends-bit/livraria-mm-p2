import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, catchError, of } from 'rxjs';
import { Cliente } from './cliente';

@Injectable({ providedIn: 'root' })
export class AuthService {

  constructor(private http: HttpClient) {}

  // confere e-mail e senha na API; se der certo, guarda o cliente no localStorage "cliente"
  entrar(email: string, senha: string): Observable<boolean> {
    return this.http.post<Cliente>(
      'http://localhost:8081/api/cliente/login',
      { email: email.trim().toLowerCase(), senha }
    ).pipe(
      map(cliente => {
        if (!cliente || cliente.codigo <= 0) return false;
        localStorage.setItem('cliente', JSON.stringify(cliente));
        return true;
      }),
      catchError(() => of(false))
    );
  }

  // cliente logado (ou null)
  usuario(): Cliente | null {
    let json = localStorage.getItem('cliente');
    return json != null ? JSON.parse(json) : null;
  }

  sair(): void {
    localStorage.removeItem('cliente');
  }
}
