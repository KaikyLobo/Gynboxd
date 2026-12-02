# Gynboxd — API REST

API do projeto Gynboxd. Serve os dados de eventos, locais e avaliações para o
aplicativo Android.

## O que você precisa ter instalado

- **JDK 21**
- **Docker Desktop** — precisa estar **aberto e rodando** antes de iniciar a aplicação
- **IntelliJ IDEA** (ou outra IDE com suporte a Maven)

Não é preciso instalar MySQL nem rodar nenhum script SQL na mão.

## Como rodar pela primeira vez

1. Abra o **Docker Desktop** e espere aparecer "Engine running"
2. No IntelliJ: `File → Open` → selecione `backend/pom.xml` → **Open as Project**
3. Espere o Maven baixar as dependências (uns 2 minutos na primeira vez)
4. No painel **Maven** (lateral direita): `gynboxd-api → Lifecycle → compile`
5. Rode a classe `GynboxdApiApplication`

Na primeira execução a aplicação baixa a imagem do MySQL, o que pode levar
mais um minuto.

> **Importante:** use o `compile` do Maven, e não o "Rebuild Project" do
> IntelliJ. O Rebuild recompila o Java mas **não copia** o
> `application.properties` nem as migrations para `target/classes`, e a
> aplicação sobe sem configuração nenhuma.

### O que tem que aparecer no log

```
Container gynboxd-api-db Started
Migrating schema `gynboxd` to version "1 - criar tabelas"
Migrating schema `gynboxd` to version "2 - dados iniciais"
Tomcat started on port 8080
```

## Banco de dados

O banco sobe sozinho junto com a aplicação (dependência
`spring-boot-docker-compose`, configurada pelo `compose.yaml`). Não rode
`docker compose up` na mão.

| Item | Valor |
|---|---|
| Host | `localhost` |
| Porta | **3307** (não 3306) |
| Banco | `gynboxd` |
| Usuário | `gynboxd` |
| Senha | `gynboxd` |
| Senha do root | `root` |

São credenciais de desenvolvimento local, por isso estão no repositório.

### Conectar pelo DBeaver

Crie uma conexão do tipo **MySQL** (não PostgreSQL) com os dados acima. Se der
erro de SSL, vá em *Driver properties* e ajuste:

- `allowPublicKeyRetrieval` = `true`
- `useSSL` = `false`

O MySQL 8.4 autentica com `caching_sha2_password` e precisa buscar a chave
pública do servidor; sem SSL isso é bloqueado por padrão.

## Migrations (Flyway)

As tabelas e os dados **não** são criados pelo Hibernate. Cada alteração do
banco é um arquivo numerado em `src/main/resources/db/migration`:

| Arquivo | O que faz |
|---|---|
| `V1__criar_tabelas.sql` | cria as 6 tabelas, chaves e índices |
| `V2__dados_iniciais.sql` | insere categorias, locais, usuários, eventos e avaliações |

Ao subir, o Flyway consulta a tabela `flyway_schema_history` e aplica só o que
ainda falta. Assim o banco de todo mundo fica igual, sem ninguém rodar SQL.

**Duas regras:**

- Arquivo que já rodou **nunca** é editado — o Flyway guarda uma assinatura de
  cada um e acusa erro se mudar. Correção vira um arquivo novo.
- O nome segue `V<número>__<descrição>.sql`, com **dois** underlines.

O Hibernate está em `ddl-auto=validate`: ele não cria nem altera nada, só
confere se as entidades Java batem com as tabelas. Se não baterem, a aplicação
não sobe e aponta o campo errado.

### Zerar o banco

```
docker rm -f gynboxd-api-db
docker volume rm backend_gynboxd-api-data
```

Na próxima execução o Flyway recria tudo do zero.

## Endpoints

Documentação interativa: **http://localhost:8080/swagger-ui.html**

| Método | Rota | O que faz |
|---|---|---|
| GET | `/eventos` | lista eventos; filtros `categoria`, `cidade`, `data`, `pagina`, `tamanho` |
| GET | `/eventos/{id}` | detalhe de um evento |
| GET | `/eventos/destaques` | eventos em alta na semana; parâmetro `limite` |
| GET | `/atividades` | feed de atividades; `pagina`, `tamanho` |

Os formatos seguem `documentacao/Contrato_API_Eventos.md` e
`documentacao/Contrato_API_Atividades.md`.

Exemplos:

```
GET /eventos?categoria=festa
GET /eventos?cidade=goiania&tamanho=5
GET /eventos/destaques?limite=5
```

O filtro de cidade ignora acento e maiúscula (`goiania` encontra `Goiânia`),
por causa da collation `utf8mb4_0900_ai_ci` definida no banco.

## Detalhes que valem saber

**A nota média não fica gravada.** Cada avaliação é uma linha em `registro`, e
a média sai de um `AVG` no banco a cada consulta. Para não fazer uma consulta
por evento, o serviço busca a página e depois agrega as notas de todos os ids
daquela página numa consulta só.

**Evento sem avaliação devolve `notaMedia: null` e `totalAvaliacoes: 0`**, não
nota zero.

**Erros seguem um formato único** (seção 6 do contrato), com `status`, `erro`,
`mensagem`, `caminho` e `timestamp`. Em erro 400 vem também a lista `campos`,
apontando **todos** os parâmetros inválidos de uma vez, e não só o primeiro.

**Os dados de demonstração são fictícios.** Os estabelecimentos foram
inventados; os bairros são reais de Goiânia. As avaliações foram escritas pela
equipe, e por isso não foram associadas a estabelecimentos que existem.

## O que ainda não existe

- Escrita: `POST`, `PUT` e `DELETE` não estão implementados — a API é só de leitura
- Login e cadastro no backend; a tabela `usuario` não tem e-mail nem senha
- Testes automatizados

## Estrutura

```
backend/
├── compose.yaml                 banco de dados (sobe junto com a aplicação)
├── pom.xml
└── src/main/
    ├── java/br/edu/pucgo/gynboxd/api/
    │   ├── dominio/             entidades JPA
    │   ├── repositorio/         consultas (Spring Data JPA)
    │   ├── servico/             regras e validações
    │   └── web/                 controllers, DTOs e tratamento de erros
    └── resources/
        ├── application.properties
        └── db/migration/        migrations do Flyway
```

## Tecnologias

Java 21 · Spring Boot 3.4 · Spring Data JPA (Hibernate) · Bean Validation ·
Flyway · MySQL 8.4 em Docker · springdoc-openapi (Swagger) · Maven
