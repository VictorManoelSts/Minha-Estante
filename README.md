# Minha Estante 📚

Minha Estante é uma API REST para organizar uma coleção pessoal de livros e acompanhar o progresso de leitura. Permite cadastrar, consultar, atualizar e excluir livros, além de combinar filtros por título, autor, gênero, formato e status. O projeto foi desenvolvido individualmente para a atividade acadêmica das Aulas 10 e 11.

## Tecnologias e arquitetura

- Java 21, Spring Boot 4.1.2, Spring MVC, Spring Data JPA, Jakarta Bean Validation e Lombok.
- PostgreSQL 15 no Docker Compose, Maven Wrapper e JAR executável.
- Springdoc OpenAPI 3.2.1, Swagger UI, Spring Boot Actuator e logs com SLF4J e Logback.
- JUnit Jupiter 6.0.3, Mockito, MockMvc e testes de integração com PostgreSQL.

| Camada | Responsabilidade |
| --- | --- |
| `controller` | Recebe requisições HTTP e retorna as respostas da API. |
| `dto` e `enums` | Definem os campos de entrada e saída e seus valores enumerados. |
| `service` | Aplica as regras de leitura e coordena as operações de persistência. |
| `repository` | Acessa o PostgreSQL via Spring Data JPA e combina os filtros. |
| `model` | Mapeia a entidade `Livro`, identificada por UUID. |
| `exception` | Converte exceções de negócio e de validação em respostas HTTP. |

## Executar com Docker Compose (recomendado)

Use o PowerShell no Windows e execute os comandos na ordem indicada.

### 1. Preparar o ambiente e clonar o repositório

Instale o **JDK 21**, o **Git** e o **Docker Desktop** com Docker Compose. Abra o Docker Desktop e aguarde a inicialização. O Maven Wrapper baixa a distribuição do Maven quando necessário e resolve as dependências do projeto, então o primeiro build precisa de acesso aos repositórios Maven. Reserve as portas locais `5432` e `8080` para o PostgreSQL e a API.

```powershell
java -version
javac -version
git --version
docker compose version
docker info --format '{{.ServerVersion}}'

git clone https://github.com/VictorManoelSts/Minha-Estante.git
Set-Location .\Minha-Estante
```

### 2. Criar o arquivo .env

```powershell
Copy-Item .env.example .env
notepad .env
```

Salve o arquivo com os valores abaixo, substituindo os exemplos de usuário e senha por credenciais próprias. Use `minha_estante` como banco da aplicação neste tutorial.

```dotenv
POSTGRES_DB=minha_estante
POSTGRES_USER=seu_usuario
POSTGRES_PASSWORD='substitua_por_uma_senha_propria'
```

As aspas simples no arquivo permitem que o Compose leia caracteres como `$` na senha sem interpolação. Digite a senha sem as aspas delimitadoras quando o PowerShell solicitar o valor. Mantenha o `.env` fora do Git, conforme a regra do `.gitignore`. Ao retomar um projeto já configurado, reutilize seu `.env`.

### 3. Subir o PostgreSQL e preparar o banco de testes

```powershell
docker compose up -d --wait postgres
docker compose ps postgres
```

Prossiga quando o serviço `postgres` estiver saudável. Use o mesmo usuário definido em `POSTGRES_USER`. O bloco abaixo consulta os bancos existentes e cria `minha_estante_test` somente quando necessário.

```powershell
$UsuarioPostgres = Read-Host 'Informe o valor de POSTGRES_USER'
$BancoTesteExiste = docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U $UsuarioPostgres -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname = 'minha_estante_test'"
if ($LASTEXITCODE -ne 0) { throw 'Falha ao consultar o PostgreSQL.' }
if ($BancoTesteExiste -ne '1') {
    docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U $UsuarioPostgres -d postgres -c 'CREATE DATABASE minha_estante_test'
    if ($LASTEXITCODE -ne 0) { throw 'Falha ao criar minha_estante_test.' }
}
```

### 4. Configurar e rodar os testes

No mesmo PowerShell, informe a senha definida em `POSTGRES_PASSWORD`.

```powershell
$env:TEST_DB_URL = 'jdbc:postgresql://localhost:5432/minha_estante_test'
$env:TEST_DB_USER = $UsuarioPostgres
$env:TEST_DB_PASSWORD = Read-Host 'Informe o valor de POSTGRES_PASSWORD'

.\mvnw.cmd clean test
```

Prossiga após encontrar `BUILD SUCCESS` e conferir o resumo dos testes.

### 5. Gerar o JAR e iniciar a API

```powershell
.\mvnw.cmd clean package
Get-Item .\target\minha-estante-0.0.1-SNAPSHOT.jar
```

