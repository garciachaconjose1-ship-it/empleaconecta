package com.empleaconecta.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Configuración personalizada del DataSource de la aplicación.
 *
 * Esta clase permite ajustar la URL de conexión antes de crear el pool de
 * conexiones Hikari, añadiendo parámetros obligatorios en tiempo de arranque
 * sin necesidad de modificarlos manualmente en application.yml.
 *
 * Objetivos principales: 
 * 1: Cargar propiedades del datasource definidas en spring.datasource.
 * 2: Comprobar y corregir parámetros críticos de la URL
 * (useSSL, allowPublicKeyRetrieval) 3: Crear un HikariDataSource con la URL final validada.
 */
@Configuration
public class DataSourceConfig {

	@Value("${spring.datasource.url}")
	private String jdbcUrl;

	/**
	 * Carga las propiedades del datasource desde spring.datasource.* Se marca
	 * como @Primary para que Spring utilice esta configuración por defecto.
	 */
	@Bean
	@Primary
	@ConfigurationProperties("spring.datasource")
	public DataSourceProperties dataSourceProperties() {
		return new DataSourceProperties();
	}

	/**
	 * Construye el DataSource final usando HikariCP.
	 *
	 * Este método: 
	 * - Obtiene la URL proporcionada en application.yml 
	 * - Verifica si incluye ciertos parámetros de seguridad/conectividad
	 * - Los añade o modifica cuando sea necesario 
	 * - Inicializa HikariDataSource con la URL resultante
	 *
	 * @param properties propiedades básicas del datasource
	 * @return DataSource configurado con HikariCP
	 */

	@Bean
	@Primary
	public DataSource dataSource(DataSourceProperties properties) {
		String url = properties.getUrl();

		// Agrega parámetros necesarios si no están presentes
		if (url != null) {
			StringBuilder urlBuilder = new StringBuilder(url);

			// Verifica si ya tiene parámetros
			boolean hasParams = url.contains("?");
			String separator = hasParams ? "&" : "?";

			// Agrega allowPublicKeyRetrieval si no está presente
			if (!url.contains("allowPublicKeyRetrieval")) {
				urlBuilder.append(separator).append("allowPublicKeyRetrieval=true");
				separator = "&";
			}

			// Agrega useSSL=false si no está presente (o actualizar si está)
			if (!url.contains("useSSL=")) {
				urlBuilder.append(separator).append("useSSL=false");
			} else if (url.contains("useSSL=true")) {
				// Reemplaza useSSL=true por useSSL=false
				url = url.replace("useSSL=true", "useSSL=false");
				urlBuilder = new StringBuilder(url);
			}

			// Crea HikariDataSource con la URL modificada
			HikariConfig config = new HikariConfig();
			config.setJdbcUrl(urlBuilder.toString());
			config.setUsername(properties.getUsername());
			config.setPassword(properties.getPassword());
			config.setDriverClassName(properties.getDriverClassName());

			return new HikariDataSource(config);
		}

		// Si no existe URL, se usa el DataSource por defecto de Spring Boot
		return properties.initializeDataSourceBuilder().build();
	}
}
