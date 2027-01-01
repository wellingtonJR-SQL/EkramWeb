# EKRAM Web

Sistema de clientes, fornecedores, produtos e estoque. Projeto Integrador Senac, Wellington de Jesus Ribeiro.

Java 17, Spring Boot (Spring MVC / REST), Spring Security, JDBC e MySQL 8. As páginas são HTML, CSS e JavaScript, servidas pela própria aplicação.

## Como executar no NetBeans

1. Tenha o JDK 17 e o MySQL 8 instalados e o MySQL ligado.
2. Copie `server.properties.example` para `server.properties`, na mesma pasta, e preencha o usuário e a senha do seu MySQL.
3. No NetBeans: **Arquivo > Abrir Projeto**, escolha a pasta do projeto e aperte **Run (F6)**. Na primeira vez é preciso internet, para baixar as bibliotecas.
4. Abra http://localhost:8080.

O banco `ekram_web` e as tabelas são criados na primeira execução.

## Contas de demonstração

Com `ekram.demonstracao=true` (padrão, em `application.properties`), o sistema cria cadastros fictícios e uma conta por perfil. A senha das quatro é `ekram2026`.

| Usuário | Perfil | Acessa |
|---|---|---|
| `master` | Master | tudo |
| `gerente` | Gerente | usuários, clientes, fornecedores e relatório |
| `atendente` | Atendente | clientes, fornecedores, produtos e reposição |
| `financeiro` | Financeiro | o mesmo do Atendente e o relatório |

Para uso real: troque para `ekram.demonstracao=false` e, na primeira execução em um banco vazio, informe a senha do usuário `master` na variável de ambiente `EKRAM_SENHA_MASTER`.

O sistema atende só no próprio computador (`server.address=127.0.0.1`).

## Organização

| Pacote em `br.com.ekram` | Conteúdo |
|---|---|
| `model`, `validacao`, `servico`, `util`, `excecao` | regras de negócio do EKRAM Core (Etapa 6) |
| `repositorio`, `repositorio.jdbc`, `repositorio.memoria` | acesso a dados por JDBC ou em memória |
| `config` | conexão, montagem dos serviços e carga inicial |
| `seguranca` | login e permissões por perfil |
| `api` | controladores REST |

As páginas ficam em `src/main/resources/static` e o script do banco em `src/main/resources/schema.sql`.

## Testes

**Test** no NetBeans (ou `mvn test`) roda os testes de regras, serviços e API sem precisar do MySQL.

Os testes com o banco real só rodam quando pedidos, em um banco separado cujo nome termina em `_teste`. No PowerShell:

```powershell
$env:EKRAM_TESTE_MYSQL = 'sim'; $env:EKRAM_DB_BANCO = 'ekram_web_teste'; mvn test
```
