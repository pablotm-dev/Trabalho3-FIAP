# Guia Passo a Passo para Validação do Sistema Hospitalar

Este guia fornece instruções detalhadas para validar todas as funcionalidades do Sistema de Agendamento e Notificação Hospitalar.

## Introdução

O Sistema de Agendamento e Notificação Hospitalar é composto por três microsserviços:

1. **Serviço de Agendamento**: Gerencia consultas, pacientes e médicos
2. **Serviço de Notificação**: Processa eventos de agendamento e envia notificações
3. **Serviço de Histórico**: Armazena e serve dados históricos de consultas

Este guia irá ajudá-lo a validar todas as funcionalidades do sistema, incluindo autenticação, consultas GraphQL, mutações, notificações e restrições de acesso.

## 1. Iniciando o Sistema

1. Abra um terminal na pasta raiz do projeto
2. Execute o comando:
   ```
   docker-compose up --build
   ```
3. Aguarde até que todos os serviços iniciem (isso pode levar alguns minutos na primeira execução)
4. Verifique se não há erros nos logs do terminal

## 2. Configurando o Ambiente no Postman

Para testar a API, você precisará configurar um ambiente no Postman:

### 2.1. Importando a Coleção do Postman

1. Abra o Postman
2. Clique no botão "Import" no canto superior esquerdo
3. Selecione o arquivo `Hospital_API.postman_collection.json` que está na raiz do projeto
4. Clique em "Import" para concluir a importação

### 2.2. Criando um Ambiente no Postman

1. Clique no ícone de engrenagem (⚙️) no canto superior direito
2. Selecione "Manage Environments"
3. Clique no botão "Add" para criar um novo ambiente
4. Dê um nome ao ambiente (ex: "Sistema Hospitalar")
5. Adicione as seguintes variáveis:
   - `base_url`: `http://localhost:8081`
   - `username`: `doctor` (inicialmente)
   - `password`: `doctor123` (inicialmente)
   - `consultation_id`: (deixe em branco por enquanto)
6. Clique em "Save" para salvar o ambiente
7. Feche a janela de gerenciamento de ambientes
8. No canto superior direito, selecione o ambiente que você acabou de criar no dropdown

## 3. Testando Autenticação com Diferentes Perfis

### 3.1. Autenticação como Médico

1. Na coleção do Postman, expanda a pasta "1 - Autenticação"
2. Selecione a requisição "Login como Médico"
3. Clique no botão "Send" para enviar a requisição
4. Verifique se recebeu uma resposta com status 200 OK, indicando que a autenticação foi bem-sucedida

### 3.2. Autenticação como Enfermeiro

1. Selecione a requisição "Login como Enfermeiro"
2. Clique na aba "Authorization" 
3. Verifique que o tipo de autenticação está como "Basic Auth"
4. Altere o valor do campo "Username" para `nurse`
5. Altere o valor do campo "Password" para `nurse123`
6. Clique no botão "Send" para enviar a requisição
7. Verifique se recebeu uma resposta com status 200 OK

### 3.3. Autenticação como Paciente

1. Selecione a requisição "Login como Paciente"
2. Clique na aba "Authorization" 
3. Verifique que o tipo de autenticação está como "Basic Auth"
4. Altere o valor do campo "Username" para `patient`
5. Altere o valor do campo "Password" para `patient123`
6. Clique no botão "Send" para enviar a requisição
7. Verifique se recebeu uma resposta com status 200 OK

## 4. Testando Consultas GraphQL (Queries)

### 4.1. Como Médico (Acesso Total)

1. Configure o ambiente para usar o perfil de médico:
   - `username`: `doctor`
   - `password`: `doctor123`

2. Teste as seguintes consultas:
   - **Obter Usuário Atual** (pasta "2 - Consultas de Usuário"): Verifica informações do usuário atual
   - **Listar Todos os Pacientes** (pasta "3 - Consultas de Pacientes"): Lista todos os pacientes
   - **Obter Paciente por ID** (pasta "3 - Consultas de Pacientes"): Obtém detalhes de um paciente específico
   - **Listar Consultas por Paciente** (pasta "4 - Consultas de Agendamentos"): Lista consultas de um paciente
   - **Listar Consultas Futuras por Paciente** (pasta "4 - Consultas de Agendamentos"): Lista consultas futuras de um paciente

### 4.2. Como Enfermeiro (Acesso Parcial)

1. Configure o ambiente para usar o perfil de enfermeiro:
   - `username`: `nurse`
   - `password`: `nurse123`

2. Teste as mesmas consultas e verifique se o enfermeiro tem acesso a:
   - Visualizar todos os pacientes
   - Visualizar consultas de qualquer paciente

### 4.3. Como Paciente (Acesso Restrito)

1. Configure o ambiente para usar o perfil de paciente:
   - `username`: `patient`
   - `password`: `patient123`

