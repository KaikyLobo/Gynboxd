SELECT
    e.id,
    e.nome,
    e.imagem_url,
    l.nome AS local,
    c.nome AS categoria,
    COUNT(r.id) AS total_visitas
FROM evento e
INNER JOIN registro r ON r.evento_id = e.id
INNER JOIN local l ON l.id = e.local_id
INNER JOIN categoria c ON c.id = e.categoria_id
WHERE r.data_visita >= DATE_SUB(
    CURDATE(),
    INTERVAL WEEKDAY(CURDATE()) DAY
)
AND r.data_visita < DATE_ADD(
    DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY),
    INTERVAL 7 DAY
)
GROUP BY
    e.id,
    e.nome,
    e.imagem_url,
    l.nome,
    c.nome
ORDER BY total_visitas DESC
LIMIT 10;
