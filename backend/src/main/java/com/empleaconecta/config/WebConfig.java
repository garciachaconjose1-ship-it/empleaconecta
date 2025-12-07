package com.empleaconecta.config;

import nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración MVC de la aplicación.
 *
 * Esta clase define: 
 * 1: Mapeo manual de recursos estáticos (CSS, JS, imágenes, JSON, uploads). 
 * 2: Controladores de vista simples (sin lógica) como la página de error. 
 * 3: Registro del dialecto de plantillas para soporte de layouts en Thymeleaf.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
	/**
	 * Configura rutas para servir recursos estáticos y archivos subidos.
	 *
	 * Esto permite: 
	 * 
	 * - Mapear subcarpetas de /static/ para mejor organización. 
	 * - Servir archivos externos como CVs o vídeos subidos por empresas. 
	 * - Definir tiempo de caché para optimizar rendimiento.
	 */

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// Recursos CSS
		registry.addResourceHandler("/css/**").addResourceLocations("classpath:/static/css/").setCachePeriod(3600);
		// Recursos JavaScript
		registry.addResourceHandler("/js/**").addResourceLocations("classpath:/static/js/").setCachePeriod(3600);
		// Imágenes
		registry.addResourceHandler("/images/**").addResourceLocations("classpath:/static/images/")
				.setCachePeriod(3600);
		// Otros estáticos desde /static/
		registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/").setCachePeriod(3600);
		// Archivos JSON (como provincias/localidades)

		registry.addResourceHandler("/data/**").addResourceLocations("classpath:/static/data/").setCachePeriod(3600);

		// CVs subidos por los candidatos (almacenados en disco local)
		registry.addResourceHandler("/uploads/cvs/**").addResourceLocations("file:uploads/cvs/").setCachePeriod(3600);

		// Vídeos subidos por empresas (almacenados en disco local)
		registry.addResourceHandler("/uploads/videos/**").addResourceLocations("file:uploads/videos/")
				.setCachePeriod(3600);

		// Ignora rutas .well-known (para evitar errores 500 con Chrome DevTools, etc.)
		// Esto permite que Spring maneje la ruta sin buscar el recurso
		registry.setOrder(1);
	}

	/**
	 * Registra controladores de vista sin lógica asociada.
	 *
	 * Aquí se mapea directamente la ruta /error hacia la plantilla 'error.html'.
	 * Útil para personalizar la página de error sin crear un controlador completo.
	 */
	@Override
	public void addViewControllers(ViewControllerRegistry registry) {
		// Configurar página de error personalizada
		registry.addViewController("/error").setViewName("error");
	}

	/**
	 * Registra el dialecto de layouts de Thymeleaf.
	 *
	 * Necesario para habilitar: - layout:decorate - layout:fragment - Reutilización
	 * de plantillas base
	 *
	 * Sin este bean, los layouts no funcionarían en Spring Boot 3.
	 */

	@Bean
	public LayoutDialect layoutDialect() {
		return new LayoutDialect();
	}
}
