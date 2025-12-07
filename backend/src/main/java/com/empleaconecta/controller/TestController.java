package com.empleaconecta.controller;

import com.empleaconecta.dto.OfferResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Controlador destinado exclusivamente a pruebas visuales dentro del sistema.
 *
 * Objetivo: 
 * - Probar fragments, layouts, estilos, componentes Thymeleaf y
 *   elementos del diseño sin depender de datos reales de la base de datos. 
 * - Generar una oferta ficticia para validar plantillas reutilizables.
 *
 */
@Controller
public class TestController {

	@GetMapping("/test-fragments")
	public String testFragments(Model model) {
		// Crear oferta de prueba
		OfferResponse testOffer = new OfferResponse();
		testOffer.setId(1L);
		testOffer.setTitle("Desarrollador Full Stack Java");
		testOffer.setDescription(
				"Buscamos un desarrollador Full Stack con experiencia en Java y Spring Boot para unirse a nuestro equipo de desarrollo. Trabajarás en proyectos innovadores utilizando las últimas tecnologías.");
		testOffer.setCompanyName("Tech Solutions S.A.");
		testOffer.setLocation("Madrid");
		testOffer.setContractType("Indefinido");
		testOffer.setWorkMode("Híbrido");
		testOffer.setSalaryMin(new BigDecimal("35000"));
		testOffer.setSalaryMax(new BigDecimal("45000"));
		testOffer.setSalaryCurrency("EUR");
		testOffer.setCreatedAt(LocalDateTime.now());
		testOffer.setSkills(Set.of("Java", "Spring Boot", "React", "MySQL"));

		model.addAttribute("testOffer", testOffer);
		model.addAttribute("pageTitle", "Test de Fragments");

		return "test-fragments";
	}

	@GetMapping("/test-simple")
	public String testSimple() {
		return "test-simple";
	}

	@GetMapping("/test-basic")
	public String testBasic(Model model) {
		// Crear oferta de prueba
		OfferResponse testOffer = new OfferResponse();
		testOffer.setId(1L);
		testOffer.setTitle("Desarrollador Full Stack Java");
		testOffer.setDescription(
				"Buscamos un desarrollador Full Stack con experiencia en Java y Spring Boot para unirse a nuestro equipo de desarrollo. Trabajarás en proyectos innovadores utilizando las últimas tecnologías.");
		testOffer.setCompanyName("Tech Solutions S.A.");
		testOffer.setLocation("Madrid");
		testOffer.setContractType("Indefinido");
		testOffer.setWorkMode("Híbrido");
		testOffer.setSalaryMin(new BigDecimal("35000"));
		testOffer.setSalaryMax(new BigDecimal("45000"));
		testOffer.setSalaryCurrency("EUR");
		testOffer.setCreatedAt(LocalDateTime.now());
		testOffer.setSkills(Set.of("Java", "Spring Boot", "React", "MySQL"));

		model.addAttribute("testOffer", testOffer);
		model.addAttribute("pageTitle", "Test Básico");

		return "test-basic";
	}

	@GetMapping("/test-layout")
	public String testLayout(Model model) {
		// Crear oferta de prueba
		OfferResponse testOffer = new OfferResponse();
		testOffer.setId(1L);
		testOffer.setTitle("Desarrollador Full Stack Java");
		testOffer.setDescription(
				"Buscamos un desarrollador Full Stack con experiencia en Java y Spring Boot para unirse a nuestro equipo de desarrollo. Trabajarás en proyectos innovadores utilizando las últimas tecnologías.");
		testOffer.setCompanyName("Tech Solutions S.A.");
		testOffer.setLocation("Madrid");
		testOffer.setContractType("Indefinido");
		testOffer.setWorkMode("Híbrido");
		testOffer.setSalaryMin(new BigDecimal("35000"));
		testOffer.setSalaryMax(new BigDecimal("45000"));
		testOffer.setSalaryCurrency("EUR");
		testOffer.setCreatedAt(LocalDateTime.now());
		testOffer.setSkills(Set.of("Java", "Spring Boot", "React", "MySQL"));

		model.addAttribute("testOffer", testOffer);
		model.addAttribute("pageTitle", "Test Layout");

		return "test-layout";
	}
}
