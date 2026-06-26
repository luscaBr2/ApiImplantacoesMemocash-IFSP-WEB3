export enum StatusCliente {
  ATIVACAO_PENDENTE = 'ATIVACAO_PENDENTE',
  INSTALACAO = 'INSTALACAO',
  TREINAMENTO_AGENDADO = 'TREINAMENTO_AGENDADO',
  TREINAMENTO_REALIZADO = 'TREINAMENTO_REALIZADO',
  ACOMPANHAMENTO = 'ACOMPANHAMENTO'
}

export const STATUS_COLUMNS: { status: StatusCliente; label: string }[] = [
  { status: StatusCliente.ATIVACAO_PENDENTE, label: 'Ativação Pendente' },
  { status: StatusCliente.INSTALACAO, label: 'Instalação' },
  { status: StatusCliente.TREINAMENTO_AGENDADO, label: 'Treinamento Agendado' },
  { status: StatusCliente.TREINAMENTO_REALIZADO, label: 'Treinamento Realizado' },
  { status: StatusCliente.ACOMPANHAMENTO, label: 'Acompanhamento' }
];

export interface StatusDet {
  observacao?: string;
  dataComentario?: string;
  dataMudancaStatus?: string;
}

export class Cliente {
  id?: number;
  idCliente!: number;
  nome!: string;
  telefone!: string;
  status?: StatusCliente;
  dataAtualizacao?: string;
  observacoes?: Record<string, StatusDet>;
}

export class Usuario {
  id?: number;
  nome!: string;
  email!: string;
  senha!: string;

  static toJson(usuario: Usuario): object {
    return {
      nome: usuario.nome,
      email: usuario.email,
      senha: usuario.senha
    };
  }
}
