# Rota Certa

Sistema web para cadastrar clientes, produtos e entregas, e acompanhar o status de cada entrega.

## O que o sistema faz

- **Cliente:** cadastro, edição e exclusão de remetente e destinatário, com endereço.
- **Produto:** cadastro, edição e exclusão, com valor, peso e medidas.
- **Entrega:** monta a entrega com os produtos, grava e muda o status (pendente, em andamento, entregue ou cancelada).

## Tecnologias

- Java 17
- HTML, CSS e JavaScript
- Servlet e JSP
- JSTL
- PostgreSQL
- Gradle

## Banco de dados

O script das tabelas está em `src/main/java/db/schema.sql`.

A conexão fica em `src/main/java/db/ConnectionFactory.java`. O banco usado no projeto é o PostgreSQL local `david`, na porta `5432`.

## Como executar

1. Tenha o Java 17 e o PostgreSQL instalados.
2. Crie o banco e rode o `schema.sql`.
3. Confira usuário e senha na `ConnectionFactory`.
4. Gere o pacote da aplicação:

```bash
./gradlew war
```

5. Publique o arquivo `build/libs/GW.war` em um Tomcat 9 (a aplicação usa a API Servlet do Java EE, `javax.servlet`).
6. Abra a página inicial da aplicação. O menu leva para cliente, produto e entrega.

No IntelliJ, o projeto já está marcado para o JDK 17.

## Organização do código

- `servlet`: recebe a tela. São três servlets: cliente, produto e entrega.
- `service`: validação e regras de gravar, alterar, listar e excluir.
- `dao`: acesso ao banco.
- `model`: cliente, endereço, produto, entrega e item.
- `validation`: regras de cada cadastro.
- `src/main/webapp`: páginas JSP, CSS e a pasta `js` com os scripts da tela.

## Diagrama do banco de dados

![Diagrama do Banco de Dados](https://github.com/user-attachments/assets/84de6972-c83d-4102-8382-90e360c79bef)
