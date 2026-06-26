## Segurança

- Rotas públicas: `GET /`, `POST /auth/login`, `POST /usuarios`.
- Todas as demais rotas exigem header `Authorization: Bearer <TOKEN>`.

## Modelo importante

Clientes seguem um fluxo (kanban) com o enum `StatusCliente`:

- `ATIVACAO_PENDENTE`
- `INSTALACAO`
- `TREINAMENTO_AGENDADO`
- `TREINAMENTO_REALIZADO`
- `ACOMPANHAMENTO`

Um `Cliente` possui:

- `id` (Long, sequencial, gerado automaticamente pelo banco)
- `idCliente` (Long inteiro não-sequencial, **fornecido manualmente pelo usuário na criação**)
- Zero ou mais `Contato`
- Observações por status (mapa de `StatusCliente` → observação)

Exemplo de `Cliente` retornado (com `contatos`):

```json
{
    "id": 1,
    "idCliente": 100001,
    "nome": "Empresa XPTO",
    "telefone": "11999998888",
    "status": "INSTALACAO",
    "dataAtualizacao": "2026-05-08T10:00:00",
    "contatos": [
        {
            "id": 1,
            "nome": "João",
            "email": "joao@xp.to",
            "telefone": "11911112222"
        }
    ]
}
```

Observações por status (novo):

Cada `Cliente` pode ter uma anotação por `StatusCliente`. As observações são armazenadas internamente em um mapa `observacoes` (ex.: tabela `cliente_observacoes`) e retornadas junto ao cliente.

Exemplo do mesmo cliente com `observacoes`:

```json
{
    "id": 1,
    "idCliente": 100001,
    "nome": "Empresa XPTO",
    "telefone": "11999998888",
    "status": "INSTALACAO",
    "dataAtualizacao": "2026-05-08T10:00:00",
    "contatos": [
        {
            "id": 1,
            "nome": "João",
            "email": "joao@xp.to",
            "telefone": "11911112222"
        }
    ],
    "observacoes": {
        "ATIVACAO_PENDENTE": "desconto de 30%",
        "INSTALACAO": "hardware fora dos requisitos mínimos"
    }
}
```

## Endpoints principais

### Home

GET /

- Retorna status simples da API.

Exemplo de resposta (JSON):

```json
{
    "message": "API de treinamentos funcionando."
}
```

Campos obrigatórios: nenhum (rota pública)

### Autenticação

POST /auth/login

- Body: `{ "email": "usuario@ex.com", "senha": "123456" }`
- Resposta: `{ "accessToken": "<JWT>", "refreshToken": "<JWT>" }`

Exemplo de body:

```json
{
    "email": "usuario@ex.com",
    "senha": "123456"
}
```

POST /auth/refresh

- Body: `{ "refreshToken": "<JWT>" }`
- Resposta: `{ "accessToken": "<JWT>", "refreshToken": "<NOVO_JWT>" }`

O refresh token é rotacionado a cada login e a cada uso do endpoint de refresh. O backend não armazena JWTs no banco; apenas controla uma versão de refresh por usuário.

Headers recomendados:

```json
{
    "Content-Type": "application/json"
}
```

Campos obrigatórios:

- `email` (string, formato email)
- `senha` (string)

### Usuários

POST /usuarios

- Cria usuário (público).

Exemplo de body para criação (POST /usuarios):

```json
{
    "nome": "Fulano",
    "email": "fulano@ex.com",
    "senha": "123456"
}
```

Campos obrigatórios para criação:

- `nome` (string)
- `email` (string, formato email, único)
- `senha` (string)

Exemplo de body para atualização (PUT /usuarios/{id}):

```json
{
    "nome": "Fulano Atualizado",
    "email": "fulano@ex.com"
}
```

Headers obrigatórios para endpoints protegidos:

```json
{
    "Authorization": "Bearer <TOKEN>",
    "Content-Type": "application/json"
}
```

Nota: além de `POST /usuarios`, os endpoints `GET`, `PUT` e `DELETE` exigem o header `Authorization: Bearer <TOKEN>`.

### Clientes

GET /clientes

- Lista todos os clientes. Aceita filtro opcional `?status=INSTALACAO`.

GET /clientes/{id}

- Retorna cliente com `contatos`.

POST /clientes

- Body exemplo: `{ "idCliente": 100099, "nome":"Novo Cliente", "telefone":"11912345678" }`
- Resposta: `201 Created` com cliente criado (inclui `id` gerado e `idCliente` fornecido).

Exemplo de body para criação (POST /clientes):

```json
{
    "idCliente": 100099,
    "nome": "Novo Cliente",
    "telefone": "11912345678"
}
```

Campos obrigatórios para criação:

- `idCliente` (Long, fornecido pelo usuário, único)
- `nome` (string)
- `telefone` (string)