`clean` limpa os artefatos anteriores de `target`. `package` compila a aplicação, executa novamente os testes e gera o JAR executável. Depois de confirmar `BUILD SUCCESS`, construa a imagem e suba a API.

```powershell
docker compose up --build -d api
docker compose ps
docker compose logs --tail=50 api
```

O Dockerfile copia o JAR já gerado para uma imagem com Java 21 JRE e executa `java -jar app.jar`. O Compose aguarda o healthcheck do PostgreSQL antes de iniciar a API. Aguarde a mensagem de inicialização do Spring Boot nos logs antes de enviar requisições.

### 6. Verificar a API e encerrar os serviços

```powershell
(Invoke-WebRequest -UseBasicParsing 'http://localhost:8080/livros').Content
(Invoke-RestMethod 'http://localhost:8080/actuator/health').status
```

Em um banco principal novo, a listagem deve retornar `[]` e a saúde deve retornar `UP`. Abra a [Swagger UI](http://localhost:8080/swagger-ui.html) para cadastrar um livro com o exemplo deste README e consultar o resultado.

```powershell
docker compose logs --tail=50 api
docker compose down
```

`docker compose down` encerra os serviços e preserva o volume com os dados.

## Executar localmente com Maven, IntelliJ ou JAR

Prepare o `.env` conforme o tutorial Docker. Se o container da API estiver ativo, execute `docker compose stop api` para liberar a porta `8080`. Inicie apenas o banco e configure o profile `dev`.

```powershell
docker compose up -d --wait postgres
$env:DB_URL = 'jdbc:postgresql://localhost:5432/minha_estante'
$env:DB_USER = Read-Host 'Informe o valor de POSTGRES_USER'
$env:DB_PASSWORD = Read-Host 'Informe o valor de POSTGRES_PASSWORD'
$env:SPRING_PROFILES_ACTIVE = 'dev'

.\mvnw.cmd spring-boot:run
```

No **IntelliJ**, abra o projeto Maven, selecione o JDK 21 e crie ou edite a configuração **Run** da classe `MinhaEstanteApplication`. No campo **Environment variables**, adicione `DB_URL` com a URL local acima, `DB_USER` e `DB_PASSWORD` com as credenciais do seu `.env`, e `SPRING_PROFILES_ACTIVE=dev`. Execute a configuração. Em execução direta, defina essas variáveis explicitamente, pois o Spring Boot não carrega o `.env` do Compose.

Com o JAR já empacotado, você também pode executá-lo com as mesmas variáveis no PowerShell.

```powershell
java -jar .\target\minha-estante-0.0.1-SNAPSHOT.jar
```

Em outro PowerShell, confira a API com `(Invoke-WebRequest -UseBasicParsing 'http://localhost:8080/livros').StatusCode`. O resultado esperado é `200`. Encerre a aplicação local com **Ctrl+C** ou pelo botão **Stop** do IntelliJ. Depois, use `docker compose down` para encerrar o PostgreSQL e preservar os dados.

| Ambiente da API | Profile | URL JDBC para `POSTGRES_DB=minha_estante` |
| --- | --- | --- |
| Windows, via IntelliJ, Maven ou JAR | `dev` | `jdbc:postgresql://localhost:5432/minha_estante` |
| Container da API | `prod`, definido no Compose | `jdbc:postgresql://postgres:5432/minha_estante` |

Ambos os profiles usam `spring.jpa.hibernate.ddl-auto=update`. O profile `dev` exibe SQL e o `prod` mantém essa exibição desativada.

## Testes automatizados

| Tipo | O que verifica |
| --- | --- |
| Unitários com JUnit Jupiter 6.0.3 e Mockito | Regras de negócio do service com repositório simulado, tratamento de exceções e configuração do inicializador de testes. |
| Camada web com MockMvc e service simulado | Requisições, validações, códigos HTTP e o contrato publicado em `/v3/api-docs`. |
| Integração com PostgreSQL | Carregamento do contexto Spring e persistência e filtros no repositório. |

A suíte completa exige `TEST_DB_URL`, `TEST_DB_USER` e `TEST_DB_PASSWORD` no ambiente do processo. O `TestDatabaseInitializer` exige uma URL JDBC PostgreSQL terminada em `/minha_estante_test`, sem parâmetros, e configura a conexão e a atualização do esquema antes de carregar os contextos de integração. Use um banco dedicado à suíte. Para rodar os testes, basta configurar `TEST_DB_*`. O inicializador dá precedência a esses valores sobre a configuração comum e a suíte não precisa de `DB_*`.

Com o banco dedicado disponível e as variáveis configuradas conforme os passos 3 e 4, rode `.\mvnw.cmd clean test`. Para rodar somente os testes de persistência, use `.\mvnw.cmd "-Dtest=LivroRepositoryTest" test`.

A última execução validada da suíte aprovou **46 testes**, sem falhas, erros ou testes ignorados. O total pode mudar à medida que o projeto evoluir. Ao rodar localmente, confira `BUILD SUCCESS` e o resumo `Tests run`, `Failures`, `Errors` e `Skipped`. Em caso de falha, consulte o primeiro erro relevante no console e os relatórios em `target/surefire-reports`.

## API de livros

A URL base é `http://localhost:8080`. Use o UUID devolvido no campo `id` ao cadastrar um livro para testar as rotas por ID.

| Método | Endpoint | Operação | Sucesso | Erros previstos |
| --- | --- | --- | --- | --- |
| `POST` | `/livros` | Cadastra um livro e devolve o registro criado. | `201 Created` | `400` |
| `GET` | `/livros` | Lista livros e aplica os filtros informados. | `200 OK`, com uma lista | `400` |
| `GET` | `/livros/{id}` | Busca um livro pelo UUID. | `200 OK`, com o livro | `400`, `404` |
| `PUT` | `/livros/{id}` | Atualiza os dados e devolve o registro atualizado. | `200 OK`, com o livro | `400`, `404` |
| `DELETE` | `/livros/{id}` | Exclui um livro pelo UUID. | `204 No Content` | `400`, `404` |

`400 Bad Request` indica, por exemplo, JSON inválido, dados que violam as regras abaixo, filtro de enum inválido ou UUID malformado. `404 Not Found` indica que um UUID válido não corresponde a um livro cadastrado.

### Campos de cadastro e atualização

| Campo | Obrigatório | Regra |
| --- | --- | --- |
| `titulo` | Sim | Texto não vazio, com até 256 caracteres. |
| `autor` | Sim | Texto não vazio, com até 256 caracteres. |
| `paginas` | Sim | Inteiro maior ou igual a 1. |
| `genero` | Sim | Valor do enum `Genero`. |
| `tipoLeitura` | Sim | Valor do enum `TipoLeitura`. |
| `paginaAtual` | Opcional | Inteiro entre 0 e `paginas`, inclusive. Padrão `0`. |
| `statusLeitura` | Opcional | Valor do enum `StatusLeitura`. Padrão `QUERO_LER`. |

O **PUT** exige todos os campos obrigatórios. Se `paginaAtual` ou `statusLeitura` forem omitidos ou enviados como `null`, o campo é atualizado para seu valor padrão. Essa regra também se aplica ao cadastro.

| Enum | Valores aceitos |
| --- | --- |
| `genero` | `FANTASIA`, `FICCAO_CIENTIFICA`, `ROMANCE`, `TERROR`, `SUSPENSE`, `MISTERIO`, `DISTOPIA`, `AVENTURA`, `DRAMA`, `DESENVOLVIMENTO_PESSOAL`, `AUTOAJUDA`, `LIVROS_TECNICOS`, `RELIGIOSO`, `OUTROS` |
| `tipoLeitura` | `FISICO`, `EBOOK`, `AMBOS` |
| `statusLeitura` | `LENDO`, `LIDO`, `QUERO_LER` |

### Exemplos para Postman ou Swagger UI

Envie o JSON com `Content-Type: application/json` em `POST /livros`. A resposta inclui os campos do livro e o `id` gerado.

```json
{
  "titulo": "O Hobbit",
  "autor": "J. R. R. Tolkien",
  "paginas": 310,
  "genero": "FANTASIA",
  "tipoLeitura": "FISICO"
}
```

Para registrar o progresso, envie este JSON em `PUT /livros/{id}`, substituindo `{id}` pelo valor retornado.

```json
{
  "titulo": "O Hobbit",
  "autor": "J. R. R. Tolkien",
  "paginas": 310,
  "genero": "FANTASIA",
  "tipoLeitura": "FISICO",
  "paginaAtual": 42,
  "statusLeitura": "LENDO"
}
```

### Filtros

Em `GET /livros`, os cinco filtros são opcionais e cumulativos. `titulo` e `autor` aceitam trechos sem distinção entre maiúsculas e minúsculas. `genero`, `tipoLeitura` e `statusLeitura` selecionam o valor exato do enum. Uma consulta sem correspondências retorna `[]`.

```http
GET /livros?titulo=hobbit
GET /livros?autor=tolkien
GET /livros?genero=FANTASIA
GET /livros?tipoLeitura=FISICO&statusLeitura=LENDO
GET /livros?titulo=hobbit&genero=FANTASIA
```

## Swagger e Actuator

Os endereços abaixo estão disponíveis com a API em execução nos profiles `dev` e `prod`.

| Recurso | Endereço | Uso |
| --- | --- | --- |
| Swagger UI | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) | Explorar os endpoints e executar requisições pelo navegador com **Try it out**. |
| OpenAPI JSON | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) | Consultar a especificação gerada, incluindo parâmetros, esquemas e respostas. |
| Actuator | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) | Verificar o estado de saúde da aplicação. |

