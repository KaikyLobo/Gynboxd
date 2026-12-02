# Tela de login — integração futura

O app Android fica em `mobile/`. Abra essa pasta no Android Studio. `LoginActivity` é a Activity de abertura; `Explorar sem entrar` abre a `MainActivity` existente.

## Comportamento atual

- Campos de e-mail e senha com validação local; o e-mail é normalizado apenas com `trim()`.
- A senha é enviada ao ponto de integração exatamente como digitada, sem `trim()` ou regra de tamanho arbitrária. A política de credenciais pertence à API.
- Botão de mostrar/ocultar senha e envio por “Concluir” no teclado.
- Sem API, “Entrar” informa que o acesso à conta estará disponível em breve. Não simula sucesso e não cria sessão.
- Após enviar um formulário válido, o teclado é fechado e a mensagem é trazida para a área visível.
- Credenciais não são gravadas em preferências ou logs. A senha não é restaurada pelo estado da tela; o e-mail pode ser restaurado pelo Android.
- Ao explorar como visitante, o contexto de preenchimento automático é cancelado antes de sair, evitando propor salvar credenciais que não foram autenticadas. Referência: [ciclo de autofill no Android](https://developer.android.com/identity/autofill/autofill-optimize#finish-autofill-context).
- Formulário rolável, com largura máxima de 440dp e tratamento do espaço do teclado.

## Ponto de integração do Kevin

Arquivo: `mobile/app/src/main/java/br/edu/pucgo/gynboxd/LoginActivity.java`.

Substituir o corpo de `autenticar(String email, String senha)` pela chamada ao serviço de autenticação, quando o endpoint e o formato da resposta estiverem definidos. O método só é chamado após a validação dos campos.

1. Fazer a requisição fora da thread principal e apresentar estado de carregamento para impedir envios duplicados.
2. Tratar falha de rede e credenciais inválidas conforme as respostas reais da API.
3. Atualizar a interface na thread principal, respeitando o ciclo de vida da Activity. Não atualizar o binding depois de `onDestroy()`.
4. Usar `mostrarMensagem(String mensagem)` para o retorno visível na tela.
5. Chamar `abrirInicio()` somente após autenticação real e tratamento da sessão. Esse mesmo método é usado pelo acesso de visitante, sem criar uma sessão autenticada.

Os endpoints, a persistência de sessão/token, o cadastro e a recuperação de senha não foram implementados nesta mudança. Nenhum arquivo do backend foi alterado.

## Verificar

Dentro de `mobile/`:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug compileDebugAndroidTestJavaWithJavac lintDebug
```

Os testes locais cobrem a validação. `LoginActivityTest` cobre erros, retorno sem autenticação, acesso de visitante, mostrar/ocultar senha e recriação sem restaurar a senha; precisa de celular/emulador para ser executado:

```powershell
.\gradlew.bat connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=br.edu.pucgo.gynboxd.LoginActivityTest"
```
