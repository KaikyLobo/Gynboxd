-- Gynboxd - V2: dados iniciais para demonstracao
--
-- Os estabelecimentos sao ficticios, mas os bairros sao reais de Goiania.
-- Optamos por nomes inventados para nao associar avaliacoes que nos mesmos
-- escrevemos a estabelecimentos que existem de verdade.
--
-- As datas dos registros sao relativas a CURDATE(), e nao fixas, para que a
-- consulta "em alta essa semana" continue devolvendo resultado em qualquer dia
-- que o projeto for executado.

INSERT INTO categoria (slug, nome) VALUES
    ('bar',        'Bar'),
    ('cafe',       'Café'),
    ('festa',      'Festa'),
    ('festival',   'Festival'),
    ('show',       'Show'),
    ('automotivo', 'Automotivo');

INSERT INTO local (nome, bairro, cidade) VALUES
    ('Galpão 74',          'Setor Marista',        'Goiânia'),
    ('Boteco da Praça',    'Setor Oeste',          'Goiânia'),
    ('Café Cerrado',       'Setor Bueno',          'Goiânia'),
    ('Arena Norte',        'Jardim Guanabara',     'Goiânia'),
    ('Casa Amarela',       'Setor Sul',            'Goiânia'),
    ('Terraço Vaca Brava', 'Setor Bueno',          'Goiânia'),
    ('Pátio Campinas',     'Campinas',             'Goiânia'),
    ('Clube do Lago',      'Setor Pedro Ludovico', 'Goiânia');

INSERT INTO usuario (nome, usuario, avatar_url) VALUES
    ('Matheus Oliveira', 'matheus.olv', 'https://picsum.photos/seed/matheus/100/100'),
    ('Kevin Milhomem',   'kevin.mlhm',  'https://picsum.photos/seed/kevin/100/100'),
    ('Kaiky Colicchio',  'kaiky.lobo',  'https://picsum.photos/seed/kaiky/100/100'),
    ('Beatriz Nunes',    'bia.nunes',   'https://picsum.photos/seed/beatriz/100/100'),
    ('Rafael Teixeira',  'rafa.tx',     'https://picsum.photos/seed/rafael/100/100');

-- Eventos sem data_inicio sao lugares de funcionamento continuo (bares, cafes).
-- O DDL exige ano NOT NULL, entao usamos o ano de referencia do cadastro.
INSERT INTO evento (nome, ano, data_inicio, serie, tags, local_id, categoria_id, imagem_url, descricao) VALUES
    ('Boteco da Praça', 2026, NULL, NULL,
     JSON_ARRAY('chopp','petisco','ao ar livre'),
     2, 1, 'https://picsum.photos/seed/boteco/600/400',
     'Boteco de esquina com mesas na calçada, chopp gelado e porção de linguiça que sai rápido.'),

    ('Café Cerrado', 2026, NULL, NULL,
     JSON_ARRAY('café especial','brunch','trabalhar'),
     3, 2, 'https://picsum.photos/seed/cafe/600/400',
     'Cafeteria de grãos do cerrado goiano, boa para trabalhar de manhã. Tem tomada em quase toda mesa.'),

    ('Terraço Vaca Brava', 2026, NULL, NULL,
     JSON_ARRAY('rooftop','drinks','pôr do sol'),
     6, 1, 'https://picsum.photos/seed/terraco/600/400',
     'Rooftop com vista para o parque. Movimenta mais no fim da tarde.'),

    ('Noite Sertaneja', 2026, '2026-11-28', 'Noite Sertaneja',
     JSON_ARRAY('sertanejo','ao vivo','pista'),
     1, 3, 'https://picsum.photos/seed/sertaneja/600/400',
     'Festa de sertanejo ao vivo no Galpão 74, com duas pistas e open de chopp até meia-noite.'),

    ('Baile do Cerrado', 2026, '2026-11-29', 'Baile do Cerrado',
     JSON_ARRAY('funk','eletrônica','madrugada'),
     5, 3, 'https://picsum.photos/seed/baile/600/400',
     'Festa que vai até o amanhecer na Casa Amarela. Line-up de DJs locais.'),

    ('Festival Goiânia Sonora', 2026, '2026-11-21', 'Goiânia Sonora',
     JSON_ARRAY('festival','rock','independente'),
     4, 4, 'https://picsum.photos/seed/sonora/600/400',
     'Festival de dois dias com bandas independentes de Goiás e do Distrito Federal.'),

    ('Show da Banda Pequi', 2026, '2026-11-30', NULL,
     JSON_ARRAY('rock','show','banda local'),
     4, 5, 'https://picsum.photos/seed/pequi/600/400',
     'Show de lançamento do novo disco da Pequi, banda de rock goiana.'),

    ('Encontro de Carros Antigos', 2026, '2026-11-22', 'Encontro de Carros Antigos',
     JSON_ARRAY('carros','família','diurno'),
     7, 6, 'https://picsum.photos/seed/carros/600/400',
     'Exposição de carros antigos no estacionamento do Pátio Campinas, com food trucks.'),

    ('Pagode do Lago', 2026, '2026-11-23', 'Pagode do Lago',
     JSON_ARRAY('pagode','ao ar livre','domingo'),
     8, 3, 'https://picsum.photos/seed/pagode/600/400',
     'Roda de pagode na beira do lago, todo último domingo do mês.'),

    ('Galpão 74', 2026, NULL, NULL,
     JSON_ARRAY('casa de show','variado'),
     1, 1, 'https://picsum.photos/seed/galpao/600/400',
     'Galpão adaptado para shows e festas, no Setor Marista. Capacidade para 800 pessoas.');

