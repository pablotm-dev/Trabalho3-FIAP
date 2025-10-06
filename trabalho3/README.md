# Sistema de Agendamento e Notificação Hospitalar

Este projeto é um sistema backend completo para agendamento e notificações hospitalares, construído com Java 21 e Spring Boot 3.5.x. O sistema foi projetado como uma arquitetura de microsserviços com segurança baseada em perfis, API GraphQL e comunicação assíncrona via Kafka.

## Visão Geral da Arquitetura

O sistema consiste em três microsserviços:

1. **Serviço de Agendamento**: Gerencia consultas, pacientes e médicos. Fornece API GraphQL para criar e consultar agendamentos.
2. **Serviço de Notificação**: Escuta eventos de agendamento via Kafka e envia notificações aos pacientes.
3. **Serviço de Histórico**: Armazena e serve dados históricos de consultas.

Todos os serviços são containerizados usando Docker e podem ser iniciados com um único comando Docker Compose.

## Segurança

O sistema implementa controle de acesso baseado em perfis com Spring Security:

- **MÉDICO**: Pode visualizar e editar o histórico de consultas do paciente.
- **ENFERMEIRO**: Pode registrar novas consultas e visualizar histórico.
- **PACIENTE**: Pode visualizar apenas suas próprias consultas.

## Documentação da API

### Autenticação

Todos os endpoints requerem Autenticação Básica HTTP. O sistema vem com usuários pré-configurados:

| Usuário  | Senha       | Perfil      |
|----------|-------------|-------------|
| doctor   | doctor123   | MÉDICO      |
| nurse    | nurse123    | ENFERMEIRO  |
| patient  | patient123  | PACIENTE    |

### API GraphQL (Serviço de Agendamento)

O Serviço de Agendamento expõe uma API GraphQL em `http://localhost:8081/graphql`. Você pode explorar a API usando GraphiQL em `http://localhost:8081/graphiql`.

#### Consultas

1. **Obter Usuário Atual**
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

2. **Obter Todas as Consultas de um Paciente**
   ```graphql
   query {
     consultationsByPatient(patientId: "d4e5f6a7-b8c9-0123-d4e5-f6a7b8c90123") {
       id
       scheduledDate
       endDate
       status
       reason
       notes
       doctor {
         firstName
         lastName
       }
     }
   }
   ```

3. **Obter Consultas Futuras de um Paciente**
   ```graphql
   query {
     futureConsultationsByPatient(patientId: "d4e5f6a7-b8c9-0123-d4e5-f6a7b8c90123") {
       id
       scheduledDate
       endDate
       status
       reason
       notes
       doctor {
         firstName
         lastName
       }
     }
   }
   ```

4. **Obter uma Consulta Específica**
   ```graphql
   query {
     consultation(id: "consultation-id-here") {
       id
       scheduledDate
       endDate
       status
       reason
       notes
       doctor {
         firstName
         lastName
       }
       patient {
         id
         user {
           firstName
           lastName
         }
       }
     }
   }
   ```

5. **Obter Todos os Pacientes (para Médicos e Enfermeiros)**
   ```graphql
   query {
     patients {
       id
       dateOfBirth
       phoneNumber
       address
       medicalRecordNumber
       user {
         firstName
         lastName
         email
       }
     }
   }
   ```

6. **Obter um Paciente Específico**
   ```graphql
   query {
     patient(id: "d4e5f6a7-b8c9-0123-d4e5-f6a7b8c90123") {
       id
       dateOfBirth
       phoneNumber
       address
       medicalRecordNumber
       user {
         firstName
         lastName
         email
       }
       consultations {
         id
         scheduledDate
         status
       }
     }
   }
   ```

#### Mutações

