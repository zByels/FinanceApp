# FinanceApp — Projeto Final Android

Aplicativo de controle financeiro desenvolvido em Kotlin, Jetpack Compose e Material 3, com arquitetura MVVM, Retrofit, Navigation Compose, StateFlow e DataStore. O projeto utiliza uma API em PHP para comunicar o aplicativo Android com o banco de dados MySQL. A API foi baseada nos arquivos de CRUD de transações fornecidos pelo professor e ampliada para usuários, contas e categorias.

## Funcionalidades implementadas

- Cadastro de usuário e login remoto (senha armazenada no MySQL com `password_hash`).
- Sessão persistida localmente com DataStore.
- Dashboard com saldo, entradas, saídas e resumo dos cadastros.
- CRUD de transações, contas e categorias.
- Relacionamentos: usuário → contas/categorias/transações; transação → conta e categoria.
- Listagens com `LazyColumn`.
- Configurações persistidas: tema escuro, notificações (preferência), nome exibido e ordenação das transações.
- Navegação inferior entre Início, Transações, Contas, Categorias e Configurações.

## 1. Preparar o MySQL e PHP com WampServer

1. Abra o WampServer e aguarde o ícone ficar verde, indicando que os serviços necessários foram iniciados.
2. Abra o phpMyAdmin pelo endereço `http://localhost/phpmyadmin`.
3. Para uma instalação nova, importe o arquivo `backend/database.sql`. O nome do banco criado é `transactions`.
4. Se você já possui o banco `transactions` da API antiga do professor e deseja preservar os registros, faça um backup e execute `backend/migration_professor_database.sql` em vez de importar `database.sql`. A migração cria usuários, contas e categorias e associa os registros antigos ao usuário `migrado` (senha `1234`).
5. Copie a pasta `backend/finance_api` para a pasta `www` do WampServer. O caminho esperado é:

   ```text
   C:\wamp64\www\finance_api
   ```

6. Confira as credenciais de acesso ao MySQL no arquivo `backend/finance_api/conection.php`. Elas precisam corresponder às configurações do MySQL do seu WampServer. Em muitas instalações locais do WampServer, o usuário padrão é `root` e a senha fica vazia, mas confirme as credenciais configuradas no seu computador.
7. Teste se a pasta da API está acessível pelo navegador:

   ```text
   http://localhost/finance_api/
   ```

   A página inicial pode retornar uma mensagem de rota ou método não permitido; isso não significa necessariamente que a conexão falhou. Os endpoints devem ser testados com as requisições HTTP esperadas. Por exemplo, `login.php` recebe uma requisição `POST` com JSON, não um acesso comum pelo navegador.

### Integração com os arquivos do professor

Os nomes dos endpoints de transação foram mantidos (`transactions.php`, `insert_transaction.php`, `update_transaction.php` e `delete_transaction.php`). O arquivo `conection.php` segue o padrão do material enviado pelo professor e conecta ao banco `transactions`. Para atender aos requisitos do projeto final, os endpoints foram ampliados: recebem `userId`, filtram os registros por usuário e aceitam `categoryId` e `accountId`. A API original isolada não possuía autenticação nem as tabelas de usuários, contas e categorias.

Endpoints utilizados:

- `POST /register.php` — `{ "name": "Nome", "username": "usuario", "password": "1234" }`
- `POST /login.php` — `{ "username": "usuario", "password": "1234" }`
- `GET /transactions.php?userId=1`
- `POST /insert_transaction.php`, `POST /update_transaction.php`, `POST /delete_transaction.php`
- `GET/POST/PUT/DELETE /categories.php`
- `GET/POST/PUT/DELETE /accounts.php`

## 2. Configurar o endereço da API no Android

O endereço padrão está configurado para o **emulador Android**, considerando que o WampServer está rodando no mesmo computador:

```text
http://10.0.2.2/finance_api/
```

Se estiver usando um celular físico conectado à mesma rede Wi-Fi do computador:

1. Descubra o IPv4 do computador executando `ipconfig` no Prompt de Comando do Windows.
2. Verifique se o Apache do WampServer está permitido no Firewall do Windows.
3. Gere o APK substituindo o endereço pelo IPv4 real do computador:

```bash
./gradlew assembleDebug -PAPI_BASE_URL=http://192.168.0.100/finance_api/
```

Troque `192.168.0.100` pelo IPv4 real do computador. O celular e o computador precisam estar na mesma rede. O WampServer/Apache também precisa aceitar conexões pela rede local; dependendo da configuração, pode ser necessário ajustar as permissões do Apache e do Firewall.

O aplicativo está configurado para HTTP local (`usesCleartextTraffic`), adequado ao ambiente de desenvolvimento da atividade. Para disponibilizar o aplicativo publicamente, hospede a API e o banco em um servidor apropriado e utilize HTTPS.

## 3. Abrir e executar o aplicativo

1. Abra a pasta `FinanceApp` no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Inicie o WampServer e confirme que os serviços estão ativos (ícone verde).
4. Confirme que o banco `transactions` existe no MySQL e que a pasta `finance_api` está em `C:\wamp64\www\finance_api`.
5. Execute o aplicativo no emulador Android ou em um aparelho configurado com o endereço correto da API.
6. Na primeira execução, use **Não tenho conta · Cadastrar**. A API cria automaticamente a categoria `Geral` e a conta `Principal` do usuário.

### Gerar o APK

No terminal do Android Studio, na pasta raiz do projeto, execute:

```bash
./gradlew assembleDebug
```

No Windows, também é possível executar:

```bat
gradlew.bat assembleDebug
```

O APK de debug será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 4. Observações importantes

- O projeto Android e a API PHP são partes separadas. O APK não contém o servidor PHP nem o banco MySQL; o WampServer precisa estar em execução e acessível para as operações remotas funcionarem.
- O banco de dados deve ser importado no phpMyAdmin do WampServer usando `backend/database.sql` (instalação nova) ou `backend/migration_professor_database.sql` (migração de uma base antiga compatível).
- A autenticação é simples e apropriada para demonstração acadêmica em rede local. Ela não implementa tokens de sessão, proteção contra ataques automatizados ou infraestrutura de produção. Não reutilize senhas reais.
- A opção de notificações é uma preferência persistida no DataStore; o envio de notificações locais ainda não foi implementado.
- O backend aplica filtro por `user_id` nas operações e valida se contas/categorias relacionadas pertencem ao usuário da transação.
- O endereço `10.0.2.2` funciona no emulador Android, não em um celular físico. Em um aparelho físico, utilize o IPv4 do computador ou o endereço público de um servidor hospedado.
- O endereço `localhost` no celular aponta para o próprio celular, não para o computador que está executando o WampServer.

## Estrutura do backend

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
