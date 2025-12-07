-- =====================================================
-- V11: Corregir valores para que coincidan con locations.json
-- =====================================================
-- Actualiza los valores antiguos para que coincidan con locations.json
-- - Ubicaciones: "Ciudad, España" : "Provincia"
-- - Modalidad de trabajo: "Remoto" : "Teletrabajo"
-- - Tipos de contrato: valores antiguos : nuevos valores según legislación española
-- - Niveles educativos: valores antiguos : nuevos valores detallados

-- =====================================================
-- 1. ACTUALIZAR UBICACIONES
-- =====================================================

-- Actualizar ubicaciones en companies
-- Usar TRIM para eliminar espacios y manejar variaciones
UPDATE companies 
SET location = CASE 
    WHEN TRIM(location) = 'Madrid, España' THEN 'Madrid'
    WHEN TRIM(location) = 'Barcelona, España' THEN 'Barcelona'
    WHEN TRIM(location) = 'Valencia, España' THEN 'Valencia'
    WHEN TRIM(location) = 'Sevilla, España' THEN 'Sevilla'
    WHEN TRIM(location) = 'Bilbao, España' THEN 'Bizkaia'
    WHEN TRIM(location) = 'Málaga, España' THEN 'Málaga'
    WHEN TRIM(location) = 'Zaragoza, España' THEN 'Zaragoza'
    WHEN TRIM(location) = 'Murcia, España' THEN 'Murcia'
    WHEN TRIM(location) = 'Granada, España' THEN 'Granada'
    WHEN TRIM(location) = 'Alicante, España' THEN 'Alicante'
    WHEN location LIKE '%Bilbao%' THEN 'Bizkaia'
    WHEN location LIKE '%Madrid%España%' THEN 'Madrid'
    WHEN location LIKE '%Barcelona%España%' THEN 'Barcelona'
    WHEN location LIKE '%Valencia%España%' THEN 'Valencia'
    WHEN location LIKE '%Sevilla%España%' THEN 'Sevilla'
    WHEN location LIKE '%Málaga%España%' THEN 'Málaga'
    WHEN location LIKE '%Zaragoza%España%' THEN 'Zaragoza'
    WHEN location LIKE '%Murcia%España%' THEN 'Murcia'
    WHEN location LIKE '%Granada%España%' THEN 'Granada'
    WHEN location LIKE '%Alicante%España%' THEN 'Alicante'
    ELSE location
END
WHERE location LIKE '%, España' OR location LIKE '%España%';

-- Actualizar ubicaciones en offers
-- Usar TRIM para eliminar espacios y manejar variaciones
UPDATE offers 
SET location = CASE 
    WHEN TRIM(location) = 'Madrid, España' THEN 'Madrid'
    WHEN TRIM(location) = 'Barcelona, España' THEN 'Barcelona'
    WHEN TRIM(location) = 'Valencia, España' THEN 'Valencia'
    WHEN TRIM(location) = 'Sevilla, España' THEN 'Sevilla'
    WHEN TRIM(location) = 'Bilbao, España' THEN 'Bizkaia'
    WHEN TRIM(location) = 'Málaga, España' THEN 'Málaga'
    WHEN TRIM(location) = 'Zaragoza, España' THEN 'Zaragoza'
    WHEN TRIM(location) = 'Murcia, España' THEN 'Murcia'
    WHEN TRIM(location) = 'Granada, España' THEN 'Granada'
    WHEN TRIM(location) = 'Alicante, España' THEN 'Alicante'
    WHEN location LIKE '%Bilbao%' THEN 'Bizkaia'
    WHEN location LIKE '%Madrid%España%' THEN 'Madrid'
    WHEN location LIKE '%Barcelona%España%' THEN 'Barcelona'
    WHEN location LIKE '%Valencia%España%' THEN 'Valencia'
    WHEN location LIKE '%Sevilla%España%' THEN 'Sevilla'
    WHEN location LIKE '%Málaga%España%' THEN 'Málaga'
    WHEN location LIKE '%Zaragoza%España%' THEN 'Zaragoza'
    WHEN location LIKE '%Murcia%España%' THEN 'Murcia'
    WHEN location LIKE '%Granada%España%' THEN 'Granada'
    WHEN location LIKE '%Alicante%España%' THEN 'Alicante'
    ELSE location
