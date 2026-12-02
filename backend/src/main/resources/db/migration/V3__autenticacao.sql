-- Gynboxd - V3: campos de autenticacao no usuario
--
-- As colunas entram como NULL porque a tabela ja tem registros da V2.
-- Os usuarios de demonstracao recebem e-mail, mas nao senha: quem quiser
-- entrar precisa se cadastrar por POST /auth/cadastro, que grava o hash.

ALTER TABLE usuario
    ADD COLUMN email      VARCHAR(150) NULL AFTER usuario,
    ADD COLUMN senha_hash VARCHAR(100) NULL AFTER email;

UPDATE usuario SET email = 'matheus.olv@gynboxd.app' WHERE usuario = 'matheus.olv';
UPDATE usuario SET email = 'kevin.mlhm@gynboxd.app' WHERE usuario = 'kevin.mlhm';
UPDATE usuario SET email = 'kaiky.lobo@gynboxd.app' WHERE usuario = 'kaiky.lobo';
UPDATE usuario SET email = 'bia.nunes@gynboxd.app'  WHERE usuario = 'bia.nunes';
UPDATE usuario SET email = 'rafa.tx@gynboxd.app'    WHERE usuario = 'rafa.tx';

ALTER TABLE usuario ADD CONSTRAINT uk_usuario_email UNIQUE (email);
