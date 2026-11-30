# Contrato da API — Atividades e Destaques (Gynboxd)

> **Status:** rascunho aguardando revisão do time
> **Escopo:** rotas `GET /atividades` e `GET /eventos/destaques`
> **Destino no repositório:** `documentacao/Contrato_API_Atividades.md`
> **Depende de:** [`Contrato_API_Eventos.md`](Contrato_API_Eventos.md) (convenções gerais, formato de erro e paginação são os mesmos)

Essas duas rotas alimentam a tela **Início** (`MainActivity`): a lista "ATIVIDADE RECENTE" e o carrossel "EM ALTA ESSA SEMANA".

---

## 1. Convenções (iguais às do contrato de eventos)

| Item | Regra |
|---|---|
| Formato | JSON, UTF-8, chaves em `camelCase` sem acento |
| Campos sem valor | `null` explícito (a chave sempre existe) |
| Datas com horário | ISO 8601 com fuso: `2026-11-30T13:05:00-03:00` |
| Ids | número inteiro |
| Listas | envelope `conteudo` (seção 3) |
| Erros | formato único do contrato de eventos (`status`, `erro`, `mensagem`, `caminho`, `timestamp`) |

---

## 2. Campos de uma atividade

Uma atividade é uma linha do feed: "**Marina Alves** avaliou um rolê." com o pôster e as estrelas abaixo.

| Campo | Tipo | Obrigatório | Descrição / exemplo |
|---|---|---|---|
| `id` | número (inteiro) | sim | Identificador da atividade. `1001` |
| `tipo` | texto (slug fixo) | sim | Tipo da ação (seção 2.1). `"avaliou"` |
| `autor` | texto | sim | Nome de quem fez a ação. `"Marina Alves"` |
| `avatarUrl` | URL (texto) | não | Foto do autor. `null` → o app mostra o círculo colorido (`bg_avatar_*`) |
| `itemCitado` | texto | depende do `tipo` | Trecho em destaque na frase (seção 2.1). `"Curtir sem parar"` |
| `eventoId` | número (inteiro) | sim | Rolê da atividade. Usado para abrir o detalhe (`GET /eventos/{id}`) |
| `titulo` | texto | sim | Nome do rolê. `"Palavrear livraria & café"` |
| `ano` | número (inteiro) | sim | Ano do rolê. `2019` |
| `nota` | número (0,5 a 5) | não | Estrelas exibidas no card (seção 2.2). `4` ou `null` |
| `imagemUrl` | URL (texto) | não | Pôster/capa do rolê. `null` → o app usa `capa_padrao` |
| `criadoEm` | data ISO 8601 com horário | sim | Quando a atividade aconteceu. Define a ordem do feed |

### 2.1 Tipos de ação

O backend **não manda a frase pronta**. Manda o `tipo` e o `itemCitado`, e o app monta o texto com *string resources* (é o que o `AtividadeAdapter` já faz: autor em negrito + trecho em destaque).

| `tipo` | Frase no app | `itemCitado` | `nota` |
|---|---|---|---|
| `avaliou` | "{autor} avaliou um rolê." | `null` | nota que o autor deu (sempre presente) |
| `adicionou_lista` | "{autor} adicionou um rolê à lista “{itemCitado}”." | nome da lista (obrigatório) | `null` |
| `curtiu` | "{autor} curtiu uma crítica de {itemCitado}." | nome do autor da crítica (obrigatório) | nota da crítica curtida (pode ser `null`) |

**Como isso mapeia para a classe `Atividade` atual:**

| Campo da classe | Vem de |
|---|---|
| `autor` | `autor` |
| `acao` | string do app escolhida pelo `tipo` (ex.: `" avaliou um rolê."`) |
| `realce` | `itemCitado` |
| `titulo` | `titulo` |
| `ano` | `ano` (converter para texto) |
| `nota` | `nota` (`null` → `0f`) |
| `avatarRes` / `posterRes` | `avatarUrl` / `imagemUrl` (hoje são `drawable`; passam a ser URLs) |

