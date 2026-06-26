import { Routes } from '@angular/router';
import { KanbanBoardComponent } from './clientes/kanban/kanban-board.component';
import { LoginFormComponent } from './security/login-form/login-form.component';
import { UserRegisterComponent } from './users/user-register/user-register.component';
import { PageNotFoundComponent } from './core/page-not-found.component';

export const routes: Routes = [
  { path: '', redirectTo: 'kanban', pathMatch: 'full' },
  { path: 'kanban', component: KanbanBoardComponent },
  { path: 'login', component: LoginFormComponent },
  { path: 'usuarios/new', component: UserRegisterComponent },
  { path: 'page-not-found', component: PageNotFoundComponent },
  { path: '**', redirectTo: 'page-not-found' }
];
