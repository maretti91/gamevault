-- Procedimiento que usa EstudioService.ajustarPrecio (POST /api/v1/estudios/{id}/ajustar-precio).
-- No lo ejecuta la aplicación: hay que lanzarlo una vez contra la base de datos de Spring Boot
-- (psql, pgAdmin o DBeaver). Sin él, ese endpoint devuelve 500.
-- Aplica el porcentaje al precio de los videojuegos del estudio y evita precios negativos.
CREATE OR REPLACE PROCEDURE ajustar_precio_estudio(p_estudio_id BIGINT, p_porcentaje NUMERIC)
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE videojuego
    SET precio = GREATEST(precio * (1 + p_porcentaje / 100), 0)
    WHERE estudio_id = p_estudio_id;
END;
$$;
