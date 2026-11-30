# Contrato da API — Eventos (Gynboxd)

> **Status:** rascunho aguardando revisão do time
> **Escopo:** rotas `GET /eventos` e `GET /eventos/{id}`
> **Destino no repositório:** `documentacao/Contrato_API_Eventos.md`

O Gynboxd é um app de avaliações sinceras de rolês em Goiânia (bares, cafés, festas e festivais). Este documento define o que o backend (Spring Boot + MySQL) devolve e o que o app Android espera receber. Os campos foram derivados do que as telas já exibem (`EventoActivity`, `DiarioActivity`, `MainActivity`).

---

## 1. Convenções gerais

| Item | Regra |
|---|---|
| Formato | JSON, codificação UTF-8 |
| Nome das chaves | `camelCase`, sem acento |
| Campos sem valor | `null` explícito (a chave sempre existe) |
| Datas | ISO 8601. Data pura: `YYYY-MM-DD`. Data com horário: `YYYY-MM-DDThh:mm:ss±hh:mm` |
| Ids | número inteiro |
| Erros | formato único (seção 6) |

**Por que `data` é só dia (sem horário):** o app formata datas em UTC (`EventoActivity`). Mandar horário com fuso (`-03:00`) pode fazer o app exibir o dia anterior. Com `YYYY-MM-DD`, o Android converte assim:

```java
long utcMillis = LocalDate.parse("2026-09-05")
        .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
```

---

## 2. Campos do evento

| Campo | Tipo | Obrigatório | Descrição / exemplo |
|---|---|---|---|
| `id` | número (inteiro) | sim | Identificador. `42` |
| `nome` | texto | sim | Nome do rolê. `"Deboxe"` |
| `ano` | número (inteiro) | sim | Ano do evento, ou de abertura do lugar. `2026` |
| `data` | data ISO 8601 (`YYYY-MM-DD`) | não | Dia do evento. `null` para lugares fixos (cafés, bares). `"2026-09-05"` |
| `local` | texto | sim | Bairro ou setor. `"Setor Marista"` |
| `cidade` | texto | sim | `"Goiânia"` |
| `categoria` | texto (slug fixo) | sim | Um de: `bar`, `cafe`, `festa`, `festival`, `show`, `automotivo` |
| `tags` | lista de textos | não | Rótulos livres. `["Eletrofunk", "Automotivo"]`. Pode ser `[]` |
| `imagemUrl` | URL (texto) | não | Capa. `null` → o app usa `capa_padrao` |
| `descricao` | texto | não | `null` → o app mostra "Descrição ainda não cadastrada." |
| `notaMedia` | número (0 a 5, passo 0,5) | não | Média do público. `null` se ninguém avaliou (o app mostra "—") |
| `totalAvaliacoes` | número (inteiro) | sim | `0` quando não há avaliações |

### Mapeamento com o app

| O que o app mostra | Campo |
|---|---|
| Nome na tela de detalhe | `nome` |
| Subtítulo "05-09-2026 · Automotivo" | `data` + `categoria` |
| Local ("Setor Marista") | `local` |
| "Palavrear livraria & café 2019" | `nome` + `ano` |
| Capa | `imagemUrl` |
| "4.2 — média de 12,4k avaliações" | `notaMedia` + `totalAvaliacoes` |
| Tags (Eletrofunk, Automotivo, Festa) | `tags` |

---

## 3. `GET /eventos`

Lista eventos. Todos os filtros são opcionais e combináveis (AND).

### Filtros

| Parâmetro | Formato | Exemplo | Comportamento |
|---|---|---|---|
| `categoria` | slug da lista de categorias | `?categoria=festa` | igualdade |
| `cidade` | texto | `?cidade=Goiânia` | igualdade, sem diferenciar maiúsculas e acentos |
| `data` | `YYYY-MM-DD` | `?data=2026-09-05` | eventos naquele dia |

### Paginação

| Parâmetro | Tipo | Padrão | Limite |
|---|---|---|---|
| `pagina` | inteiro | `0` | começa em 0 |
| `tamanho` | inteiro | `20` | máximo `50` |

### Resposta

`200 OK` com envelope:

| Campo | Tipo | Descrição |
|---|---|---|
| `conteudo` | lista de eventos | itens da página (pode ser `[]`) |
| `pagina` | número | página atual |
| `tamanho` | número | itens por página |
| `totalElementos` | número | total de itens que casam com os filtros |
| `totalPaginas` | número | total de páginas |

> **Regra:** filtros que não encontram nada retornam `200` com `"conteudo": []`. Nunca `404`.

---

## 4. `GET /eventos/{id}`