-- Registros recentes: alimentam a consulta "em alta essa semana".
INSERT INTO registro (usuario_id, evento_id, data_visita, nota, critica, criado_em) VALUES
    (1, 4, CURDATE() - INTERVAL 2 DAY, 4.5, 'Som bom e pista cheia sem ficar sufocante. O open de chopp vale o ingresso.', NOW() - INTERVAL 2 DAY),
    (2, 4, CURDATE() - INTERVAL 2 DAY, 4.0, 'Gostei, mas a fila do bar estava longa depois da meia-noite.', NOW() - INTERVAL 2 DAY),
    (3, 4, CURDATE() - INTERVAL 1 DAY, 5.0, 'Melhor festa que fui esse mês. Já quero voltar na próxima edição.', NOW() - INTERVAL 1 DAY),
    (4, 4, CURDATE() - INTERVAL 1 DAY, 3.5, 'Legal, mas achei caro para o que entrega.', NOW() - INTERVAL 1 DAY),
    (2, 5, CURDATE() - INTERVAL 3 DAY, 4.0, 'Line-up muito bom, estrutura simples. Vá de tênis.', NOW() - INTERVAL 3 DAY),
    (5, 5, CURDATE() - INTERVAL 3 DAY, 4.5, 'Os DJs locais surpreenderam. Som alto do jeito certo.', NOW() - INTERVAL 3 DAY),
    (1, 5, CURDATE() - INTERVAL 2 DAY, 3.0, 'A fila para entrar demorou quase uma hora.', NOW() - INTERVAL 2 DAY),
    (3, 7, CURDATE() - INTERVAL 1 DAY, 5.0, 'A banda está em outro nível ao vivo. Valeu cada real.', NOW() - INTERVAL 1 DAY),
    (4, 7, CURDATE() - INTERVAL 1 DAY, 4.5, 'Show curto, mas muito bem tocado.', NOW() - INTERVAL 1 DAY),
    (5, 1, CURDATE() - INTERVAL 4 DAY, 4.0, 'Chopp sempre gelado e atendimento rápido. Clássico.', NOW() - INTERVAL 4 DAY),
    (1, 1, CURDATE() - INTERVAL 6 DAY, 4.5, 'Melhor porção de linguiça do Setor Oeste.', NOW() - INTERVAL 6 DAY),
    (2, 2, CURDATE() - INTERVAL 5 DAY, 5.0, 'Trabalhei a manhã inteira ali. Wi-fi bom e ninguém te expulsa.', NOW() - INTERVAL 5 DAY),
    (4, 2, CURDATE() - INTERVAL 3 DAY, 4.0, 'Café ótimo, mas o brunch é caro.', NOW() - INTERVAL 3 DAY),
    (3, 3, CURDATE() - INTERVAL 7 DAY, 3.5, 'Vista linda, drinks medianos.', NOW() - INTERVAL 7 DAY),
    (1, 6, '2026-11-21', 4.5, 'Dois dias de festival sem um show ruim. Organização acertou.', '2026-11-22 10:00:00'),
    (2, 6, '2026-11-22', 4.0, 'Bom, mas faltou sombra na área externa.', '2026-11-22 18:30:00'),
    (5, 8, '2026-11-22', 4.0, 'Levei meu pai e ele amou. Evento tranquilo para família.', '2026-11-22 16:00:00'),
    (3, 9, '2026-11-23', 5.0, 'Pagode na beira do lago no domingo é imbatível.', '2026-11-23 20:00:00');

-- Atividades: alimentam o feed da tela Inicio.
-- tipo 'avaliou' aponta para um registro; os outros exigem item_citado.
INSERT INTO atividade (tipo, usuario_id, evento_id, registro_id, item_citado, criado_em) VALUES
    ('avaliou',         3, 7, 8,    NULL,                          NOW() - INTERVAL 3 HOUR),
    ('avaliou',         4, 7, 9,    NULL,                          NOW() - INTERVAL 5 HOUR),
    ('avaliou',         3, 4, 3,    NULL,                          NOW() - INTERVAL 1 DAY),
    ('curtiu',          2, 7, NULL, 'resenha de Kaiky Colicchio',  NOW() - INTERVAL 2 HOUR),
    ('adicionou_lista', 1, 5, NULL, 'Quero ir',                    NOW() - INTERVAL 8 HOUR),
    ('adicionou_lista', 5, 9, NULL, 'Rolês de domingo',            NOW() - INTERVAL 1 DAY),
    ('avaliou',         2, 5, 5,    NULL,                          NOW() - INTERVAL 3 DAY),
    ('curtiu',          4, 4, NULL, 'resenha de Matheus Oliveira', NOW() - INTERVAL 2 DAY);
