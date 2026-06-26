import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Usuario } from '../core/model';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  usersUrl = 'http://localhost:8080/usuarios';

  constructor(private http: HttpClient) { }

  async add(usuario: Usuario): Promise<Usuario> {
    const headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    const body = Usuario.toJson(usuario);
    return await firstValueFrom(this.http.post<Usuario>(this.usersUrl, body, { headers }));
  }

  async findById(id: number): Promise<Usuario> {
    return await firstValueFrom(this.http.get<Usuario>(`${this.usersUrl}/${id}`));
  }

  async update(id: number, usuario: Usuario): Promise<Usuario> {
    const headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    return await firstValueFrom(this.http.put<Usuario>(`${this.usersUrl}/${id}`, usuario, { headers }));
  }
}
