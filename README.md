# Gynboxd

App Android de avaliações sinceras de rolês em Goiânia (bares, cafés, festas e eventos), inspirado no Letterboxd.
Projeto integrador de ADS da PUC Goiás.

- **Protótipo navegável (Figma):** https://www.figma.com/design/ODLbdXuW6JyRj4dY58BtB1/Gynboxd?node-id=0-1&t=V78Kj7z509fiIWPg-1
- **Documento de escopo:** [`documentacao/Gynboxd_Documento_de_Escopo.docx`](documentacao/Gynboxd_Documento_de_Escopo.docx)
  
- DER DO BANCO DE DADOS ![DER do banco](documentacao/DER.png)

> O backend tem guia próprio: [`backend/README.md`](backend/README.md).

---

## Sumário
1. [Como rodar](#1-como-rodar)
2. [Telas e navegação](#2-telas-e-navegação)
3. [Estrutura de arquivos](#3-estrutura-de-arquivos)
4. [Critérios da disciplina → onde estão no código](#4-critérios-da-disciplina--onde-estão-no-código)

---

## 1. Como rodar

| Item | Valor |
|---|---|
| Linguagem | Java 11 |
| `minSdk` / `targetSdk` | 26 / 37 |
| Package | `br.edu.pucgo.gynboxd` |
| Bibliotecas | AppCompat, Material Design 3, ConstraintLayout, RecyclerView (vem junto com o Material) |
| View Binding | **ligado** (`buildFeatures { viewBinding = true }` em `app/build.gradle.kts`) |

O projeto tem duas partes: `mobile/` (app Android) e `backend/` (API REST).

### Backend

Suba a API **antes** do app. O passo a passo completo está em
[`backend/README.md`](backend/README.md). Em resumo: abra o Docker Desktop,
abra `backend/pom.xml` no IntelliJ, rode `compile` pelo painel Maven e execute
a classe `GynboxdApiApplication`. O banco MySQL sobe sozinho e o Flyway cria as
tabelas e os dados.

Para conferir: http://localhost:8080/swagger-ui.html

### App Android

1. Android Studio → **File → Open** → pasta **`mobile/`** (não a raiz do repositório).
2. Espere o **Gradle Sync** terminar.
3. Escolha um **emulador** e clique em **▶ Run**.

O app consome a API em `http://10.0.2.2:8080/`, que é como o emulador alcança a
máquina onde a API está rodando. Por isso a demonstração precisa ser no
emulador, na mesma máquina que executa o backend.

Para voltar a usar os dados de exemplo em vez da API, troque
`gynboxdUseMocks` para `true` em `mobile/gradle.properties` e dê um novo
**Sync**.

---

## 2. Telas e navegação

```
                 ┌──────────── barra inferior (todas as telas principais) ────────────┐
                 │   Início        Lugares          Diário             Perfil         │
                 └─────┬──────────────┬───────────────┬──────────────────┬────────────┘
                       │              │               │                  │
                 MainActivity    (em construção)  DiarioActivity     PerfilActivity
                       │                              │                  │
          toque num item│                 toque num item│   toque num favorito│
                       └──────────────────┬───────────┴──────────────────┘
                                          ▼
                                 EventoDetalheActivity
                         (provisória, até a tela 2 ficar pronta)
```

| # | Tela | Activity | Layout | Responsável |
|---|---|---|---|---|
| 1 | Início (home) | `MainActivity` | `activity_main.xml` | Matheus |
| 2 | Foco do evento | `EventoDetalheActivity` *(provisória)* | `activity_evento_detalhe.xml` | *a definir* |
| 3 | Seu diário (lista de rolês) | `DiarioActivity` | `activity_diario.xml` | Kevin |
| 4 | Perfil | `PerfilActivity` | `activity_perfil.xml` | Kaiky |
| — | Cafés, bares e festas (aba "Lugares") | *ainda não existe* | — | *a definir* |

**Como a navegação funciona**
- A barra inferior é a mesma em todas as telas principais. Toda a lógica dela fica em **`BaseActivity`**, no método `telaDaAba()`, que diz qual Activity cada aba abre.
- A troca de aba usa uma **Intent explícita** com `FLAG_ACTIVITY_REORDER_TO_FRONT`. Se a tela já estiver aberta, ela é reaproveitada em vez de criar outra cópia. Por isso o diário não perde o rolê que você adicionou quando você vai ao Perfil e volta.
- Para abrir o detalhe de qualquer item, todas as telas usam **`EventoDetalheActivity.criarIntent(...)`**. Ninguém precisa saber o nome dos extras.

---

## 3. Estrutura de arquivos

```
app/src/main/
├── AndroidManifest.xml              ← todas as Activities registradas aqui
├── java/br/edu/pucgo/gynboxd/
│   ├── BaseActivity.java            ← base de todas as telas (barras do sistema + barra inferior)
│   │
│   ├── MainActivity.java            ← 1. Início
│   ├── Atividade.java               │   modelo "atividade recente"
│   ├── AtividadeAdapter.java        │   lista vertical
│   ├── Destaque.java                │   modelo "em alta"
│   ├── DestaqueAdapter.java         │   lista horizontal
│   │
│   ├── EventoDetalheActivity.java   ← 2. Detalhe (provisória) + criarIntent()
│   │
│   ├── DiarioActivity.java          ← 3. Seu diário (abas, estatísticas, DatePicker)
│   ├── DiarioAdapter.java           │   lista com 2 tipos de linha (mês / rolê)
│   ├── EntradaDiario.java           │   modelo de um rolê
│   │
│   ├── PerfilActivity.java          ← 4. Perfil
│   ├── FavoritosAdapter.java        │   lista horizontal de favoritos
│   ├── ListaAdapter.java            │   lista de listas
│   └── ListaItem.java               │   modelo (favorito / lista)
│
└── res/
    ├── color/nav_item_color.xml     ← cor dos ícones da barra inferior (verde quando ativo)
    ├── drawable/                    ← ícones ic_*, imagens de exemplo, fundos bg_*
    ├── font/                        ← Inter (regular e bold)
    ├── layout/                      ← activity_<tela>.xml e item_<lista>.xml
    ├── menu/bottom_nav_menu.xml     ← as 4 abas da barra inferior
    └── values/
        ├── colors.xml               ← paleta (seção 3.1)
        ├── themes.xml               ← tema, SectionTitle, estilo da barra inferior
        ├── styles.xml               ← estilos compartilhados (formas, calendário)
        ├── styles_<tela>.xml        ← estilos de uma tela só
        ├── strings.xml              ← textos compartilhados
        └── strings_<tela>.xml       ← textos de uma tela só
```

**Convenção de nomes**
- Layout de tela: `activity_<tela>.xml`. Item de lista: `item_<coisa>.xml`.
- IDs em camelCase com prefixo do tipo: `tvNome`/`txtNome` (texto), `iv`/`img` (imagem), `rv`/`recycler` (lista), `btn` (botão).
- O View Binding gera o nome da classe a partir do layout: `activity_perfil.xml` vira `ActivityPerfilBinding`, e o id `btnSeguindo` vira `binding.btnSeguindo`.

---

## 4. Critérios da disciplina → onde estão no código

| Critério | Onde mostrar |
|---|---|
| **ConstraintLayout** responsivo | `activity_diario.xml`: 3 cards em *chain* horizontal. `activity_perfil.xml`: 4 números em *chain*. Listas com `0dp` entre topo e barra inferior |
| **Material Design 3** | tema `Theme.Material3.Dark`, `MaterialButton` (+, Seguindo, Voltar), `MaterialCardView` (cards e itens), `TabLayout`, `BottomNavigationView`, `ShapeableImageView`, `Snackbar` |
| **View Binding** | todas as Activities e todos os Adapters. Não há nenhum `findViewById` no projeto |
| **Lambdas** | cliques de botões e itens, barra inferior, `Collections.sort`, listener do DatePicker |
| **Intents explícitas + dados** | `EventoDetalheActivity.criarIntent()` envia os extras e a tela lê com valores padrão (sem crash se faltar extra). Troca de abas em `BaseActivity` |
| **Ciclo de vida / estabilidade** | `onSaveInstanceState` no Diário (lista e aba) e no Perfil (botão Seguir). DatePicker reanexado após rotação. `binding = null` no `onDestroy` |
| **RecyclerView + ViewHolder** | 5 adapters: `AtividadeAdapter`, `DestaqueAdapter`, `DiarioAdapter` (2 tipos de ViewHolder), `FavoritosAdapter`, `ListaAdapter` |
| **MaterialDatePicker** | botão **+** do Diário (`DiarioActivity.abrirDatePicker()`), com datas futuras bloqueadas |

---
