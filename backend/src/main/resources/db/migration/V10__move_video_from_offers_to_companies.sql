-- Mover video_url de offers a companies
-- Primero agregar la columna a companies
ALTER TABLE companies
    ADD COLUMN video_url VARCHAR(500) NULL AFTER logo_url;

-- Eliminar la columna de offers
ALTER TABLE offers
    DROP COLUMN video_url;

