import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { Cliente, StatusCliente } from '../core/model';

@Injectable({
  providedIn: 'root'
})
export class ClienteService {

  clientesUrl = 'http://localhost:8080/clientes';

  constructor(private http: HttpClient) { }

  async list(): Promise<Cliente[]> {
    return await firstValueFrom(this.http.get<Cliente[]>(this.clientesUrl));
  }

  async create(cliente: Cliente): Promise<Cliente> {
    const headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    const body = {
      idCliente: cliente.idCliente,
      nome: cliente.nome,
      telefone: cliente.telefone
    };
    return await firstValueFrom(this.http.post<Cliente>(this.clientesUrl, body, { headers }));
  }

  async updateStatus(id: number, status: StatusCliente, observacao?: string): Promise<Cliente> {
    const headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    const body: { status: StatusCliente; observacao?: string } = { status };
    if (observacao) {
      body.observacao = observacao;
    }
    return await firstValueFrom(
      this.http.put<Cliente>(`${this.clientesUrl}/${id}/status`, body, { headers })
    );
  }
}