> **Novos tipos no futuro** (ex.: `comentou`, `seguiu`): o app deve **ignorar** tipos que não conhece em vez de quebrar.

### 2.2 Campo `nota`

| Regra | Valor |
|---|---|
| Faixa | de `0.5` a `5`, em passos de `0.5` |
| Sem nota | `null` (nunca `0`) |
| Tipo Java sugerido | `Float` (com *f* maiúsculo, para aceitar `null`) |
| No app | `null` → esconde as estrelas (hoje o app usa `0f` para isso: converter na leitura) |

**Atenção no app:** o `AtividadeAdapter.estrelas()` faz `(int) nota`, então `4.5` aparece como ★★★★☆ (meia estrela some). Como a API aceita meios pontos, vale trocar por `RatingBar` (como o `item_diario.xml` já usa) ou tratar a meia estrela.

---

## 3. `GET /atividades`

Lista as atividades recentes, da mais nova para a mais antiga (`criadoEm` decrescente).

### Parâmetros

| Parâmetro | Tipo | Padrão | Limite |
|---|---|---|---|
| `pagina` | inteiro | `0` | começa em 0 |
| `tamanho` | inteiro | `20` | máximo `50` |

### Resposta

`200 OK` com envelope (mesmo do contrato de eventos):

| Campo | Tipo | Descrição |
|---|---|---|
| `conteudo` | lista de atividades | itens da página (pode ser `[]`) |
| `pagina` | número | página atual |
| `tamanho` | número | itens por página |
| `totalElementos` | número | total de atividades |
| `totalPaginas` | número | total de páginas |

### Exemplo de JSON

`GET /atividades?tamanho=3`

```json
{
  "conteudo": [
    {
      "id": 1003,
      "tipo": "curtiu",
      "autor": "Bia Nogueira",
      "avatarUrl": null,
      "itemCitado": "Thiago Ramos",
      "eventoId": 61,
      "titulo": "Último Trem",
      "ano": 2021,
      "nota": 5,
      "imagemUrl": "https://api.gynboxd.com.br/imagens/eventos/61.jpg",
      "criadoEm": "2026-11-30T13:05:00-03:00"
    },
    {
      "id": 1002,
      "tipo": "adicionou_lista",
      "autor": "Rafael Souza",
      "avatarUrl": "https://api.gynboxd.com.br/imagens/avatares/18.jpg",
      "itemCitado": "Curtir sem parar",
      "eventoId": 55,
      "titulo": "Órbita Zero",
      "ano": 2023,
      "nota": null,
      "imagemUrl": null,
      "criadoEm": "2026-11-30T11:40:12-03:00"
    },
    {
      "id": 1001,
      "tipo": "avaliou",
      "autor": "Marina Alves",
      "avatarUrl": null,
      "itemCitado": null,
      "eventoId": 7,
      "titulo": "Palavrear livraria & café",
      "ano": 2016,
      "nota": 4,
      "imagemUrl": "https://api.gynboxd.com.br/imagens/eventos/7.jpg",
      "criadoEm": "2026-11-29T22:18:45-03:00"
    }
  ],
  "pagina": 0,
  "tamanho": 3,
  "totalElementos": 3,
  "totalPaginas": 1
}
```

Os três itens cobrem os três tipos de ação, com e sem `nota`, `avatarUrl`, `imagemUrl` e `itemCitado`.

### Erros

| Código | Quando |
|---|---|
| `200` | sucesso (inclusive `"conteudo": []`) |
| `400` | `pagina` negativa ou `tamanho` fora de 1–50 |

```json
{
  "status": 400,
  "erro": "Requisição inválida",
  "mensagem": "Um ou mais parâmetros são inválidos.",
  "campos": [
    { "campo": "tamanho", "problema": "Deve estar entre 1 e 50." }
  ],
  "caminho": "/atividades",
  "timestamp": "2026-11-30T14:32:10-03:00"
}
```

---

