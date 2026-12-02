# Login do Gynboxd

Modelo aprovado em conversa: tela inicial de login com opção de explorar sem entrar, no padrão das telas existentes. Não há protótipo específico de login no Figma; a composição será nova, mantendo a identidade do app.

- Usar Java, View Binding e componentes Material já instalados. Fundo bg, superfícies surface, fonte Inter, textos text_primary/text_secondary e destaque green.
- Marca Gynboxd, título e texto curto, e-mail, senha com mostrar/ocultar, Entrar e Explorar sem entrar. Sem links sem destino.
- Layout com ConstraintLayout e rolagem; formulário com largura máxima para tablets; conteúdo respeita teclado e barras do sistema.
- Validar somente e-mail obrigatório/formato básico e senha preenchida, sem impor a política de credenciais do Kevin. Remover espaços externos do e-mail; preservar a senha exatamente como digitada.
- Entrar não simula autenticação, não grava credenciais e não abre o início até a futura resposta real da API. Por enquanto informa que o acesso à conta estará disponível em breve.
- Explorar sem entrar abre MainActivity. LoginActivity passa a ser a única Activity de abertura. Demais telas e backend permanecem intactos.
- Separar o método autenticar(email, senha), o método de feedback e a navegação ao início para a integração posterior.

Abordagens: escolheu-se login na abertura com acesso de visitante, aprovado pelo usuário. Login obrigatório bloquearia as telas enquanto a API não existe; login apenas pelo perfil não mostraria a nova tela ao iniciar.

Não faz parte desta entrega: endpoints, sessão, tokens, cadastro, recuperação de senha ou conexão com MySQL. A senha não deve ir para preferências, logs ou estado salvo de rotação.
