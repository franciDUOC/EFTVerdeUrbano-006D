USE verdeurbano_eft;
SELECT o.id, o.codigo, t.nombre AS tipo, o.estado, s.codigo AS cod_solicitante, s.nombre AS solicitante,
       o.cantidad_visitas, o.plantas, o.altura, o.sistema, o.sector
FROM orden_jardineria o
         INNER JOIN tipo_orden t ON o.tipo_id = t.id
         INNER JOIN solicitante s ON o.solicitante_id = s.id
ORDER BY o.id;

SELECT s.codigo, s.nombre, COUNT(o.id) AS solicitudes
FROM solicitante s LEFT JOIN orden_jardineria o ON o.solicitante_id = s.id
GROUP BY s.id, s.codigo, s.nombre;