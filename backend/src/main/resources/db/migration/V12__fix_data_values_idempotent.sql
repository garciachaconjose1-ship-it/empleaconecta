-- =====================================================
-- V12: Corregir valores de forma idempotente (se puede ejecutar múltiples veces)
-- =====================================================
-- Esta migración actualiza los valores antiguos para que coincidan con locations.json

-- =====================================================
-- 1. ACTUALIZAR UBICACIONES
-- =====================================================

-- Actualizar ubicaciones en companies (solo si tienen valores antiguos)
UPDATE companies 
SET location = CASE 
    WHEN location LIKE '%Madrid%España%' OR location = 'Madrid, España' THEN 'Madrid'
    WHEN location LIKE '%Barcelona%España%' OR location = 'Barcelona, España' THEN 'Barcelona'
    WHEN location LIKE '%Valencia%España%' OR location = 'Valencia, España' THEN 'Valencia'
    WHEN location LIKE '%Sevilla%España%' OR location = 'Sevilla, España' THEN 'Sevilla'
    WHEN location LIKE '%Bilbao%' OR location = 'Bilbao, España' THEN 'Bizkaia'
    WHEN location LIKE '%Málaga%España%' OR location = 'Málaga, España' THEN 'Málaga'
    WHEN location LIKE '%Zaragoza%España%' OR location = 'Zaragoza, España' THEN 'Zaragoza'
    WHEN location LIKE '%Murcia%España%' OR location = 'Murcia, España' THEN 'Murcia'
    WHEN location LIKE '%Granada%España%' OR location = 'Granada, España' THEN 'Granada'
    WHEN location LIKE '%Alicante%España%' OR location = 'Alicante, España' THEN 'Alicante'
    ELSE location
END
WHERE location LIKE '%España%' AND location NOT IN (
    'Madrid', 'Barcelona', 'Valencia', 'Sevilla', 'Bizkaia', 
    'Málaga', 'Zaragoza', 'Murcia', 'Granada', 'Alicante'
);

-- Actualizar ubicaciones en offers (solo si tienen valores antiguos)
UPDATE offers 
SET location = CASE 
    WHEN location LIKE '%Madrid%España%' OR location = 'Madrid, España' THEN 'Madrid'
    WHEN location LIKE '%Barcelona%España%' OR location = 'Barcelona, España' THEN 'Barcelona'
    WHEN location LIKE '%Valencia%España%' OR location = 'Valencia, España' THEN 'Valencia'
    WHEN location LIKE '%Sevilla%España%' OR location = 'Sevilla, España' THEN 'Sevilla'
    WHEN location LIKE '%Bilbao%' OR location = 'Bilbao, España' THEN 'Bizkaia'
    WHEN location LIKE '%Málaga%España%' OR location = 'Málaga, España' THEN 'Málaga'
    WHEN location LIKE '%Zaragoza%España%' OR location = 'Zaragoza, España' THEN 'Zaragoza'
    WHEN location LIKE '%Murcia%España%' OR location = 'Murcia, España' THEN 'Murcia'
    WHEN location LIKE '%Granada%España%' OR location = 'Granada, España' THEN 'Granada'
    WHEN location LIKE '%Alicante%España%' OR location = 'Alicante, España' THEN 'Alicante'
    ELSE location
END
WHERE location LIKE '%España%' AND location NOT IN (
    'Madrid', 'Barcelona', 'Valencia', 'Sevilla', 'Bizkaia', 
    'Málaga', 'Zaragoza', 'Murcia', 'Granada', 'Alicante'
);

-- =====================================================
-- 2. ACTUALIZAR MODALIDAD DE TRABAJO
-- =====================================================

-- Actualizar modalidad de trabajo en offers
UPDATE offers 
SET work_mode = 'Teletrabajo'
WHERE work_mode = 'Remoto' OR work_mode LIKE '%Remoto%';

-- =====================================================
-- 3. ACTUALIZAR TIPOS DE CONTRATO
-- =====================================================

-- Actualizar tipos de contrato en offers (solo valores antiguos)
UPDATE offers 
SET contract_type = CASE 
    WHEN contract_type = 'Temporal' THEN 'Temporal por circunstancias de la producción'
    WHEN contract_type = 'Por obra o servicio' THEN 'Temporal por circunstancias de la producción'
    WHEN contract_type = 'Prácticas' THEN 'Formativo para la obtención de práctica profesional'
    WHEN contract_type = 'Formación' THEN 'Formativo en alternancia'
    WHEN contract_type = 'Interinidad' THEN 'Temporal por sustitución'
    WHEN contract_type = 'Relevo' THEN 'Temporal por sustitución'
    ELSE contract_type
END
WHERE contract_type IN ('Temporal', 'Por obra o servicio', 'Prácticas', 'Formación', 'Interinidad', 'Relevo');

-- =====================================================
-- 4. ACTUALIZAR NIVELES EDUCATIVOS
-- =====================================================

-- Actualizar niveles educativos en offers (solo valores antiguos)
UPDATE offers 
SET education_required = CASE 
    WHEN education_required = 'Formación Profesional (FP)' THEN 'Formación Profesional Grado Medio (FPGM)'
    WHEN education_required = 'Máster' THEN 'Máster Universitario'
    ELSE education_required
END
WHERE education_required IN ('Formación Profesional (FP)', 'Máster');

