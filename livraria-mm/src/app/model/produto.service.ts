import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Produto } from './produto';

@Injectable({ providedIn: 'root' })
export class ProdutoService {
  private readonly url = 'http://localhost:8081/api/produto';

  constructor(private http: HttpClient) {}

  listarTodos(): Observable<Produto[]> {
    return this.http.get<Produto[]>(this.url);
  }

  carregar(codigo: number): Observable<Produto> {
    return this.http.get<Produto>(`${this.url}/${codigo}`);
  }

  gravar(obj: Produto): Observable<string> {
    return this.http.post(this.url, obj, { responseType: 'text' });
  }

  alterar(obj: Produto): Observable<string> {
    return this.http.put(this.url, obj, { responseType: 'text' });
  }

  remover(codigo: number): Observable<string> {
    return this.http.delete(`${this.url}/${codigo}`, { responseType: 'text' });
  }
}
