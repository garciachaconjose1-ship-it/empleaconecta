package com.empleaconecta.config;

import com.empleaconecta.security.CustomAuthenticationSuccessHandler;
import com.empleaconecta.security.EmailVerificationFilter;
import com.empleaconecta.security.JwtAuthenticationFilter;
import com.empleaconecta.security.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuración principal de seguridad.
 *
 * Define: 
 * - Autenticación: formulario y JWT. 
 * - Autorización: rutas públicas, protegidas y por rol. 
 * - Filtros personalizados: JWT y verificación de email.
 * - CORS, CSRF, sesiones, logout y remember-me.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Autowired
	private UserDetailsServiceImpl userDetailsService;

	@Autowired
	private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

	@Autowired
	private EmailVerificationFilter emailVerificationFilter;

	@Value("${app.remember-me.key:empleaconecta-remember-me-key-change-in-production}")
	private String rememberMeKey;

	/**
	 * Filtro JWT encargado de validar tokens en peticiones /api/.
	 */
	@Bean
	public JwtAuthenticationFilter authenticationJwtTokenFilter() {
		return new JwtAuthenticationFilter();
	}

	/**
	 * Expone el AuthenticationManager usado en el proceso de login.
	 */
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		return authConfig.getAuthenticationManager();
	}

	/**
	 * Codificador de contraseñas estándar basado en BCrypt.
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/**
	 * Cadena principal de configuración de seguridad Web + API.
	 */
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		// Configura CSRF: habilitado por defecto, deshabilitado solo para API REST
		CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
		requestHandler.setCsrfRequestAttributeName("_csrf");

		http.csrf(csrf -> csrf.csrfTokenRequestHandler(requestHandler).ignoringRequestMatchers("/api/**") // Deshabilitar
																											// CSRF solo
																											// para API
																											// REST
		)
				// Configuración de CORS para la API
				.cors(cors -> cors.configurationSource(corsConfigurationSource()))
				// Autorización por rutas y roles
				.authorizeHttpRequests(auth -> auth
						// API pública
						.requestMatchers("/api/auth/**").permitAll().requestMatchers("/api/offers/public/**")
						.permitAll().requestMatchers("/api/skills/**").permitAll()
						// Recursos estáticos
						.requestMatchers("/css/**", "/js/**", "/images/**", "/static/**", "/data/**").permitAll()
						// Entradas especiales .well-known - debe estar antes de otras rutas
						.requestMatchers("/.well-known/**").permitAll()
						// Página de error
						.requestMatchers("/error").permitAll()
						// Rutas restringidas según rol
						.requestMatchers("/offers/*/apply").hasRole("CANDIDATE").requestMatchers("/applications/my")
						.hasRole("CANDIDATE").requestMatchers("/applications/received").hasAnyRole("COMPANY", "ADMIN")
						.requestMatchers("/applications/*/status").hasAnyRole("COMPANY", "ADMIN")
						.requestMatchers("/profile/candidate/**").hasRole("CANDIDATE").requestMatchers("/admin/**")
						.hasRole("ADMIN")
						// Páginas públicas del sitio
						.requestMatchers("/", "/test", "/test-simple", "/test-layout", "/test-fragments", "/test-basic",
								"/index", "/offers", "/offers/**", "/about", "/contact", "/surveys", "/surveys/**")
						.permitAll().requestMatchers("/auth/**", "/login", "/register").permitAll()
						// Página de verificación obligatoria (accesible sin verificación)
						.requestMatchers("/auth/verify-email-required").authenticated()
						// Dashboard requiere autenticación
						.requestMatchers("/dashboard").authenticated()
						// Cualquier otra ruta necesita autenticación
						.anyRequest().authenticated())
				// Login mediante formulario (solo parte web)
				.formLogin(form -> form.loginPage("/auth/login").loginProcessingUrl("/login").usernameParameter("email")
						.passwordParameter("password").successHandler(customAuthenticationSuccessHandler)
						.failureUrl("/auth/login?error=true").permitAll())
				// Funcionalidad remember-me (sesiones prolongadas)
				.rememberMe(remember -> remember.key(rememberMeKey).tokenValiditySeconds(86400 * 30) // 30 días
						.userDetailsService(userDetailsService).rememberMeParameter("remember-me")
						.rememberMeCookieName("empleaconecta-remember-me"))
				// Logout y limpieza de sesión
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/auth/logout-success")
						.invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
				// Gestión de sesiones (parte web)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
						.maximumSessions(1).maxSessionsPreventsLogin(false))
				// Servicio encargado de obtener los datos del usuario autenticado
				.userDetailsService(userDetailsService);
		// Registro del filtro JWT antes del login por formulario
		http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
		// Agrega filtro de verificación de email después de la autenticación
		http.addFilterAfter(emailVerificationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	/**
	 * Configuración CORS aplicada únicamente a /api/**.
	 */
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(
				Arrays.asList("http://localhost:3000", "http://localhost:5173", "http://localhost:8080"));
		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("*"));
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/**", configuration);
		return source;
	}
}
