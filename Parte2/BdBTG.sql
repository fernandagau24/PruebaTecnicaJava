SELECT DISTINCT c.nombre
FROM cliente c
JOIN inscripcion i ON c.id = i.idCliente
WHERE NOT EXISTS (
    -- Buscamos si existe alguna sucursal donde el producto esté disponible...
    SELECT 1 
    FROM disponibilidad d
    WHERE d.idProducto = i.idProducto
    -- ...pero que el cliente NO visite.
    AND d.idSucursal NOT IN (
        SELECT v.idSucursal 
        FROM visitan v 
        WHERE v.idCliente = c.id
    )
);