1. **Criar uma Nova Consulta (para Médicos e Enfermeiros)**
   ```graphql
   mutation {
     createConsultation(input: {
       patientId: "d4e5f6a7-b8c9-0123-d4e5-f6a7b8c90123"
       doctorId: "a1b2c3d4-e5f6-7890-a1b2-c3d4e5f67890"
       scheduledDate: "2023-12-15T10:00:00"
       endDate: "2023-12-15T10:30:00"
       reason: "Consulta de rotina"
       notes: "Paciente solicitou horário matutino"
     }) {
       consultation {
         id
         scheduledDate
         endDate
         status
         reason
         notes
       }
       errors
     }
   }
   ```

2. **Atualizar uma Consulta Existente (para Médicos)**
   ```graphql
   mutation {
     updateConsultation(input: {
       id: "consultation-id-here"
       scheduledDate: "2023-12-16T14:00:00"
       endDate: "2023-12-16T14:30:00"
       status: RESCHEDULED
       notes: "Reagendado a pedido do paciente"
     }) {
       consultation {
         id
         scheduledDate
         endDate
         status
         reason
         notes
       }
       errors
     }
   }
   ```

## Testando o Sistema

### Pré-requisitos

- Docker e Docker Compose instalados em sua máquina

### Iniciando o Sistema

1. Clone o repositório
2. Navegue até o diretório raiz do projeto
3. Execute o seguinte comando:
   ```
   docker-compose up --build
   ```
4. Aguarde até que todos os serviços iniciem (isso pode levar alguns minutos na primeira execução)

### Testando com Postman

1. Importe a coleção do Postman fornecida (arquivo `Hospital_API.postman_collection.json` na raiz do projeto)
2. Configure as variáveis de ambiente no Postman:
   - `base_url`: `http://localhost:8081`
   - `username`: Use um dos usuários predefinidos (doctor, nurse, ou patient)
   - `password`: Senha correspondente (doctor123, nurse123, ou patient123)
   - `consultation_id`: Será preenchido automaticamente após criar uma consulta

3. Execute as requisições na coleção para testar diferentes cenários

#### Como usar a coleção do Postman

A coleção está organizada em três pastas principais:

1. **Authentication** - Requisições para autenticação com diferentes perfis de usuário:
   - Login as Doctor: Autentica como médico
   - Login as Nurse: Autentica como enfermeiro
   - Login as Patient: Autentica como paciente

2. **GraphQL Queries** - Consultas para recuperar dados:
   - Get Current User: Obtém informações do usuário autenticado
   - Get All Patients: Lista todos os pacientes (apenas para médicos e enfermeiros)
   - Get Patient by ID: Obtém detalhes de um paciente específico
   - Get Consultations by Patient: Lista todas as consultas de um paciente
   - Get Future Consultations by Patient: Lista consultas futuras de um paciente
   - Get Consultation by ID: Obtém detalhes de uma consulta específica

3. **GraphQL Mutations** - Operações para criar ou modificar dados:
   - Create Consultation: Cria uma nova consulta (apenas para médicos e enfermeiros)
   - Update Consultation: Atualiza uma consulta existente (apenas para médicos)

#### Passo a passo para testar o sistema com Postman

1. Inicie o sistema com `docker-compose up --build`
2. Abra o Postman e importe o arquivo `Hospital_API.postman_collection.json`
3. Crie um ambiente no Postman e configure as variáveis mencionadas acima
4. Selecione o ambiente criado
5. Comece autenticando-se com um dos perfis de usuário (ex: "Login as Doctor")
6. Após autenticar, você pode executar as consultas GraphQL para visualizar dados
7. Para testar a criação de consultas, use o perfil de médico ou enfermeiro e execute "Create Consultation"
8. Após criar uma consulta, copie o ID retornado e defina-o como valor da variável `consultation_id`
9. Com o ID da consulta configurado, você pode testar "Get Consultation by ID" e "Update Consultation"

#### Dicas para testes de autorização

- Para testar as restrições de acesso, tente acessar recursos com diferentes perfis:
  - Como paciente, tente visualizar consultas de outro paciente (deve ser negado)
  - Como enfermeiro, tente atualizar uma consulta (deve ser negado)
  - Como médico, verifique se pode criar e atualizar consultas

### Testando a API GraphQL com GraphiQL

