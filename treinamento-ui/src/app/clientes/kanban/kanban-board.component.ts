import { CdkDragDrop, DragDropModule, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { Title } from '@angular/platform-browser';
import { Cliente, STATUS_COLUMNS, StatusCliente, Usuario, StatusDet } from '../../core/model';
import { ErrorHandlerService } from '../../core/error-handler.service';
import { AuthService } from '../../security/auth.service';
import { ClienteService } from '../cliente.service';
import { UserService } from '../../users/user.service';

interface KanbanColumn {
  status: StatusCliente;
  label: string;
  clientes: Cliente[];
}

@Component({
  selector: 'app-kanban-board',
  imports: [
    CommonModule,
    FormsModule,
    DragDropModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    InputNumberModule
  ],
  templateUrl: './kanban-board.component.html',
  styleUrl: './kanban-board.component.css'
})
export class KanbanBoardComponent implements OnInit {

  columns: KanbanColumn[] = [];
  showDialog = false;
  novoCliente = new Cliente();
  loading = false;

  showProfileDialog = false;
  usuarioEdicao = new Usuario();
  showDetailDialog = false;
  clienteDetalhe!: Cliente;
  currentComment = '';
  allStatuses = STATUS_COLUMNS;

  constructor(
    private clienteService: ClienteService,
    private userService: UserService,
    private auth: AuthService,
    private errorHandler: ErrorHandlerService,
    private messageService: MessageService,
    private router: Router,
    private title: Title
  ) {}

  ngOnInit(): void {
    this.title.setTitle('Implantação');
    this.initColumns();
    this.loadClientes();
  }

  private initColumns(): void {
    this.columns = STATUS_COLUMNS.map(col => ({
      status: col.status,
      label: col.label,
      clientes: []
    }));
  }

  loadClientes(): void {
    if (!this.auth.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }

    this.loading = true;
    this.clienteService.list()
      .then(clientes => {
        this.initColumns();
        clientes.forEach(cliente => {
          const column = this.columns.find(c => c.status === cliente.status);
          if (column) {
            column.clientes.push(cliente);
          }
        });
      })
      .catch(error => {
        if (error.status === 401 || error.status === 403) {
          this.router.navigate(['/login']);
        } else {
          this.errorHandler.handle(error);
        }
      })
      .finally(() => {
        this.loading = false;
      });
  }

  openCreateDialog(): void {
    this.novoCliente = new Cliente();
    this.showDialog = true;
  }

  createCliente(): void {
    this.clienteService.create(this.novoCliente)
      .then(() => {
        this.showDialog = false;
        this.messageService.add({ severity: 'success', detail: 'Cliente criado com sucesso!' });
        this.loadClientes();
      })
      .catch(error => this.errorHandler.handle(error));
  }

  async onDrop(event: CdkDragDrop<Cliente[]>, targetStatus: StatusCliente): Promise<void> {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
      return;
    }

    const cliente = event.previousContainer.data[event.previousIndex];
    const previousStatus = cliente.status;

    transferArrayItem(
      event.previousContainer.data,
      event.container.data,
      event.previousIndex,
      event.currentIndex
    );

    cliente.status = targetStatus;

    try {
      await this.clienteService.updateStatus(cliente.id!, targetStatus);
      this.messageService.add({
        severity: 'success',
        detail: `Cliente movido para ${this.getColumnLabel(targetStatus)}`
      });
    } catch (error) {
      transferArrayItem(
        event.container.data,
        event.previousContainer.data,
        event.currentIndex,
        event.previousIndex
      );
      cliente.status = previousStatus;
      this.errorHandler.handle(error);
    }
  }

  getConnectedLists(): string[] {
    return this.columns.map((_, index) => `list-${index}`);
  }

  getColumnLabel(status: StatusCliente): string {
    return STATUS_COLUMNS.find(c => c.status === status)?.label ?? status;
  }

  async openProfileModal(): Promise<void> {
    const userId = this.auth.jwtPayload?.userId;
    if (userId) {
      try {
        this.usuarioEdicao = await this.userService.findById(userId);
        this.usuarioEdicao.senha = '';
        this.showProfileDialog = true;
      } catch (error) {
        this.errorHandler.handle(error);
      }
    } else {
      this.messageService.add({ severity: 'error', detail: 'Não foi possível carregar as informações do usuário.' });
    }
  }

  async saveProfile(): Promise<void> {
    const userId = this.auth.jwtPayload?.userId;
    if (userId) {
      try {
        const emailChanged = this.auth.jwtPayload?.sub !== this.usuarioEdicao.email;
        const passwordChanged = !!this.usuarioEdicao.senha;

        const updated = await this.userService.update(userId, this.usuarioEdicao);
        this.messageService.add({ severity: 'success', detail: 'Informações salvas com sucesso!' });
        this.showProfileDialog = false;

        if (emailChanged || passwordChanged) {
          this.messageService.add({ severity: 'info', detail: 'Faça login novamente com as novas credenciais.' });
          setTimeout(() => {
            this.logout();
          }, 1500);
        } else {
          this.auth.jwtPayload.nome = updated.nome;
        }
      } catch (error) {
        this.errorHandler.handle(error);
      }
    }
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }

  openDetailDialog(cliente: Cliente): void {
    this.clienteDetalhe = cliente;
    this.currentComment = cliente.observacoes?.[cliente.status!]?.observacao || '';
    this.showDetailDialog = true;
  }

  getObservacaoDet(status: StatusCliente): StatusDet | undefined {
    return this.clienteDetalhe?.observacoes?.[status];
  }

  async saveCurrentComment(): Promise<void> {
    if (!this.clienteDetalhe) return;
    try {
      await this.clienteService.updateStatus(
        this.clienteDetalhe.id!, 
        this.clienteDetalhe.status!, 
        this.currentComment
      );
      this.messageService.add({ severity: 'success', detail: 'Comentário atualizado com sucesso!' });
      this.showDetailDialog = false;
      this.loadClientes();
    } catch (error) {
      this.errorHandler.handle(error);
    }
  }
}
