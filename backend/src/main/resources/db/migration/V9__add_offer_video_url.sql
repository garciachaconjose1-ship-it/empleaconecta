-- Agregar columna para almacenar la URL del video de la oferta
ALTER TABLE offers
    ADD COLUMN video_url VARCHAR(500) NULL AFTER benefits;

