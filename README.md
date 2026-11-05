# FinanceApp — Projeto Final Android

Aplicativo de controle financeiro desenvolvido em Kotlin, Jetpack Compose e Material 3, com arquitetura MVVM, Retrofit, Navigation Compose, StateFlow e DataStore. O pacote também inclui a API PHP baseada nos arquivos de CRUD de transações fornecidos pelo professor, ampliada para usuários, contas e categorias, além do script SQL para o MySQL.

## Funcionalidades implementadas

- Cadastro de usuário e login remoto (senha armazenada no MySQL com `password_hash`).
- Sessão persistida localmente com DataStore.
- Dashboard com saldo, entradas, saídas e resumo dos cadastros.
- CRUD de transações, contas e categorias.
- Relacionamentos: usuário → contas/categorias/transações; transação → conta e categoria.
- Listagens com `LazyColumn`.
- Configurações persistidas: tema escuro, notificações (preferência), nome exibido e ordenação das transações.
- Navegação inferior entre Início, Transações, Contas, Categorias e Configurações.

## 1. Preparar o MySQL e PHP (XAMPP)

1. Inicie Apache e MySQL no XAMPP.
2. Abra `http://localhost/phpmyadmin`.
3. Se for uma instalação nova, importe `backend/database.sql`. O nome do banco é `transactions`, igual ao arquivo `conection.php` do professor.
4. Se você já criou o banco `transactions` com a API antiga do professor e quer preservar os registros, faça backup e execute `backend/migration_professor_database.sql` em vez de importar `database.sql`. A migração cria usuários/contas/categorias e associa os registros antigos ao usuário `migrado` (senha `1234`).
5. Copie a pasta `backend/finance_api` para `C:\xampp\htdocs\finance_api`.
6. Confira host, usuário e senha do MySQL em `backend/finance_api/conection.php` (padrão XAMPP: usuário `root`, senha vazia).
7. Teste no navegador: `http://localhost/finance_api/`. É normal aparecer uma resposta de erro de rota/arquivo, pois a API é composta por endpoints específicos. Para testar a conexão, abra `http://localhost/finance_api/login.php` via cliente HTTP com POST JSON.

### Integração com os arquivos do professor

Os nomes dos endpoints de transação foram mantidos (`transactions.php`, `insert_transaction.php`, `update_transaction.php` e `delete_transaction.php`). O arquivo `conection.php` segue o padrão do material enviado pelo professor e conecta ao banco `transactions`. Para cumprir o Projeto Final, os endpoints foram ampliados: agora recebem `userId`, filtram os registros por usuário e aceitam `categoryId` e `accountId`. A API original isolada não possuía autenticação nem as tabelas de usuários, contas e categorias.

Endpoints utilizados:

- `POST /register.php` — `{ "name": "Nome", "username": "usuario", "password": "1234" }`
- `POST /login.php` — `{ "username": "usuario", "password": "1234" }`
- `GET /transactions.php?userId=1`
- `POST /insert_transaction.php`, `POST /update_transaction.php`, `POST /delete_transaction.php`
- `GET/POST/PUT/DELETE /categories.php`
- `GET/POST/PUT/DELETE /accounts.php`

## 2. Configurar o endereço da API no Android

O padrão está configurado para o **emulador Android**:

```text
http://10.0.2.2/finance_api/
```

Se estiver usando um celular físico, ele precisa estar na mesma rede do computador. Descubra o IPv4 do computador (`ipconfig` no Windows) e substitua o endereço na compilação:

```bash
./gradlew assembleDebug -PAPI_BASE_URL=http://192.168.0.100/finance_api/
```

Troque `192.168.0.100` pelo IPv4 real do computador. Também permita o Apache no Firewall do Windows. O app está configurado para HTTP local (`usesCleartextTraffic`), adequado ao ambiente de desenvolvimento da atividade; para publicação real, use HTTPS.

## 3. Abrir e executar

1. Abra a pasta `FinanceApp` no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Inicie o Apache e o MySQL.
4. Execute o app no emulador ou aparelho.
5. Na primeira execução, use **Não tenho conta · Cadastrar**. A API cria automaticamente a categoria `Geral` e a conta `Principal` do usuário.

Para gerar o APK:

```bash
./gradlew assembleDebug
```

No Windows:

```bat
gradlew.bat assembleDebug
```

O APK de debug será gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## 4. Observações importantes

- O ZIP original do FinanceApp não continha backend. O arquivo API enviado pelo professor continha somente conexão e CRUD básico de transações; por isso, esses endpoints foram ampliados para suportar login, isolamento por usuário e as tabelas relacionadas. É necessário importar o SQL (ou executar a migração, caso já exista o banco antigo) e iniciar o servidor para o login remoto funcionar.
- A autenticação é simples e apropriada para demonstração acadêmica em rede local. Ela não implementa tokens de sessão, proteção contra ataques automatizados ou infraestrutura de produção. Não reutilize senhas reais.
- A opção de notificações é uma preferência persistida no DataStore; o envio de notificações locais ainda não foi implementado.
- O backend aplica filtro por `user_id` nas operações e valida se contas/categorias relacionadas pertencem ao usuário da transação.
- O endereço padrão `10.0.2.2` funciona no emulador, não em um celular físico.

## Estrutura adicional

```text
backend/
├── database.sql
├── migration_professor_database.sql
├── material_professor_original/  (arquivos originais recebidos)
└── finance_api/
    ├── conection.php
    ├── config.php
    ├── register.php
    ├── login.php
    ├── transactions.php
    ├── insert_transaction.php
    ├── update_transaction.php
    ├── delete_transaction.php
    ├── accounts.php
    └── categories.php
```