O Actuator expõe `health` via HTTP. O status `UP` indica que as verificações de saúde configuradas passaram. A correção das regras de negócio deve ser verificada pelos testes e pela execução das operações da API.

## Docker, persistência e logs

Uma **imagem** é o pacote usado para criar um **container**, que é uma instância dessa imagem. O Dockerfile prepara a imagem da API com o JAR executável. O `.dockerignore` limita o contexto de build ao Dockerfile e ao JAR esperado em `target`. Com o JAR pronto, use `docker build -t minha-estante-api .` caso precise gerar apenas a imagem.

O Docker Compose configura os serviços `api` e `postgres`, suas credenciais, rede e volume. A API alcança o banco pelo hostname `postgres` na rede interna do Compose. No Windows, o Compose publica a API em `127.0.0.1:8080` e o PostgreSQL em `127.0.0.1:5432`.

O volume `postgres_data` guarda os arquivos do PostgreSQL entre recriações dos containers. Use `docker compose ps` para verificar os serviços, `docker compose logs --tail=50 api` para consultar os registros ou adicione `-f` para acompanhá-los. A API usa SLF4J com Logback para registrar eventos como cadastro, atualização e solicitação de exclusão com o UUID do livro.

Use `docker compose down` para encerrar os serviços. Evite **`docker compose down -v`**, pois ele remove o volume e apaga os bancos armazenados nele. Alterar `POSTGRES_PASSWORD` no `.env` não muda a senha de um usuário em um volume já inicializado. Reutilize a credencial original ou atualize a senha no PostgreSQL com uma conta autorizada e sincronize o `.env` e as variáveis usadas pela aplicação e pelos testes.

