# EmpleaConecta (Spring Boot + Thymeleaf) — Guía rápida para correr el proyecto

Stack: Java 17+, Spring Boot (Web, Security, Data JPA, Flyway), MySQL 8, Maven, Thymeleaf + Bootstrap.

## 1) Requisitos

- Java 17
- Maven 3.6
- MySQL 8 en localhost
- Cliente MySQL (opcional)

## 2) Base de datos

1. Crear la base si no existe:


mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS empleaconecta_dev DEFAULT CHARACTER SET utf8mb4;"


1. (Opcional) Crear usuario y permisos:


CREATE USER IF NOT EXISTS 'empleaconecta'@'%' IDENTIFIED BY 'empleaconecta';
GRANT ALL PRIVILEGES ON empleaconecta_dev.* TO 'empleaconecta'@'%';
FLUSH PRIVILEGES;


## 3) Variables de entorno mínimas

Exporta antes de correr (ajusta credenciales locales):

```bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/empleaconecta_dev?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
export SPRING_DATASOURCE_USERNAME="root"   # o empleaconecta
export SPRING_DATASOURCE_PASSWORD="<tu_password>"   # o empleaconecta
export APP_JWT_SECRET="change_this_secret"
export APP_JWT_EXPIRATION_MS=86400000
```

## 4) Ejecutar la aplicación

Desde `backend/`:


## 5) URLs útiles

- Home: `http://localhost:8080/`
- Login: `http://localhost:8080/auth/login`
- Registro: `http://localhost:8080/auth/register`
- Dashboard: `http://localhost:8080/dashboard`
- Ofertas: `http://localhost:8080/offers`

## 6) Flujo rápido de prueba

1. Regístrate como CANDIDATE o COMPANY en `/auth/register`.
2. Inicia sesión en `/auth/login` (opción "Recordarme" disponible).
3. Verás el dashboard con acciones según tu rol.
4. Cierra sesión desde el menú del usuario (redirige a `/auth/logout-success`).

## 7) Problemas comunes

- Puerto 8080 en uso: libera el proceso o cambia `server.port`.
- MySQL acceso denegado: verifica usuario/clave y que la DB `empleaconecta_dev` exista.
- Estáticos/plantillas: se sirven desde `backend/src/main/resources/static` y `templates`.

## 8) Estructura relevante

```text
backend/
  src/main/resources/
    templates/         # Thymeleaf (auth/, offers/, layout/ ...)
    static/            # css/, js/, img/
    db/migration/      # Flyway (V1__init.sql)
```

