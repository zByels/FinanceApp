# API do professor integrada ao FinanceApp

A pasta `finance_api` mantém os mesmos nomes de arquivos e operações da API enviada pelo professor:

- `conection.php`: conecta ao MySQL no banco `transactions`.
- `transactions.php`: lista transações.
- `insert_transaction.php`: insere transações.
- `update_transaction.php`: atualiza transações.
- `delete_transaction.php`: exclui transações.

Para atender aos requisitos do Projeto Final, os endpoints de transação foram ampliados para exigir `userId` e aceitar `categoryId` e `accountId`. Também foram adicionados `register.php`, `login.php`, `accounts.php` e `categories.php`.

## Banco de dados

- Banco novo: importe `database.sql`.
- Banco antigo já criado com a API do professor: faça backup e execute `migration_professor_database.sql`.

A migração preserva as transações anteriores e as associa ao usuário `migrado`, senha `1234`. Esse login serve somente para consultar os registros antigos da atividade; altere a senha ou remova o usuário quando não precisar mais dele.

## Observação

O projeto foi preparado para XAMPP com MySQL/MariaDB, usuário `root` e senha vazia. Ajuste essas informações em `finance_api/conection.php` quando necessário.