2. Teste as consultas e verifique as restrições:
   - **Get Current User**: Deve funcionar
   - **Get All Patients**: Deve falhar (403 Forbidden)
   - **Get Patient by ID**: Deve funcionar apenas para o próprio paciente
   - **Get Consultations by Patient**: Deve funcionar apenas para o próprio paciente

## 5. Testando Mutações GraphQL (Mutations)

### 5.1. Criar Consulta como Médico

1. Configure o ambiente para usar o perfil de médico:
   - `username`: `doctor`
   - `password`: `doctor123`

2. Expanda a pasta "5 - Operações de Agendamento"
3. Selecione a requisição "Criar Nova Consulta"
4. Clique no botão "Send"
5. Verifique se recebeu uma resposta com os detalhes da consulta criada
6. **Importante**: Copie o ID da consulta criada (campo `id` dentro de `consultation`) e configure-o como valor da variável `consultation_id` no seu ambiente

### 5.2. Atualizar Consulta como Médico

1. Selecione a requisição "Atualizar Consulta"
2. Clique no botão "Send"
3. Verifique se recebeu uma resposta com os detalhes da consulta atualizada
4. Confirme que o campo `status` agora tem o valor `RESCHEDULED`

### 5.3. Tentar Criar Consulta como Enfermeiro

1. Configure o ambiente para usar o perfil de enfermeiro:
   - `username`: `nurse`
   - `password`: `nurse123`

2. Selecione a requisição "Criar Nova Consulta"
3. Clique no botão "Send"
4. Verifique se a operação é bem-sucedida (enfermeiros podem criar consultas)

### 5.4. Tentar Atualizar Consulta como Enfermeiro

1. Selecione a requisição "Atualizar Consulta"
2. Clique no botão "Send"
3. Verifique se a operação falha com erro de autorização (enfermeiros não podem atualizar consultas)

### 5.5. Tentar Criar/Atualizar Consulta como Paciente

1. Configure o ambiente para usar o perfil de paciente:
   - `username`: `patient`
   - `password`: `patient123`

2. Teste as requisições "Criar Nova Consulta" e "Atualizar Consulta" e verifique se ambas falham com erro de autorização

## 6. Verificando Notificações

1. Configure o ambiente para usar o perfil de médico:
   - `username`: `doctor`
   - `password`: `doctor123`

2. Crie uma nova consulta usando a requisição "Criar Nova Consulta"
3. Abra um novo terminal e execute o comando:
   ```
   docker-compose logs notification-service
   ```
4. Verifique nos logs se há mensagens indicando que a notificação foi processada
5. Você deve ver mensagens como "Processando notificação para consulta" seguidas pelo ID da consulta

## 7. Verificando o Serviço de Histórico

1. Crie e atualize algumas consultas como médico
2. Abra um novo terminal e execute o comando:
   ```
   docker-compose logs history-service
   ```
3. Verifique nos logs se há mensagens indicando que os eventos de consulta foram registrados
4. Acesse a interface GraphiQL do serviço de histórico em `http://localhost:8083/graphiql`
5. Adicione um cabeçalho de autorização:
   ```json
   {
     "Authorization": "Basic ZG9jdG9yOmRvY3RvcjEyMw=="
   }
   ```
6. Explore o esquema GraphQL usando o explorador de documentação do GraphiQL (botão "Docs" no canto superior direito)
7. Execute consultas simples para verificar o histórico, começando com algo como:
   ```graphql
   {
     __schema {
       queryType {
         fields {
           name
           description
         }
       }
     }
   }
   ```
8. Com base nos campos disponíveis no esquema, construa consultas mais específicas para verificar os dados do histórico

## 8. Testando Restrições de Acesso

### 8.1. Restrições para Pacientes

1. Configure o ambiente para usar o perfil de paciente
2. Tente acessar consultas de outro paciente usando a requisição "Listar Consultas por Paciente" com um ID de paciente diferente
3. Verifique se a operação falha com erro de autorização

### 8.2. Restrições para Enfermeiros

1. Configure o ambiente para usar o perfil de enfermeiro
2. Tente atualizar uma consulta usando a requisição "Atualizar Consulta"
3. Verifique se a operação falha com erro de autorização

## 9. Testando a Interface GraphiQL

1. Abra um navegador web e acesse `http://localhost:8081/graphiql`
2. Na parte superior direita, clique em "HTTP HEADERS" e adicione um cabeçalho de autorização:
   ```json
   {
     "Authorization": "Basic ZG9jdG9yOmRvY3RvcjEyMw=="
   }
   ```
3. Execute algumas consultas GraphQL diretamente na interface, como:
   ```graphql
   query {
     me {
       id
       username
       email
       firstName
       lastName
       role
     }
   }
   ```

O sistema demonstra uma arquitetura de microsserviços completa, com segurança, API GraphQL e comunicação assíncrona, tudo containerizado com Docker.