END
WHERE location LIKE '%, España' OR location LIKE '%España%';

-- =====================================================
-- 2. ACTUALIZAR MODALIDAD DE TRABAJO
-- =====================================================

-- Actualizar modalidad de trabajo en offers
UPDATE offers 
SET work_mode = 'Teletrabajo'
WHERE TRIM(work_mode) = 'Remoto' OR work_mode LIKE '%Remoto%';

-- =====================================================
-- 3. ACTUALIZAR TIPOS DE CONTRATO
-- =====================================================

-- Actualizar tipos de contrato en offers
UPDATE offers 
SET contract_type = CASE 
    -- Valores antiguos que ya coinciden con los nuevos (no cambiar)
    WHEN contract_type = 'Indefinido' THEN 'Indefinido'
    WHEN contract_type = 'Fijo discontinuo' THEN 'Fijo discontinuo'
    
    -- Mapeos de valores antiguos a nuevos
    WHEN contract_type = 'Temporal' THEN 'Temporal por circunstancias de la producción'
    WHEN contract_type = 'Por obra o servicio' THEN 'Temporal por circunstancias de la producción'
    WHEN contract_type = 'Prácticas' THEN 'Formativo para la obtención de práctica profesional'
    WHEN contract_type = 'Formación' THEN 'Formativo en alternancia'
    WHEN contract_type = 'Interinidad' THEN 'Temporal por sustitución'
    WHEN contract_type = 'Relevo' THEN 'Temporal por sustitución'
    
    -- Si no coincide con ningún valor conocido, mantener el valor actual
    ELSE contract_type
END
WHERE contract_type IS NOT NULL 
  AND contract_type NOT IN (
    'Indefinido',
    'Temporal por circunstancias de la producción',
    'Temporal por sustitución',
    'Fijo discontinuo',
    'Formativo en alternancia',
    'Formativo para la obtención de práctica profesional'
  );

-- =====================================================
-- 4. ACTUALIZAR NIVELES EDUCATIVOS
-- =====================================================

-- Actualizar niveles educativos en offers
UPDATE offers 
SET education_required = CASE 
    -- Valores antiguos que ya coinciden con los nuevos (no cambiar)
    WHEN education_required = 'Sin estudios' THEN 'Sin estudios'
    WHEN education_required = 'Educación Primaria' THEN 'Educación Primaria'
    WHEN education_required = 'Educación Secundaria Obligatoria (ESO)' THEN 'Educación Secundaria Obligatoria (ESO)'
    WHEN education_required = 'Bachillerato' THEN 'Bachillerato'
    WHEN education_required = 'Grado Universitario' THEN 'Grado Universitario'
    WHEN education_required = 'Doctorado' THEN 'Doctorado'
    
    -- Mapeos de valores antiguos a nuevos
    WHEN education_required = 'Formación Profesional (FP)' THEN 'Formación Profesional Grado Medio (FPGM)'
    WHEN education_required = 'Máster' THEN 'Máster Universitario'
    
    -- Si no coincide con ningún valor conocido, mantener el valor actual
    ELSE education_required
END
WHERE education_required IS NOT NULL 
  AND education_required NOT IN (
    'Sin estudios',
    'Educación Primaria',
    'Educación Secundaria Obligatoria (ESO)',
    'Bachillerato',
    'Formación Profesional Grado Básico (FPB)',
    'Formación Profesional Grado Medio (FPGM)',
    'Formación Profesional Grado Superior (FPGS)',
    'Grado Universitario',
    'Máster Universitario',
    'Doctorado'
  );