1. Abra um navegador web e acesse `http://localhost:8081/graphiql`
2. Digite suas consultas GraphQL no painel esquerdo
3. Clique no botão "Execute Query" (ou pressione Ctrl+Enter)
4. Visualize os resultados no painel direito

#### Exemplos de consultas GraphQL para testar

Exemplo 1: Consulta para obter informações do usuário atual
```graphql
query GetCurrentUser {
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

Exemplo 2: Consulta para listar todos os pacientes (apenas para médicos e enfermeiros)
```graphql
query GetAllPatients {
  patients {
    id
    dateOfBirth
    phoneNumber
    address
    medicalRecordNumber
    user {
      firstName
      lastName
      email
    }
  }
}
```

Exemplo 3: Consulta para obter consultas futuras de um paciente
```graphql
query GetFutureConsultations {
  futureConsultationsByPatient(patientId: "d4e5f6a7-b8c9-0123-d4e5-f6a7b8c90123") {
    id
    scheduledDate
    endDate
    status
    reason
    notes
    doctor {
      firstName
      lastName
    }
  }
}
```

Exemplo 4: Mutação para criar uma nova consulta
```graphql
mutation CreateNewConsultation {
  createConsultation(input: {
    patientId: "d4e5f6a7-b8c9-0123-d4e5-f6a7b8c90123"
    doctorId: "a1b2c3d4-e5f6-7890-a1b2-c3d4e5f67890"
    scheduledDate: "2023-12-15T10:00:00"
    endDate: "2023-12-15T10:30:00"
    reason: "Consulta de rotina"
    notes: "Paciente solicitou horário matutino"
  }) {
    consultation {
      id
      scheduledDate
      endDate
      status
      reason
      notes
    }
    errors
  }
}
```

### Testando Notificações

Quando uma consulta é criada ou atualizada, o Serviço de Agendamento (Scheduling Service) envia um evento Kafka para o Serviço de Notificação (Notification Service). O Serviço de Notificação processa esse evento e registra os detalhes da notificação nos logs. Em um ambiente de produção, isso enviaria um e-mail ou SMS real para o paciente.

Para verificar que as notificações estão sendo processadas:

1. Crie uma nova consulta usando a API GraphQL (via Postman ou GraphiQL)
2. Verifique os logs do Serviço de Notificação:
   ```
   docker-compose logs notification-service
   ```
3. Você deverá ver entradas de log indicando que a notificação foi processada

## Cenários de Teste por Perfil de Usuário

### Como Médico

1. Faça login com o nome de usuário `doctor` e senha `doctor123`
2. Visualize todos os pacientes
3. Visualize o histórico de consultas de um paciente
4. Crie uma nova consulta
5. Atualize uma consulta existente

### Como Enfermeiro

1. Faça login com o nome de usuário `nurse` e senha `nurse123`
2. Visualize todos os pacientes
3. Visualize o histórico de consultas de um paciente
4. Crie uma nova consulta
5. Tente atualizar uma consulta existente (deve ser negado)

### Como Paciente

1. Faça login com o nome de usuário `patient` e senha `patient123`
2. Visualize suas próprias consultas
3. Tente visualizar consultas de outro paciente (deve ser negado)
4. Tente criar uma nova consulta (deve ser negado)
5. Tente atualizar uma consulta existente (deve ser negado)

## Solução de Problemas

### Problemas Comuns

1. **Serviços não iniciam**: Verifique se as portas 8081, 8082, 8083, 5432 e 9092 não estão sendo utilizadas por outras aplicações.
2. **Erros de conexão com o banco de dados**: O container do PostgreSQL pode levar alguns segundos para inicializar. Se os serviços falharem ao conectar, eles tentarão novamente automaticamente.
3. **Falhas de autenticação**: Verifique se você está usando o nome de usuário e senha corretos.

### Visualizando Logs

Para visualizar os logs de um serviço específico:
```
docker-compose logs [nome-do-serviço]
```

Nomes de serviços disponíveis:
- scheduling-service
- notification-service
- history-service
- postgres
- kafka
- zookeeper
