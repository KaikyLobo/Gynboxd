# APP — Trello × código do Gynboxd

Levantamento de 02/12/2026: [Gynboxd Entrega 2](https://trello.com/b/8kf5JR2x). Foram lidos os seis cartões APP ativos, descrições e os cartões de dependências. A etiqueta visual se chama **API no app** e os títulos usam **[APP]**. Não houve alteração em cartões, listas, responsáveis ou comentários.

Base analisada: main `bc3a131`; login existente na branch `feat/tela-login`, commit `9dd97fd`. O usuário autorizou publicar as mudanças exclusivamente APP e o login na main durante esta tarefa. Durante a finalização, os colegas publicaram `512f5dd` (consulta do banco) e `6b3a6ab`/`d098405` (endpoints de atividades e destaques). Esses commits foram preservados, sem editar seus arquivos; o status atualizado dessas dependências está abaixo.

## Comparação por cartão

| Cartão | Trello na leitura | Código encontrado antes | Trabalho APP realizado | O que ainda depende de terceiros ou dispositivo |
|---|---|---|---|---|
| [19 — Retrofit e internet](https://trello.com/c/PfqFifQ0) | Em progresso | Sem cliente HTTP, permissão ou Retrofit | Retrofit/Gson, ApiClient com timeouts, INTERNET, configuração debug-only para HTTP local e HTTPS no release | Informar endereço HTTPS real antes de distribuir release; endereço reservado `.invalid` não representa hospedagem existente |
| [20 — modelos e serviço](https://trello.com/c/6db9F3R2) | Em progresso | Atividade/Destaque eram modelos locais; Evento e ApiResponse sem implementação. Mocks já estavam em assets | DTOs nullable e envelopes, parser compartilhado mock/API, quatro rotas atuais, teste dos mocks, notas e tipos desconhecidos | Campos série/status e rota de anteriores continuam bloqueados pela revisão do contrato |
| [21 — Home com dados](https://trello.com/c/oqIbNW1I) | Em progresso | Listas hardcoded em MainActivity; clique sem ID | Repository assíncrono, ViewModel, mocks por padrão em debug, origem API selecionável, frases por tipo, notas fracionárias, avatar e clique por ID; detalhe remoto por ID quando origem API estiver ligada | As duas rotas BE foram publicadas pelos colegas durante a finalização; falta validar ponta a ponta com servidor/banco em execução. Comparação visual com Figma requer dispositivo/emulador |
| [22 — imagens por URL](https://trello.com/c/1L4NEmaM) | Em progresso | Apenas drawables locais e setImageResource | Glide nos cartões e na capa de detalhe remoto; placeholder, fallback para URL ausente/inválida e imagem de erro; avatar colorido determinístico por autor | URLs dos mocks são exemplos, não comprovação de hospedagem. Testar a imagem válida, a falha e a reciclagem de itens no Android real |
| [23 — loading/erro/vazio](https://trello.com/c/BycY5x4h) | Em progresso | Sem estados de rede | Indicador, mensagem e retry separados por seção; erro em uma seção preserva a outra; refresh com erro preserva os itens anteriores; proteção contra callback antigo e após encerramento | Confirmar o comportamento no app com backend ligado/desligado, HTTP inválido e listas vazias, após as rotas BE serem entregues |
| [25 — anteriores e regras](https://trello.com/c/SWT4FzL3) | A fazer | Sem série/status/anteriores | **Não implementado: bloqueio externo.** Não foram inventados campos, endpoints, status calculados ou restrições por nome | Contrato precisa aprovar série, status e rota; backend precisa entregar esses dados e sua validação |

Os cartões 19–23 receberam implementação APP e testes automatizados locais. Isso não equivale a marcar a entrega integrada com backend/Figma como validada. O cartão 20 permanece parcial no trecho condicionado ao contrato de séries/status. Os cartões no Trello foram mantidos no estado original.

## Dependências de outras etiquetas (não implementadas por esta tarefa)

1. [Contrato #2 — eventos](https://trello.com/c/g6HVLyJb), em revisão: aprovar nomes e tipos de `serieId`/`status`, valores `agendado`/`em_andamento`/`encerrado` e rota `GET /eventos/{id}/anteriores` ou alternativa. Definir categorias finais, incluindo restaurante, e se show/automotivo seguem as regras de festa/festival. Confirmar como o backend impede ações proibidas. O comentário do próprio cartão confirma que essa proposta ainda depende do time.
2. [BE #15 — GET /atividades](https://trello.com/c/PeG366mN): **código entregue pelos colegas durante a execução**, no commit `6b3a6ab` incorporado em `d098405`. O controller/service agora existe. Ainda falta confirmar o ambiente rodando e dados que respeitem o contrato (notas nullable, campos completos e ordem cronológica).
3. [BE #14 — GET /eventos/destaques](https://trello.com/c/ojoKTOxA): **código entregue pelos colegas no mesmo commit**, com rota literal e envelope `conteudo`/`limite`. A pendência atual é executar a integração com dados reais, não implementar novamente a rota.
4. Banco/dados de demonstração: o Trello marca dados de teste como concluídos, porém a cópia de migrations na main analisada só cria tabelas. A equipe de Banco precisa confirmar onde estão os dados populados/seed para testar a API real. Não foram adicionados INSERTs, migrations ou ajustes de Docker nesta tarefa.

O backend atualizado já implementa `GET /eventos`, `GET /eventos/{id}`, `GET /atividades` e `GET /eventos/destaques`. Não foram acrescentadas por esta tarefa rotas de autenticação, avaliações, perfil ou listas. O login continua separado para a integração de credenciais do Kevin.

## Como testar o APP sem depender do BE

Abra a pasta `mobile/` no Android Studio. Debug usa `atividades.json` e `destaques.json` existentes em assets, carregados em background pelo mesmo contrato de leitura usado pelo Retrofit. Nada é lido como JSON dentro de MainActivity.

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug compileDebugAndroidTestJavaWithJavac lintDebug
```

Testes locais cobrem leitura dos mocks, nulls, 4.5, tipos desconhecidos, resposta malformada, HTTP de teste, conexão interrompida, cancelamento e estado independente das seções. MockWebServer simula a API para testar o APP; não é implementação de tarefa BE.

Os testes instrumentados compilados incluem login, navegação e IDs do detalhe. Para executar no Android:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

É necessário conectar um aparelho ou iniciar um emulador. A execução instrumentada e a inspeção visual não devem ser declaradas aprovadas só porque o APK compila. As novas rotas de backend também precisam de uma instância em execução para o teste integrado; não é necessário reimplementar essas rotas.

## Quando as rotas reais estiverem prontas

No emulador com backend na máquina:

```powershell
.\gradlew.bat assembleDebug -PgynboxdUseMocks=false -PgynboxdApiUrl=http://10.0.2.2:8080/
```

Em celular USB, uma opção é `adb reverse tcp:8080 tcp:8080` e `-PgynboxdApiUrl=http://127.0.0.1:8080/`. HTTP está liberado somente em debug e somente para 10.0.2.2, localhost e 127.0.0.1. Os demais endereços devem usar HTTPS.

A troca da origem é explícita. Uma falha da API não é escondida por fallback automático para dados fictícios. Para release, `USE_MOCK_DATA=false` e configurar `-PgynboxdReleaseApiUrl=https://ENDERECO-REAL/`. O endereço reservado padrão só evita inventar um domínio de produção: sem configurar hospedagem real, a versão não carregará dados.

## Arquivos principais

- `mobile/app/src/main/java/br/edu/pucgo/gynboxd/api/`: ApiClient e ApiService.
- `data/`: parser/validação, Repository, mocks e origem remota.
- `home/`: ViewModel, seleção de origem e estado de seção.
- `Atividade`, `Destaque`, `Evento` e `Resposta*`: transporte conforme contratos atuais.
- `MainActivity`, adapters, `ImageLoader` e layouts da Home: apresentação.
- `EventoActivity`: mantém a fábrica antiga do diário/perfil e adiciona sobrecarga com ID/imagem URL. Itens com ID não reutilizam os dados fixos de Deboxe ou as escolhas de outro evento com o mesmo nome.

Nenhum arquivo de `backend/`, `banco/`, `docs/mock/` ou dos contratos foi alterado. A navegação de login previamente aprovada foi preservada e incluída na publicação APP autorizada.

## Evidências finais

- 34 testes locais executados, zero falhas, incluindo MockWebServer para sucesso, vazio, HTTP 500, JSON inválido, queda de conexão e cancelamento.
- `assembleDebug`, `compileDebugAndroidTestJavaWithJavac`, `lintDebug` e `assembleRelease` passaram. Testes de interface foram compilados, não executados por ausência de aparelho/emulador.
- APK release inspecionado com aapt2: política de rede bloqueia HTTP globalmente e também em localhost/loopback. BuildConfig de release tem `DEBUG=false` e `USE_MOCK_DATA=false`.
- A revisão independente gerou três correções aplicadas: omissão de campo nullable não equivale a null explícito; paginação respeita máximo 50; configuração de URL inválida é rejeitada antes de gerar o APK. Não foram alterados contratos para contornar erros.
- Os commits concorrentes `512f5dd` (Banco) e `6b3a6ab`/`d098405` (Backend) foram preservados sem alterações. Os endpoints BE foram entregues pelos colegas; o teste integrado em ambiente real e a aprovação do contrato do cartão 25 permanecem pendentes.