## 4. `GET /eventos/destaques`

Lista os rolês "em alta essa semana". É o carrossel horizontal da home, que só precisa de um cartão resumido (pôster, nome e ano).

### Campos de um destaque

| Campo | Tipo | Obrigatório | Descrição / exemplo |
|---|---|---|---|
| `id` | número (inteiro) | sim | Usado para abrir o detalhe (`GET /eventos/{id}`). `42` |
| `nome` | texto | sim | `"Deboxe"` |
| `ano` | número (inteiro) | sim | `2026` |
| `imagemUrl` | URL (texto) | não | `null` → o app usa `capa_padrao` |

São os mesmos nomes de campo do evento completo, só que um subconjunto. Assim o Android pode reaproveitar a classe do evento (campos ausentes ficam `null`) ou criar um `Destaque` enxuto.

### Parâmetros

| Parâmetro | Tipo | Padrão | Limite |
|---|---|---|---|
| `limite` | inteiro | `10` | de 1 a `20` |

### Resposta

`200 OK`:

| Campo | Tipo | Descrição |
|---|---|---|
| `conteudo` | lista de destaques | do mais em alta para o menos (pode ser `[]`) |
| `limite` | número | quantidade máxima pedida |

### Exemplo de JSON

`GET /eventos/destaques?limite=4`

```json
{
  "conteudo": [
    {
      "id": 7,
      "nome": "Palavrear livraria & café",
      "ano": 2016,
      "imagemUrl": "https://api.gynboxd.com.br/imagens/eventos/7.jpg"
    },
    {
      "id": 42,
      "nome": "Deboxe",
      "ano": 2026,
      "imagemUrl": "https://api.gynboxd.com.br/imagens/eventos/42.jpg"
    },
    {
      "id": 63,
      "nome": "Analloween",
      "ano": 2026,
      "imagemUrl": null
    },
    {
      "id": 28,
      "nome": "Nord 23",
      "ano": 2020,
      "imagemUrl": "https://api.gynboxd.com.br/imagens/eventos/28.jpg"
    }
  ],
  "limite": 4
}
```

### Erros

| Código | Quando |
|---|---|
| `200` | sucesso (inclusive `"conteudo": []`) |
| `400` | `limite` fora de 1–20 |

### Cuidado com a rota

`/eventos/destaques` e `/eventos/{id}` têm o mesmo formato. No Spring Boot, a rota literal (`/eventos/destaques`) tem prioridade sobre a variável (`/eventos/{id}`), então funciona, mas **`destaques` nunca pode ser tratado como `id`**. Declare as duas no mesmo controller e teste `GET /eventos/destaques` e `GET /eventos/42` separadamente.

---

## 5. Pontos para decidir na revisão

- [ ] **Critério de "em alta":** como o backend ordena os destaques? Sugestão: mais avaliações nos últimos 7 dias. Alternativas: mais listas ou mais curtidas.
- [ ] **Frase no app, não no backend:** confirmar que o app monta o texto a partir de `tipo` + `itemCitado` (em vez de a API mandar `acao` pronta).
- [ ] **Slugs dos tipos:** `avaliou`, `adicionou_lista`, `curtiu`. Confirmar nomes.
- [ ] **`titulo` vs `nome`:** na atividade o campo é `titulo` (como no card do board), no evento é `nome`. Padronizar para `nome` nos dois?
- [ ] **Paginação do feed:** manter `pagina`/`tamanho` ou usar rolagem infinita por cursor (`criadoEm`)?
- [ ] **Meia estrela:** definir como o app exibe `4.5` (hoje trunca para 4).

## 6. Fora do escopo deste contrato

- Feed personalizado (só de quem o usuário segue): depende de login/autenticação.
- Criar atividade (`POST`): atividades nascem de outras ações (avaliar, listar, curtir).
- Busca (`ic_search`) e notificações da barra superior.

---

## 7. Aprovação

| Revisor | Aprovado em | Observações |
|---|---|---|
| | | |
| | | |
| | | |