Retorna **um objeto** com os mesmos campos de um item da lista (seção 2), sem envelope. Assim o Android usa a mesma classe modelo nas duas telas.

| Situação | Resposta |
|---|---|
| Evento existe | `200` com o objeto |
| `id` não é número | `400` |
| `id` não existe | `404` |

---

## 5. Exemplo de sucesso

`GET /eventos?cidade=Goiânia`

```json
{
  "conteudo": [
    {
      "id": 42,
      "nome": "Deboxe",
      "ano": 2026,
      "data": "2026-09-05",
      "local": "Setor Marista",
      "cidade": "Goiânia",
      "categoria": "festa",
      "tags": ["Eletrofunk", "Automotivo"],
      "imagemUrl": "https://api.gynboxd.com.br/imagens/eventos/42.jpg",
      "descricao": "Evento da Imperium Eventos com eletrofunk e som automotivo.",
      "notaMedia": 4.5,
      "totalAvaliacoes": 124
    },
    {
      "id": 7,
      "nome": "Palavrear livraria & café",
      "ano": 2016,
      "data": null,
      "local": "Setor Sul",
      "cidade": "Goiânia",
      "categoria": "cafe",
      "tags": [],
      "imagemUrl": null,
      "descricao": null,
      "notaMedia": null,
      "totalAvaliacoes": 0
    }
  ],
  "pagina": 0,
  "tamanho": 20,
  "totalElementos": 2,
  "totalPaginas": 1
}
```

O segundo item cobre o caso "lugar fixo, sem data, sem imagem e sem avaliações". O app precisa tratar todos esses `null` sem quebrar.

`GET /eventos/42` devolve apenas o primeiro objeto.

---

## 6. Erros

Formato único para toda a API:

| Campo | Tipo | Descrição |
|---|---|---|
| `status` | número | código HTTP |
| `erro` | texto | nome curto do erro |
| `mensagem` | texto | frase legível |
| `campos` | lista | **só no 400**: quais parâmetros falharam (`campo` + `problema`) |
| `caminho` | texto | rota chamada |
| `timestamp` | data ISO 8601 com horário | quando ocorreu |

### 400 — parâmetro inválido

`GET /eventos?categoria=balada&data=05/09/2026`

```json
{
  "status": 400,
  "erro": "Requisição inválida",
  "mensagem": "Um ou mais parâmetros são inválidos.",
  "campos": [
    {
      "campo": "categoria",
      "problema": "Valor 'balada' não existe. Use: bar, cafe, festa, festival, show, automotivo."
    },
    {
      "campo": "data",
      "problema": "Formato inválido. Use YYYY-MM-DD (ex.: 2026-09-05)."
    }
  ],
  "caminho": "/eventos",
  "timestamp": "2026-11-30T14:32:10-03:00"
}
```

Também retorna `400`: `pagina` negativa, `tamanho` fora de 1–50 e `GET /eventos/abc`.

### 404 — evento não encontrado

`GET /eventos/9999`

```json
{
  "status": 404,
  "erro": "Não encontrado",
  "mensagem": "Evento com id 9999 não foi encontrado.",
  "caminho": "/eventos/9999",
  "timestamp": "2026-11-30T14:32:10-03:00"
}
```

### Resumo de status

| Código | Quando |
|---|---|
| `200` | sucesso (inclusive lista vazia) |
| `400` | parâmetro ou id inválido |
| `404` | `GET /eventos/{id}` com id inexistente |

---

## 7. Pontos para decidir na revisão

- [ ] **Categorias:** confirmar a lista (`bar`, `cafe`, `festa`, `festival`, `show`, `automotivo`). Hoje o app só mostra "Automotivo", "Festa" e "Eletrofunk".
- [ ] **`ano` + `data`:** manter os dois (o `ano` cobre lugares sem data) ou usar só `data` nula e esconder o ano desses lugares?
- [ ] **Paginação:** manter agora ou deixar para uma segunda versão?
- [ ] **Prefixo da rota:** manter `/eventos` ou versionar (`/api/v1/eventos`)?
- [ ] **`id` no Intent do Android:** adicionar `EXTRA_ID` em `EventoActivity.criarIntent()` (mantendo o método, como pede o README) para chamar `GET /eventos/{id}`.

## 8. Fora do escopo deste contrato

- Nota **do usuário** (a `nota` do Diário). Vai em outro contrato (`/avaliacoes` ou `/diario`).
- Críticas, organização do evento, listas e perfil.
- Autenticação.

---

## 9. Aprovação

| Revisor | Aprovado em | Observações |
|---|---|---|
| | | |
| | | |
| | | |