## Resolução de problemas

| Sintoma | Verificação ou solução |
| --- | --- |
| Docker Desktop desligado ou falha ao conectar ao daemon | Abra o Docker Desktop, aguarde a inicialização e confirme com `docker info`. Se `docker` não for reconhecido, confirme a instalação e reabra o PowerShell. |
| Porta 8080 ou 5432 ocupada | Use `Get-NetTCPConnection -State Listen -LocalPort 8080,5432` para identificar a porta e o processo em `OwningProcess`. Encerre a instância conflitante se for seguro, ou use `docker compose stop api` ao mudar para execução local. |
| Banco de testes inexistente | Execute o passo 3 e confira se `TEST_DB_URL` termina com `/minha_estante_test`. |
| Falha de autenticação no PostgreSQL | Compare o usuário, o banco e a senha com as credenciais do volume em uso. Se o volume já existia, confira a senha original antes de recriar os containers. |
| Variáveis de ambiente ausentes | Confira se o `.env` está na raiz para o Compose, se `DB_*` está na configuração da API local e se `TEST_DB_*` está no mesmo PowerShell que executa o Maven. |
| Falha nos testes de integração Maven | Confirme que o Postgres está saudável, teste a porta com `Test-NetConnection localhost -Port 5432` e consulte o primeiro erro em `target/surefire-reports`. Verifique o banco de testes e as três variáveis antes de repetir `.\mvnw.cmd clean test`. |
| JAR inexistente ou desatualizado | Confira o caminho e a data com `Get-Item .\target\minha-estante-0.0.1-SNAPSHOT.jar`, rode `.\mvnw.cmd clean package` e depois `docker compose up --build -d api`. |
| Swagger indisponível após alterações | Consulte `/v3/api-docs` e os logs de inicialização. Reinicie a API local ou gere o JAR e reconstrua a imagem para carregar o código atualizado. Depois, recarregue `/swagger-ui.html`. |
| Actuator retorna `DOWN` | Verifique `docker compose ps` e `docker compose logs --tail=50 api postgres`. Confira a conexão e as credenciais e consulte novamente o endpoint após corrigir a causa. |

## Evidências e relatório acadêmico

A pesquisa conceitual e o estudo de caso das Aulas 10 e 11 são apresentados em relatório separado. As etapas anteriores registraram a execução da suíte, do JAR e do Docker Compose, além de requisições CRUD, filtros, logs e a verificação de saúde.

## Referências

- [Documentação do Spring Boot](https://docs.spring.io/spring-boot/reference/)
- [Guia do JUnit](https://docs.junit.org/)
- [Documentação do Mockito](https://site.mockito.org/)
- [Ciclo de vida do Maven](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
- [Documentação do Docker](https://docs.docker.com/)
