# Instruções para Aplicar as Alterações de Senha

Este documento fornece instruções sobre como aplicar as alterações de senha que foram feitas no arquivo de changelog do Liquibase.

## Problema

O sistema estava enfrentando problemas de autenticação devido a hashes BCrypt incorretos para as senhas dos usuários no arquivo `scheduling-service/src/main/resources/db/changelog/changes/04-insert-initial-users.xml`. Os logs mostravam erros como "Failed to authenticate since password does not match stored value" e "Bad credentials".

## Solução

Os hashes BCrypt para as senhas dos usuários foram atualizados no arquivo de changelog do Liquibase. Para aplicar essas alterações, você precisa reiniciar os containers Docker para que o banco de dados seja recriado com os novos hashes.

## Passos para Aplicar as Alterações

1. Pare todos os containers em execução:
   ```
   docker-compose down
   ```

2. Remova os volumes para garantir que o banco de dados seja recriado:
   ```
   docker-compose down -v
   ```

3. Reconstrua e inicie os containers:
   ```
   docker-compose up --build
   ```

4. Aguarde até que todos os serviços estejam iniciados.

5. Teste a autenticação usando o Postman:
   - Abra o Postman
   - Carregue a coleção Hospital_API.postman_collection.json
   - Execute a requisição "Login como Médico" na pasta "1 - Autenticação"
   - Verifique se a resposta tem status 200 OK

6. Repita o teste para os usuários "nurse" e "patient" para garantir que todas as senhas foram atualizadas corretamente.

## Credenciais de Usuário

As credenciais de usuário permanecem as mesmas:

- **Médico**:
  - Username: doctor
  - Password: doctor123

- **Enfermeiro**:
  - Username: nurse
  - Password: nurse123

- **Paciente**:
  - Username: patient
  - Password: patient123

## Verificação

Após aplicar as alterações, você não deve mais ver erros de autenticação nos logs do serviço de agendamento. Se ainda houver problemas, verifique os logs para obter mais informações:

```
docker-compose logs scheduling-service
```