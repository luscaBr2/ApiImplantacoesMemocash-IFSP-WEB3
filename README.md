## Para rodar o backend

Abra um terminal java e execute o comando abaixo dentro da pasta do repositório

```
cd treinamento-backend
mvn spring-boot:run
```

A api estará disponível através da URL http://localhost:8080/ (ao acessar pelo navegador deve aparecer "API de treinamentos funcionando.")

## Para rodar o frontend

Abra outro terminal qualquer e execute o comando abaixo dentro da pasta do repositório

```
cd treinamento-ui
npm install
ng serve -o
```

Uma aba no navegador abrirá com a aplicação rodando em http://localhost:4200/
