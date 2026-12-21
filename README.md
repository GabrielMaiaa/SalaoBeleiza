# SalaoBeleiza

Sistema web para gerenciamento de um salão de beleza, desenvolvido como projeto de teste técnico. A aplicação permite que clientes se cadastrem e solicitem horários, enquanto a equipe acompanha os agendamentos e administra os serviços oferecidos.

## Funcionalidades

### Clientes
- Criar uma conta com nome, telefone, e-mail e senha, e entrar com e-mail e senha.
- Consultar os serviços ativos, incluindo descrição, preço e duração.
- Solicitar um horário futuro, selecionar um ou mais serviços e adicionar uma observação opcional.
- Consultar o histórico dos próprios agendamentos e cancelar solicitações pendentes ou confirmadas.

### Administração do salão
- Visualizar indicadores de clientes, serviços ativos e agendamentos, além da receita de atendimentos concluídos.
- Consultar agendamentos e filtrá-los por status.
- Confirmar, concluir ou cancelar agendamentos conforme o status atual.
- Cadastrar, editar, ativar e desativar serviços com preço e duração.

### Regras de agendamento
- Um agendamento precisa ter cliente, data e hora futuras, e ao menos um serviço ativo.
- Não são permitidos dois agendamentos não cancelados no mesmo horário.
- Novas solicitações começam como **pendentes**. O fluxo é: **Pendente → Confirmado → Concluído**; agendamentos não concluídos também podem ser cancelados.

## Tecnologias

- Java 17 e Spring Boot
- Spring MVC, Spring Data JPA, Spring Security e Thymeleaf
- H2 Database
- HTML, CSS, JavaScript e Bootstrap 5
- Maven Wrapper

## Como executar

É necessário ter o Java 17 ou superior instalado. No terminal, entre na pasta da aplicação e inicie o servidor:

```bash
cd salao
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`. O servidor inicia, por padrão, em `http://localhost:8080`.

- Aplicação: [http://localhost:8080/](http://localhost:8080/) (redireciona para a tela de login)
- Console H2: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

O banco H2 é persistido em `salao/data/salaodb`. As credenciais da conexão H2 são `sa` (usuário) e senha em branco; JDBC URL: `jdbc:h2:file:./data/salaodb`.

## Conta e dados de demonstração

Na primeira inicialização, o projeto cria uma conta administrativa e três serviços de exemplo, caso ainda não existam:

- E-mail: `admin@salao.com`
- Senha: `admin123`

Essas credenciais são apenas para demonstração e devem ser alteradas antes de qualquer uso real.

## API principal

| Método | Endpoint | Finalidade |
| --- | --- | --- |
| `POST` | `/auth/login` | Autenticar usuário |
| `GET`, `POST` | `/clientes` | Listar e cadastrar clientes |
| `GET`, `PUT` | `/clientes/{id}` | Consultar ou atualizar cliente |
| `PATCH` | `/clientes/{id}/desativar` | Desativar cliente |
| `GET` | `/clientes/{id}/agendamentos` | Consultar agendamentos do cliente |
| `GET`, `POST` | `/agendamentos` | Listar e criar agendamentos; aceita filtro opcional `?status=` |
| `GET` | `/agendamentos/{id}` | Consultar agendamento |
| `PATCH` | `/agendamentos/{id}/confirmar`, `/concluir`, `/cancelar` | Atualizar o status do agendamento |
| `GET` | `/servicos`, `/servicos/ativos`, `/servicos/{id}` | Consultar serviços |
| `POST`, `PUT` | `/servicos`, `/servicos/{id}` | Cadastrar ou atualizar serviço |
| `PATCH`, `DELETE` | `/servicos/{id}/ativar`, `/desativar`, `/servicos/{id}` | Alterar status ou excluir serviço |
| `GET` | `/dashboard` | Obter indicadores e resumo financeiro |
| `GET` | `/admin/usuarios`, `/admin/usuarios/{id}` | Consultar usuários |
| `PATCH` | `/admin/usuarios/{id}/ativar`, `/desativar` | Ativar ou desativar usuário |

## Observação de segurança

A configuração atual permite requisições a todos os endpoints e a separação por perfil é aplicada no fluxo da interface. Antes de disponibilizar o sistema em produção, implemente autorização no servidor e substitua as credenciais de demonstração.
