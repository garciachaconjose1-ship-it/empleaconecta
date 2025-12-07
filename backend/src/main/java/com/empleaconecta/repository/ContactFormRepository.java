package com.empleaconecta.repository;

import com.empleaconecta.model.ContactForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * Repositorio encargado de gestionar operaciones CRUD y consultas específicas
 * relacionadas con los formularios de contacto enviados desde la plataforma.
 *
 * Este repositorio forma parte del módulo de soporte y comunicación,
 * permitiendo a los administradores:
 * - listar formularios recibidos
 * - filtrarlos por estado 
 * - filtrarlos por tipo de remitente
 * - consultar estadísticas,
 * - obtener historial de un usuario por email.
 *
 */
@Repository
public interface ContactFormRepository extends JpaRepository<ContactForm, Long> {
    
    Page<ContactForm> findByStatus(String status, Pageable pageable);
    
    Page<ContactForm> findByType(String type, Pageable pageable);
    
    Page<ContactForm> findByStatusAndType(String status, String type, Pageable pageable);
    
    long countByStatus(String status);
    
    long countByType(String type);
    
    List<ContactForm> findByEmailOrderByCreatedAtDesc(String email);
}

