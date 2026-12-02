# APP — escopo do Trello e limites

Fonte: quadro público https://trello.com/b/8kf5JR2x, lido em 02/12/2026 pela sessão do usuário. Escopo autorizado: analisar e implementar somente cartões APP. Durante o trabalho, o usuário autorizou integrar diretamente na main os itens exclusivamente APP, incluindo o login anterior. Trabalho de outras etiquetas permanece fora do escopo.

## Cartões liberados
- 19 Retrofit, Gson, INTERNET, ApiClient, HTTP exclusivo de debug.
- 20 DTOs nullable e envelopes atuais; ApiService com atividades, destaques, eventos e detalhe por ID. Usar os contratos e mocks existentes, sem inventar campos/rotas não aprovados.
- 21 Home por Repository, mocks de assets até as rotas BE existirem; frases locais por tipo, nota nullable e meia estrela, clique com ID correto.
- 22 Glide nos cartões de atividades/destaques, placeholders/fallback/erro, avatar colorido determinístico; carregamento assíncrono.
- 23 Estados independentes por seção (loading/content/empty/error), retry por seção, preservar conteúdo já carregado em falha de atualização e resposta da outra seção.

## Bloqueio do cartão 25
Anteriores e regras festa/festival dependem da aprovação de serieId/status/rota de anteriores no cartão Contrato #2. Não implementar essa aprovação, migrations, endpoints ou regras ambíguas de show/automotivo. Não inferir status pela data. A API atual só tem GET eventos e detalhe; faltam rotas atividades e destaques dos cartões BE #15/#14.

## Decisões de implementação
- Branch feat/app-integracao-api parte de feat/tela-login (9dd97fd), preservando a tela anterior do usuário, ainda não incluída na main.
- DTOs Java simples com campos públicos e tipos nullable, separados da apresentação Android. Datas ISO como String no transporte, validadas ao ler.
- Retrofit 2.11.0, converter-gson/Gson e Glide 4.16.0, usando apenas APIs Java públicas. MockWebServer para verificar o cliente e falhas sem alterar BE.
- Debug usa assets por padrão; propriedade Gradle permite testar API real explicitamente. Não fazer fallback silencioso de API com erro para mocks. Release não usa mocks e só aceita HTTPS; endereço de produção depende da equipe, sem inventar hospedagem real.
- Repository mantém Activity livre de JSON e I/O; leitura de assets em executor e callbacks no main thread. Requisições canceláveis e ViewModel retém as duas seções em rotação.
- Não afirmar que integração real/visual passou sem backend e dispositivo disponíveis. Relatório final separa código testado por mocks/servidor de teste de critérios ainda bloqueados.
- Não mover cartões ou publicar comentários no Trello: esta autorização é para ler e trabalhar no código.