Exemplo de body para atualização de status (PUT /clientes/{id}/status):

```json
{
    "status": "TREINAMENTO_AGENDADO",
    "observacao": "Cliente prefere inicio pela manha"
}
```

Campos obrigatórios para alteração de status:

- `status` (string, um dos: ATIVACAO_PENDENTE, INSTALACAO, TREINAMENTO_AGENDADO, TREINAMENTO_REALIZADO, ACOMPANHAMENTO)
- `observacao` é opcional

PUT /clientes/{id}

- Atualiza nome/telefone do cliente (id no body é ignorado).

PUT /clientes/{id}/status

- Atualiza somente o `status` do cliente e opcionalmente grava uma observação para esse status.
- Body exemplo: `{ "status": "TREINAMENTO_AGENDADO", "observacao": "Cliente prefere inicio pela manha" }`
- Valida transições inválidas e retorna `400 Bad Request` quando não permitida.

DELETE /clientes/{id}

- Remove cliente (`204 No Content`).

### Contatos (associados a Cliente)

GET /clientes/{clienteId}/contatos

- Lista contatos do cliente.

POST /clientes/{clienteId}/contatos

- Body exemplo: `{ "nome":"Ana", "email":"ana@ex.com", "telefone":"11999990000" }`

Exemplo de body para criação (POST /clientes/{clienteId}/contatos):

```json
{
    "nome": "Ana",
    "email": "ana@ex.com",
    "telefone": "11999990000"
}
```

Campos obrigatórios para criação de contato:

- `nome` (string)
- `clienteId` no path (ex.: `/clientes/1/contatos`)

Campos opcionais: `email`, `telefone`

PUT /clientes/{clienteId}/contatos/{id}

- Atualiza contato.

DELETE /clientes/{clienteId}/contatos/{id}

- Remove contato.

## Erros e formato

A API usa o padrão de erro com `userMessage` (legível) e `developerMessage` (detalhe técnico).

Exemplo de erro:

```json
{
    "userMessage": "Recurso nao encontrado",
    "developerMessage": "org.springframework.dao.EmptyResultDataAccessException: ..."
}
```

#### DELETE /modulos/{id}

Remove modulo.

Resposta: `204 No Content`

### 6.5 Treinamentos

#### GET /treinamentos

Lista todos os treinamentos.

Resposta 200 exemplo:

```json
[
    {
        "id": 1,
        "cliente": {
            "id": 1,
            "nome": "Cliente A",
            "telefone": "11999999999"
        },
        "dataHoraMarcada": "05/05/2026 10:00",
        "modulos": [
            {
                "id": 1,
                "nome": "PDV",
                "tempoMinutos": 40
            },
            {
                "id": 2,
                "nome": "NFe",
                "tempoMinutos": 20
            }
        ],
        "observacao": "Treinamento inicial",
        "tempoTotalMinutos": 60
    }
]
```

#### GET /treinamentos/{id}

Busca treinamento por ID.

Resposta 200 exemplo: mesmo formato acima.

#### POST /treinamentos

Cria treinamento.

Body exemplo:

```json
{
    "cliente": {
        "id": 1
    },
    "dataHoraMarcada": "05/05/2026 10:00",
    "modulos": [
        {
            "id": 1
        },
        {
            "id": 2
        }
    ],
    "observacao": "Treinamento com foco em PDV e NFe"
}
```

Resposta 201 exemplo: treinamento criado com `id` e `tempoTotalMinutos`.

#### PUT /treinamentos/{id}

Atualiza treinamento.

Body exemplo:

```json
{
    "id": 999,
    "cliente": {
        "id": 2
    },
    "dataHoraMarcada": "06/05/2026 14:30",
    "modulos": [
        {
            "id": 3
        },
        {
            "id": 4
        }
    ],
    "observacao": "Treinamento atualizado"
}
```

Observacao: o `id` do body e ignorado na atualizacao; vale o `id` da URL.

Resposta 200 exemplo: treinamento atualizado com `tempoTotalMinutos` recalculado.

#### DELETE /treinamentos/{id}

Remove treinamento.

Resposta: `204 No Content`

## 7. Erros tratados (Exception Handler)

A API retorna erros com duas mensagens:

- `userMessage`: mensagem amigavel para usuario final
- `developerMessage`: detalhe tecnico para debug

Exemplo de erro (lista):

```json
[
    {
        "userMessage": "Recurso nao encontrado",
        "developerMessage": "org.springframework.dao.EmptyResultDataAccessException: Incorrect result size: expected 1"
    }
]
```

Exemplo de erro de JSON invalido (objeto):

```json
{
    "userMessage": "Mensagem invalida",
    "developerMessage": "com.fasterxml.jackson.databind.exc.InvalidFormatException: ..."
}
```
