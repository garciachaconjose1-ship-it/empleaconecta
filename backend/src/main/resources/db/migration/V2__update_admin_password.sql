-- =====================================================
-- V2: Actualizar contraseña del administrador
-- =====================================================
-- Este script actualiza la contraseña del usuario administrador
-- con un hash BCrypt válido para la contraseña: Admin123!

UPDATE users 
SET password = '$2a$10$RO1AyV46ZFBEKj7FxPC5i.3UDJq2NBoch8rpweBpRFBn98UjX5nhi'
WHERE email = 'admin@empleaconecta.com';

