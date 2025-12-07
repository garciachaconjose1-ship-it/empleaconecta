-- =====================================================
-- V5: Agregar datos de ejemplo para demostración
-- =====================================================
-- Al menos 10 registros por tabla con datos coherentes y realistas

-- Insertar habilidades (al menos 10) - usar INSERT IGNORE para evitar duplicados
INSERT IGNORE INTO skills (name, category) VALUES
('Java', 'Lenguaje de Programación'),
('Python', 'Lenguaje de Programación'),
('JavaScript', 'Lenguaje de Programación'),
('React', 'Framework'),
('Spring Boot', 'Framework'),
('Node.js', 'Framework'),
('MySQL', 'Base de Datos'),
('PostgreSQL', 'Base de Datos'),
('Docker', 'DevOps'),
('AWS', 'Cloud'),
('Git', 'Herramienta'),
('Angular', 'Framework'),
('Vue.js', 'Framework'),
('MongoDB', 'Base de Datos'),
('Kubernetes', 'DevOps'),
('TypeScript', 'Lenguaje de Programación'),
('PHP', 'Lenguaje de Programación'),
('Laravel', 'Framework'),
('Symfony', 'Framework'),
('Redis', 'Base de Datos');

-- Insertar usuarios candidatos adicionales (al menos 10)
INSERT IGNORE INTO users (email, password, first_name, last_name, phone, enabled, email_verified) VALUES
('ana.garcia@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Ana', 'García', '+34 600 111 222', TRUE, TRUE),
('carlos.rodriguez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Carlos', 'Rodríguez', '+34 600 222 333', TRUE, TRUE),
('laura.martinez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Laura', 'Martínez', '+34 600 333 444', TRUE, TRUE),
('david.lopez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'David', 'López', '+34 600 444 555', TRUE, TRUE),
('maria.gonzalez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'María', 'González', '+34 600 555 666', TRUE, TRUE),
('jose.fernandez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'José', 'Fernández', '+34 600 666 777', TRUE, TRUE),
('patricia.sanchez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Patricia', 'Sánchez', '+34 600 777 888', TRUE, TRUE),
('javier.ramirez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Javier', 'Ramírez', '+34 600 888 999', TRUE, TRUE),
('sofia.torres@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Sofía', 'Torres', '+34 600 999 000', TRUE, TRUE),
('miguel.jimenez@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'Miguel', 'Jiménez', '+34 600 000 111', TRUE, TRUE);

-- Asignar rol CANDIDATE a los nuevos usuarios
INSERT IGNORE INTO user_roles (user_id, role_id) 
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.email IN (
    'ana.garcia@example.com',
    'carlos.rodriguez@example.com',
    'laura.martinez@example.com',
    'david.lopez@example.com',
    'maria.gonzalez@example.com',
    'jose.fernandez@example.com',
    'patricia.sanchez@example.com',
    'javier.ramirez@example.com',
    'sofia.torres@example.com',
    'miguel.jimenez@example.com'
) AND r.name = 'ROLE_CANDIDATE';

-- Insertar usuarios empresa adicionales (al menos 10)
INSERT IGNORE INTO users (email, password, first_name, last_name, phone, enabled, email_verified) VALUES
('techcorp@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'TechCorp', 'HR', '+34 900 111 222', TRUE, TRUE),
('innovatelabs@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'InnovateLabs', 'Recursos Humanos', '+34 900 222 333', TRUE, TRUE),
('digitalworks@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'DigitalWorks', 'Selección', '+34 900 333 444', TRUE, TRUE),
('softwaresolutions@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'SoftwareSolutions', 'RRHH', '+34 900 444 555', TRUE, TRUE),
('cloudsystems@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'CloudSystems', 'Talento', '+34 900 555 666', TRUE, TRUE),
('webdevstudio@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'WebDevStudio', 'Contratación', '+34 900 666 777', TRUE, TRUE),
('datatech@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'DataTech', 'Selección', '+34 900 777 888', TRUE, TRUE),
('mobileapps@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'MobileApps', 'RRHH', '+34 900 888 999', TRUE, TRUE),
('aiinnovations@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'AI Innovations', 'Talento', '+34 900 999 000', TRUE, TRUE),
('cybersec@example.com', '$2a$10$G8ltQQid1JYMYwU/V571BO/nq9V32KCSVaewYUMra9s1hwtiCViWW', 'CyberSec', 'Recursos Humanos', '+34 900 000 111', TRUE, TRUE);

-- Asignar rol COMPANY a los nuevos usuarios empresa
INSERT IGNORE INTO user_roles (user_id, role_id) 
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.email IN (
    'techcorp@example.com',
    'innovatelabs@example.com',
    'digitalworks@example.com',
    'softwaresolutions@example.com',
    'cloudsystems@example.com',
    'webdevstudio@example.com',
    'datatech@example.com',
    'mobileapps@example.com',
    'aiinnovations@example.com',
    'cybersec@example.com'
) AND r.name = 'ROLE_COMPANY';

-- Insertar empresas (al menos 10) - usar INSERT IGNORE con verificación de existencia
INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'TechCorp Solutions',
    'Empresa líder en desarrollo de software empresarial con más de 15 años de experiencia.',
    'https://www.techcorp.com',
    'Tecnología',
    '100-500',
    'Madrid',
    u.id,
    TRUE
FROM users u WHERE u.email = 'techcorp@example.com' 
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'InnovateLabs',
    'Startup tecnológica especializada en innovación y desarrollo de productos digitales.',
    'https://www.innovatelabs.com',
    'Tecnología',
    '10-50',
    'Barcelona',
    u.id,
    TRUE
FROM users u WHERE u.email = 'innovatelabs@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'DigitalWorks',
    'Agencia digital especializada en transformación digital y marketing online.',
    'https://www.digitalworks.com',
    'Marketing Digital',
    '50-100',
    'Valencia',
    u.id,
    TRUE
FROM users u WHERE u.email = 'digitalworks@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'Software Solutions S.L.',
    'Desarrollo de software a medida para empresas de todos los sectores.',
    'https://www.softwaresolutions.com',
    'Tecnología',
    '50-100',
    'Sevilla',
    u.id,
    TRUE
FROM users u WHERE u.email = 'softwaresolutions@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'CloudSystems',
    'Especialistas en soluciones cloud y arquitectura de sistemas escalables.',
    'https://www.cloudsystems.com',
    'Cloud Computing',
    '100-500',
    'Bizkaia',
    u.id,
    TRUE
FROM users u WHERE u.email = 'cloudsystems@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'WebDev Studio',
    'Estudio creativo de desarrollo web y aplicaciones móviles.',
    'https://www.webdevstudio.com',
    'Desarrollo Web',
    '10-50',
    'Málaga',
    u.id,
    TRUE
FROM users u WHERE u.email = 'webdevstudio@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'DataTech Analytics',
    'Empresa especializada en análisis de datos y business intelligence.',
    'https://www.datatech.com',
    'Big Data',
    '50-100',
    'Zaragoza',
    u.id,
    TRUE
FROM users u WHERE u.email = 'datatech@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'MobileApps Pro',
    'Desarrollo de aplicaciones móviles nativas e híbridas.',
    'https://www.mobileapps.com',
    'Desarrollo Móvil',
    '10-50',
    'Murcia',
    u.id,
    TRUE
FROM users u WHERE u.email = 'mobileapps@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'AI Innovations',
    'Pioneros en inteligencia artificial y machine learning aplicado.',
    'https://www.aiinnovations.com',
    'Inteligencia Artificial',
    '50-100',
    'Granada',
    u.id,
    TRUE
FROM users u WHERE u.email = 'aiinnovations@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

INSERT IGNORE INTO companies (name, description, website, industry, company_size, location, user_id, enabled) 
SELECT 
    'CyberSec Solutions',
    'Expertos en ciberseguridad y protección de datos empresariales.',
    'https://www.cybersec.com',
    'Ciberseguridad',
    '100-500',
    'Alicante',
    u.id,
    TRUE
FROM users u WHERE u.email = 'cybersec@example.com'
AND NOT EXISTS (SELECT 1 FROM companies c WHERE c.user_id = u.id);

-- Insertar ofertas de trabajo (al menos 10)
INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Desarrollador Java Senior',
    'Buscamos un desarrollador Java con experiencia en Spring Boot para unirse a nuestro equipo de desarrollo.',
    'Experiencia mínima de 5 años en Java. Conocimientos en Spring Framework, REST APIs, y bases de datos relacionales.',
    'Desarrollo de nuevas funcionalidades. Mantenimiento de código existente. Participación en code reviews.',
    'Seguro médico privado, flexibilidad horaria, teletrabajo parcial, formación continua.',
    45000.00,
    60000.00,
    'EUR',
    'Indefinido',
    'Híbrido',
    'Madrid',
    'SENIOR',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    2,
    45,
    8
FROM companies c WHERE c.name = 'TechCorp Solutions'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Desarrollador Java Senior' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Desarrollador Full Stack React/Node.js',
    'Oportunidad para trabajar en proyectos innovadores con tecnologías modernas.',
    'Experiencia en React y Node.js. Conocimientos en TypeScript, MongoDB, y Git.',
    'Desarrollo frontend y backend. Colaboración con el equipo de diseño. Implementación de nuevas features.',
    'Teletrabajo 100%, horario flexible, bono anual, stock options.',
    35000.00,
    50000.00,
    'EUR',
    'Indefinido',
    'Teletrabajo',
    'Barcelona',
    'MID',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    3,
    78,
    12
FROM companies c WHERE c.name = 'InnovateLabs'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Desarrollador Full Stack React/Node.js' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Especialista en Marketing Digital',
    'Buscamos un profesional del marketing digital para gestionar campañas online.',
    'Experiencia en Google Ads, Facebook Ads, SEO y analítica web. Conocimientos en herramientas de marketing automation.',
    'Gestionar campañas publicitarias. Analizar métricas y optimizar resultados. Crear estrategias de marketing digital.',
    'Seguro médico, formación continua, comisiones por resultados, teletrabajo parcial.',
    28000.00,
    40000.00,
    'EUR',
    'Indefinido',
    'Híbrido',
    'Valencia',
    'MID',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    1,
    92,
    15
FROM companies c WHERE c.name = 'DigitalWorks'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Especialista en Marketing Digital' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Desarrollador Backend Python',
    'Oportunidad para trabajar con Python y Django en proyectos de gran escala.',
    'Experiencia en Python, Django o Flask. Conocimientos en PostgreSQL, Redis, y APIs REST.',
    'Desarrollo de APIs. Optimización de rendimiento. Trabajo en equipo ágil.',
    'Teletrabajo, horario flexible, seguro médico, formación técnica.',
    32000.00,
    48000.00,
    'EUR',
    'Indefinido',
    'Teletrabajo',
    'Sevilla',
    'MID',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    2,
    56,
    9
FROM companies c WHERE c.name = 'Software Solutions S.L.'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Desarrollador Backend Python' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Arquitecto Cloud AWS',
    'Buscamos un arquitecto cloud para diseñar e implementar soluciones en AWS.',
    'Certificaciones AWS. Experiencia en arquitectura de sistemas cloud. Conocimientos en Docker y Kubernetes.',
    'Diseñar arquitecturas cloud. Implementar soluciones escalables. Optimizar costos y rendimiento.',
    'Salario competitivo, certificaciones pagadas, teletrabajo, seguro médico premium.',
    55000.00,
    75000.00,
    'EUR',
    'Indefinido',
    'Híbrido',
    'Bizkaia',
    'SENIOR',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    1,
    34,
    6
FROM companies c WHERE c.name = 'CloudSystems'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Arquitecto Cloud AWS' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Desarrollador Frontend Angular',
    'Únete a nuestro equipo de desarrollo frontend trabajando con Angular y TypeScript.',
    'Experiencia en Angular, TypeScript, RxJS. Conocimientos en HTML5, CSS3, y diseño responsive.',
    'Desarrollo de interfaces de usuario. Implementación de componentes reutilizables. Optimización de rendimiento.',
    'Teletrabajo, horario flexible, formación continua, ambiente de trabajo dinámico.',
    30000.00,
    45000.00,
    'EUR',
    'Indefinido',
    'Teletrabajo',
    'Málaga',
    'MID',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    2,
    67,
    11
FROM companies c WHERE c.name = 'WebDev Studio'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Desarrollador Frontend Angular' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Data Engineer',
    'Oportunidad para trabajar con big data y pipelines de datos.',
    'Experiencia en Python, Spark, Hadoop. Conocimientos en SQL, NoSQL, y ETL processes.',
    'Diseñar y mantener pipelines de datos. Optimizar procesos de ETL. Trabajar con grandes volúmenes de datos.',
    'Salario competitivo, teletrabajo, formación en tecnologías emergentes, seguro médico.',
    40000.00,
    60000.00,
    'EUR',
    'Indefinido',
    'Híbrido',
    'Zaragoza',
    'MID',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    1,
    43,
    7
FROM companies c WHERE c.name = 'DataTech Analytics'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Data Engineer' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Desarrollador iOS Swift',
    'Buscamos desarrollador iOS para crear aplicaciones nativas para iPhone y iPad.',
    'Experiencia en Swift, UIKit, SwiftUI. Conocimientos en Core Data, REST APIs, y App Store guidelines.',
    'Desarrollo de aplicaciones iOS. Mantenimiento de apps existentes. Publicación en App Store.',
    'Teletrabajo, horario flexible, MacBook Pro proporcionado, formación continua.',
    35000.00,
    52000.00,
    'EUR',
    'Indefinido',
    'Teletrabajo',
    'Murcia',
    'MID',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    1,
    28,
    5
FROM companies c WHERE c.name = 'MobileApps Pro'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Desarrollador iOS Swift' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Machine Learning Engineer',
    'Oportunidad para trabajar en proyectos de inteligencia artificial y machine learning.',
    'Experiencia en Python, TensorFlow, PyTorch. Conocimientos en machine learning, deep learning, y NLP.',
    'Desarrollar modelos de ML. Entrenar y optimizar algoritmos. Implementar soluciones de IA.',
    'Salario competitivo, investigación y desarrollo, teletrabajo, publicaciones científicas.',
    50000.00,
    70000.00,
    'EUR',
    'Indefinido',
    'Híbrido',
    'Granada',
    'SENIOR',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    1,
    51,
    8
FROM companies c WHERE c.name = 'AI Innovations'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Machine Learning Engineer' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Especialista en Ciberseguridad',
    'Buscamos un experto en ciberseguridad para proteger nuestros sistemas y datos.',
    'Experiencia en seguridad informática, ethical hacking, y análisis de vulnerabilidades. Certificaciones CISSP, CEH, o similares.',
    'Auditar sistemas de seguridad. Implementar medidas de protección. Responder a incidentes de seguridad.',
    'Salario competitivo, certificaciones pagadas, teletrabajo, seguro médico premium.',
    45000.00,
    65000.00,
    'EUR',
    'Indefinido',
    'Híbrido',
    'Alicante',
    'SENIOR',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    1,
    39,
    6
FROM companies c WHERE c.name = 'CyberSec Solutions'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Especialista en Ciberseguridad' AND o.company_id = c.id);

-- Insertar más ofertas para tener variedad de estados
INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'Desarrollador Junior Java',
    'Oportunidad para desarrolladores junior que quieran crecer profesionalmente.',
    'Conocimientos básicos en Java. Ganas de aprender y trabajar en equipo.',
    'Desarrollo de funcionalidades básicas. Aprendizaje continuo. Colaboración con el equipo.',
    'Formación continua, mentoría, ambiente de aprendizaje, crecimiento profesional.',
    22000.00,
    30000.00,
    'EUR',
    'Indefinido',
    'Presencial',
    'Madrid',
    'JUNIOR',
    'Grado Universitario',
    c.id,
    'PUBLISHED',
    2,
    123,
    25
FROM companies c WHERE c.name = 'TechCorp Solutions'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'Desarrollador Junior Java' AND o.company_id = c.id);

INSERT IGNORE INTO offers (title, description, requirements, responsibilities, benefits, salary_min, salary_max, salary_currency, contract_type, work_mode, location, experience_required, education_required, company_id, status, vacancies, views_count, applications_count)
SELECT 
    'DevOps Engineer',
    'Buscamos un DevOps para automatizar y optimizar nuestros procesos de despliegue.',
    'Experiencia en CI/CD, Docker, Kubernetes, Jenkins. Conocimientos en Linux y scripting.',
    'Automatizar despliegues. Gestionar infraestructura. Optimizar pipelines de CI/CD.',
    'Teletrabajo, horario flexible, formación continua, tecnologías de vanguardia.',
    38000.00,
    55000.00,
    'EUR',
    'Indefinido',
    'Teletrabajo',
    'Barcelona',
    'MID',
    'Grado Universitario',
    c.id,
    'DRAFT',
    1,
    0,
    0
FROM companies c WHERE c.name = 'InnovateLabs'
AND NOT EXISTS (SELECT 1 FROM offers o WHERE o.title = 'DevOps Engineer' AND o.company_id = c.id);

-- Insertar aplicaciones (al menos 10) para tener la aplicación "rodada"
INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'APPLIED',
    'Me interesa mucho esta posición. Tengo experiencia en las tecnologías requeridas y estoy muy motivado para formar parte de su equipo.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 5 DAY)
FROM users u, offers o
WHERE u.email = 'ana.garcia@example.com' 
AND o.title = 'Desarrollador Java Senior'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'REVIEWED',
    'Soy desarrollador full stack con experiencia en React y Node.js. Me encantaría formar parte de su equipo.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 4 DAY)
FROM users u, offers o
WHERE u.email = 'carlos.rodriguez@example.com' 
AND o.title = 'Desarrollador Full Stack React/Node.js'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'ACCEPTED',
    'Tengo amplia experiencia en marketing digital y gestión de campañas. Estoy muy interesado en esta oportunidad.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 3 DAY)
FROM users u, offers o
WHERE u.email = 'laura.martinez@example.com' 
AND o.title = 'Especialista en Marketing Digital'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'HIRED',
    'Soy desarrollador Python con experiencia en Django. Me encantaría trabajar en proyectos desafiantes.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 10 DAY)
FROM users u, offers o
WHERE u.email = 'david.lopez@example.com' 
AND o.title = 'Desarrollador Backend Python'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'REJECTED',
    'Me interesa esta posición aunque mi experiencia es más limitada. Estoy dispuesto a aprender.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 2 DAY)
FROM users u, offers o
WHERE u.email = 'maria.gonzalez@example.com' 
AND o.title = 'Arquitecto Cloud AWS'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'APPLIED',
    'Tengo experiencia en Angular y TypeScript. Me gustaría formar parte de su equipo de desarrollo.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM users u, offers o
WHERE u.email = 'jose.fernandez@example.com' 
AND o.title = 'Desarrollador Frontend Angular'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'REVIEWED',
    'Soy data engineer con experiencia en Python y Spark. Me interesa mucho esta oportunidad.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 6 DAY)
FROM users u, offers o
WHERE u.email = 'patricia.sanchez@example.com' 
AND o.title = 'Data Engineer'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'APPLIED',
    'Desarrollador iOS con experiencia en Swift. Me encantaría trabajar en aplicaciones innovadoras.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 7 DAY)
FROM users u, offers o
WHERE u.email = 'javier.ramirez@example.com' 
AND o.title = 'Desarrollador iOS Swift'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'ACCEPTED',
    'Machine Learning Engineer con experiencia en TensorFlow y PyTorch. Muy interesado en proyectos de IA.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 8 DAY)
FROM users u, offers o
WHERE u.email = 'sofia.torres@example.com' 
AND o.title = 'Machine Learning Engineer'
LIMIT 1;

INSERT IGNORE INTO applications (user_id, offer_id, status, cover_letter, cv_url, applied_at)
SELECT 
    u.id,
    o.id,
    'APPLIED',
    'Especialista en ciberseguridad con certificaciones. Me interesa proteger sistemas empresariales.',
    NULL,
    DATE_SUB(NOW(), INTERVAL 9 DAY)
FROM users u, offers o
WHERE u.email = 'miguel.jimenez@example.com' 
AND o.title = 'Especialista en Ciberseguridad'
LIMIT 1;

-- Asociar habilidades a ofertas
INSERT IGNORE INTO offer_skills (offer_id, skill_id, required)
SELECT o.id, s.id, TRUE
FROM offers o, skills s
WHERE o.title = 'Desarrollador Java Senior' 
AND s.name IN ('Java', 'Spring Boot', 'MySQL');

INSERT IGNORE INTO offer_skills (offer_id, skill_id, required)
SELECT o.id, s.id, TRUE
FROM offers o, skills s
WHERE o.title = 'Desarrollador Full Stack React/Node.js' 
AND s.name IN ('React', 'Node.js', 'JavaScript', 'MongoDB');

INSERT IGNORE INTO offer_skills (offer_id, skill_id, required)
SELECT o.id, s.id, TRUE
FROM offers o, skills s
WHERE o.title = 'Desarrollador Backend Python' 
AND s.name IN ('Python', 'PostgreSQL', 'Docker');

INSERT IGNORE INTO offer_skills (offer_id, skill_id, required)
SELECT o.id, s.id, TRUE
FROM offers o, skills s
WHERE o.title = 'Arquitecto Cloud AWS' 
AND s.name IN ('AWS', 'Docker', 'Kubernetes');

INSERT IGNORE INTO offer_skills (offer_id, skill_id, required)
SELECT o.id, s.id, TRUE
FROM offers o, skills s
WHERE o.title = 'Desarrollador Frontend Angular' 
AND s.name IN ('Angular', 'TypeScript', 'JavaScript');
