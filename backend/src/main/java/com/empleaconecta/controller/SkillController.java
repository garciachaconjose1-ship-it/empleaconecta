package com.empleaconecta.controller;

import com.empleaconecta.model.Skill;
import com.empleaconecta.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de habilidades (skills) utilizadas en
 * perfiles de candidato y ofertas de trabajo.
 *
 * Ruta base: /api/skills
 *
 * Finalidad: 
 * - Proporcionar al frontend la lista completa de habilidades disponibles. 
 * - Permitir la búsqueda de habilidades por categoría. 
 * - Permitir búsqueda por nombre parcial, útil en autocompletados.
 *
 * Este controlador sirve únicamente datos de lectura.
 */
@RestController
@RequestMapping("/api/skills")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SkillController {

	@Autowired
	private SkillRepository skillRepository;

	/**
	 * Devuelve todas las skills registradas en la base de datos.
	 *
	 * GET /api/skills
	 *
	 * Útil para poblar listas completas, selectores o formularios de
	 * creación/edición.
	 *
	 * Retorna: 
	 * - Lista completa de Skill.
	 */
	@GetMapping
	public ResponseEntity<List<Skill>> getAllSkills() {
		List<Skill> skills = skillRepository.findAll();
		return ResponseEntity.ok(skills);
	}

	/**
	 * Devuelve las skills filtradas por categoría.
	 *
	 * GET /api/skills/category/{category}
	 *
	 * Retorna: 
	 * - Lista de habilidades pertenecientes a la categoría solicitada.
	 */
	@GetMapping("/category/{category}")
	public ResponseEntity<List<Skill>> getSkillsByCategory(@PathVariable String category) {
		List<Skill> skills = skillRepository.findByCategory(category);
		return ResponseEntity.ok(skills);
	}

	/**
	 * Busca una habilidad por coincidencia parcial en el nombre.
	 *
	 * Funciona con coincidencia "contains" ignorando mayúsculas/minúsculas.
	 *
	 * Retorna: 
	 * - Lista de habilidades cuyo nombre contiene el texto indicado.
	 */

	@GetMapping("/search")
	public ResponseEntity<List<Skill>> searchSkills(@RequestParam String name) {
		List<Skill> skills = skillRepository.findByNameContainingIgnoreCase(name);
		return ResponseEntity.ok(skills);
	}
}
