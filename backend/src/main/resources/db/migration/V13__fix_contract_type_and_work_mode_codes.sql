-- =====================================================
-- V13: Convertir códigos antiguos a valores del JSON
-- =====================================================
-- Convierte los códigos antiguos (FULL_TIME, HYBRID, etc.) a los valores del JSON
-- que ahora se guardan directamente en la base de datos

-- =====================================================
-- 1. ACTUALIZAR MODALIDAD DE TRABAJO (work_mode)
-- =====================================================

-- Convertir códigos antiguos a valores del JSON
UPDATE offers 
SET work_mode = CASE 
    WHEN work_mode = 'REMOTE' OR work_mode = 'Remoto' THEN 'Teletrabajo'
    WHEN work_mode = 'ONSITE' OR work_mode = 'Presencial' THEN 'Presencial'
    WHEN work_mode = 'HYBRID' OR work_mode = 'Híbrido' THEN 'Híbrido'
    ELSE work_mode
END
WHERE work_mode IN ('REMOTE', 'Remoto', 'ONSITE', 'Presencial', 'HYBRID', 'Híbrido');

-- =====================================================
-- 2. ACTUALIZAR TIPOS DE CONTRATO (contract_type)
-- =====================================================

-- Convertir códigos antiguos a valores del JSON
UPDATE offers 
SET contract_type = CASE 
    WHEN contract_type = 'FULL_TIME' THEN 'Indefinido'
    WHEN contract_type = 'PART_TIME' OR contract_type = 'Temporal' THEN 'Temporal por circunstancias de la producción'
    WHEN contract_type = 'CONTRACT' OR contract_type = 'Por obra o servicio' THEN 'Temporal por circunstancias de la producción'
    WHEN contract_type = 'INTERNSHIP' OR contract_type = 'Prácticas' THEN 'Formativo para la obtención de práctica profesional'
    ELSE contract_type
END
WHERE contract_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP', 'Temporal', 'Por obra o servicio', 'Prácticas');

