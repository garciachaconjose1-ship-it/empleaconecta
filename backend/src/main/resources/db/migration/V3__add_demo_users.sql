-- =====================================================
-- V3: Agregar usuarios de demostración
-- =====================================================
-- Usuarios de prueba para desarrollo y testing
-- Password para todos: password123 (hasheado con BCrypt)

-- Insertar usuario candidato de demostración
-- Password: password123
INSERT INTO users (email, password, first_name, last_name, enabled, email_verified) VALUES
('candidate@demo.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Juan', 'Candidato', TRUE, TRUE)
ON DUPLICATE KEY UPDATE email = email;

-- Asignar rol CANDIDATE
INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.email = 'candidate@demo.com' AND r.name = 'ROLE_CANDIDATE'
ON DUPLICATE KEY UPDATE user_id = user_id;

-- Insertar usuario empresa de demostración
-- Password: password123
INSERT INTO users (email, password, first_name, last_name, enabled, email_verified) VALUES
('company@demo.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'María', 'Empresa', TRUE, TRUE)
ON DUPLICATE KEY UPDATE email = email;

-- Asignar rol COMPANY
INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.email = 'company@demo.com' AND r.name = 'ROLE_COMPANY'
ON DUPLICATE KEY UPDATE user_id = user_id;

-- Insertar usuario empresa local (si no existe)
-- Password: password123
INSERT INTO users (email, password, first_name, last_name, enabled, email_verified) VALUES
('empresa@local.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Empresa', 'Local', TRUE, TRUE)
ON DUPLICATE KEY UPDATE email = email;

-- Asignar rol COMPANY a empresa@local.com
INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.email = 'empresa@local.com' AND r.name = 'ROLE_COMPANY'
ON DUPLICATE KEY UPDATE user_id = user_id;

