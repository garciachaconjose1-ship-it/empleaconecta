package com.empleaconecta.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador encargado de gestionar la página de inicio pública de la
 * aplicación.
 *
 * Este controlador no requiere autenticación y actúa como punto de entrada
 * principal al sitio web de EmpleaConecta.
 *
 * Ruta: GET /
 *
 * Funciones: 
 * - Mostrar la página principal. 
 * - Establecer el título dinámico de la página.
 *
 * La vista retornada es "index"
 */
@Controller
public class HomeController {
	/**
	 * Maneja la petición GET a la raíz del sitio web.
	 *
	 * GET /
	 * Carga la página de inicio y añade un título.
	 *
	 * @param model Modelo para enviar atributos a la vista.
	 * @return Nombre de la vista Thymeleaf: "index".
	 */
	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("pageTitle", "Inicio");
		return "index";
	}
}
