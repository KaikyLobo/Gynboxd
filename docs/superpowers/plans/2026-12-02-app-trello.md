# APP Trello Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:executing-plans; use a focused parallel agent only for the independent data/repository files.

**Goal:** Entregar a parte APP dos cartões 19–23 e registrar os bloqueios do 25, sem modificar outras etiquetas.
**Architecture:** DTOs e ApiService + Repository mock/remote; ViewModel com estados independentes; adapters Glide/RatingBar; detalhe recebe ID mantendo a entrada antiga.
**Tech Stack:** Android Java 11, View Binding, Retrofit/Gson, Glide, JUnit/MockWebServer.
**Spec:** docs/superpowers/specs/2026-12-02-app-trello-design.md

## Global Constraints
- Nenhuma mudança em backend/, banco/, docs/mock/ ou contratos. Sem endpoints inventados ou mudanças de status de cartões. A publicação em main dos itens APP e login foi autorizada pelo usuário durante a execução.
- Preservar login, navegação existente e suporte API 26.

## Task 1 — dados e rede
- [x] Escrever testes de JSON, null, tipos desconhecidos, envelopes, notas fracionárias e HTTP/parse/network. Observar falhas antes da implementação.
- [x] Implementar DTOs Atividade/Destaque/Evento e envelopes, ApiClient/ApiService e Repository mock/remote com cancelamento.
- [x] Adicionar dependências Gradle, INTERNET e configuração de HTTP debug-only. Rodar testes e build.

**Interface compartilhada:** HomeRepository contém `Callback<T>` com `onSuccess(T)`/`onError(DataError)`, `Request.cancel()`, `loadAtividades(Callback<List<Atividade>>)` e `loadDestaques(Callback<List<Destaque>>)`. DTOs públicos nullable no pacote base. Repository não conhece Activity.

## Task 2 — apresentação APP
- [x] Testar estado independente/preservação de conteúdo antes de implementar.
- [x] HomeRepositories.create(Context) seleciona mock/API pela BuildConfig; HomeViewModel retém estado e cancela trabalho ao encerrar.
- [x] Remover listas hardcoded da Home, ligar observers e retry individual, apresentar loading/empty/error com conteúdo preservado.
- [x] Atualizar adapters para DTOs, Glide e RatingBar 0.5; textos em recursos, placeholders e fallback estável por autor.
- [x] Propagar eventoId/id e imagem URL ao detalhe; usar ID como identidade quando fornecido. Preservar fábrica antiga para diário/perfil. Não implementar cartão 25 bloqueado.

## Task 3 — fechar com evidência
- [x] Revisão independente do diff; corrigir achados importantes.
- [x] testDebugUnitTest, assembleDebug, compileDebugAndroidTestJavaWithJavac, lintDebug e verificação de release sem HTTP/mocks.
- [x] Relatório por cartão com arquivos/evidências/dependências; commit, validar resultado e publicar APP/login na main conforme autorização atualizada. Não marcar cartões concluídos sem teste real exigido.

## Review Focus
- Resposta inválida não pode virar lista vazia de sucesso; tipo desconhecido não pode derrubar feed.
- Falha de uma seção não apaga a outra; callbacks antigos/cancelados não sobrescrevem conteúdo.
- Avatar reciclado não reutiliza a foto de outro autor; notas 4.5 não truncadas.
- IDs propagados sem aplicar regras não aprovadas do cartão 25.

## Ledger
- Análise inicial: seis APP, cinco em progresso e 25 em A fazer. Código main bc3a131 sem Retrofit/cliente/Repository/Glide; somente assets já copiados. Login na branch 9dd97fd preservado.
- Cartões externos lidos somente para identificar dependências: Contrato #2 em revisão; BE #14/#15 sem implementação de controller. Nenhuma alteração nessas áreas autorizada.
- Esclarecimento do usuário: trabalho exclusivamente APP pode ir para main; incluir login. Mantida a cópia de integração para validação antes do envio à main, sem alterar escopo das outras etiquetas.
- RED de estado: três testes falharam contra SectionState sem comportamento; GREEN entra na suíte completa. RED de dados: nota null virava 0 no modelo antigo; após ajuste adicional, testes reproduziram média 4.3 rejeitada e metadados ausentes aceitos; agente corrigiu ambos sem tocar no contrato/backend.
- Duas compilações Gradle foram iniciadas simultaneamente por desencontro de coordenação; faltaram classes geradas de View Binding. Builds interrompidos/concluídos; execução única com clean regenerou as treze classes. Diretórios de saída de testes JVM isolados não interferiram no app/build.
- Revisão independente: três P2 corrigidos — distinguir omissão/null no contrato, teto de paginação 50, política HTTPS inclusive localhost/API37 e validação de URI antes de gerar BuildConfig. Quatro testes novos reproduziram o parser permissivo; após correção, suíte completa passou. O teste Gradle help com https:// inválido passava antes da correção e passou a ser rejeitado.
- Diagnóstico dos testes locais: DNS reverso do Windows renomeava o host do MockWebServer para checkhost.local, fora da whitelist de debug. O servidor de teste foi vinculado e endereçado explicitamente por 127.0.0.1; a política de produção não foi relaxada.
- Verificação final: 34 testes locais, zero falhas; assembleDebug, compileDebugAndroidTestJavaWithJavac, lintDebug e assembleRelease passaram. aapt2 confirmou cleartextTrafficPermitted=false no recurso do APK release e BuildConfig release confirmou DEBUG=false/USE_MOCK_DATA=false. Aparelho/emulador e API real continuam indisponíveis para validação de interface ponta a ponta.
- Atualização concorrente da main: commit 512f5dd acrescentou banco/consultas/em_alta_semana.sql. Será preservado integralmente ao integrar, sem editar o trabalho de Banco.
- Integração: o commit 512f5dd foi incorporado sem conflitos; a diferença final para origin/main não altera backend, banco, mocks dos contratos nem os documentos de contrato. Nenhuma tarefa de outra etiqueta foi implementada.
