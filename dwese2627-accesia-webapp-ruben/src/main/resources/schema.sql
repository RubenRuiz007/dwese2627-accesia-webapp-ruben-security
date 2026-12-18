-- Primero se borra la tabla hija (tipo_entrada) y después la padre (establecimiento)
DROP TABLE IF EXISTS tipo_entrada;
DROP TABLE IF EXISTS establecimiento;

-- Las tablas de usuarios no se borran al arrancar, para no perder los usuarios ni los perfiles creados

-- Tabla USERS (usuarios de la aplicación)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(500) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    last_password_change DATETIME NULL,
    password_expires_at DATETIME NULL,
    failed_login_attempts INT DEFAULT 0,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    must_change_password BOOLEAN NOT NULL DEFAULT FALSE
);

-- Tabla ROLES
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL
);

-- Tabla intermedia N:M entre USERS y ROLES
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Tabla USER_PROFILES (perfil del usuario, relación 1:1 con USERS)
CREATE TABLE IF NOT EXISTS user_profiles (
    user_id BIGINT NOT NULL,
    first_name      VARCHAR(100)  NOT NULL,
    last_name       VARCHAR(100)  NOT NULL,
    phone_number    VARCHAR(30)  NULL,
    profile_image   VARCHAR(255) NULL,
    bio             VARCHAR(500) NULL,
    locale          VARCHAR(10)  NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_profiles PRIMARY KEY (user_id),
    CONSTRAINT fk_user_profiles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Tabla PASSWORD_RESET_TOKENS (enlaces para resetear la contraseña)
-- Se guarda el hash del token, nunca el token original
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME NOT NULL,
    used_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    request_ip VARCHAR(45) NULL,
    user_agent VARCHAR(255) NULL,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_prt_user_id (user_id),
    INDEX idx_prt_token_hash (token_hash),
    INDEX idx_prt_expires_at (expires_at)
);

-- Tabla ESTABLECIMIENTO (lado "1" de la relación "Ofrece")
-- AforoActual no se guarda porque es un atributo derivado (se calcularía a partir de los accesos).
-- Cada establecimiento pertenece a UN usuario (user_id NOT NULL).
-- ON DELETE RESTRICT: no deja borrar un usuario si todavía tiene establecimientos.
CREATE TABLE establecimiento
(
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre                  VARCHAR(150)  NOT NULL,
    tipo                    VARCHAR(30)   NOT NULL,
    direccion               VARCHAR(255)  NOT NULL,
    descripcion             VARCHAR(1000),
    aforo_maximo            INT           NOT NULL,
    precio_referencia       DECIMAL(8, 2) NOT NULL,
    edad_minima             INT,
    exige_cuenta_confirmada BOOLEAN       NOT NULL DEFAULT FALSE,
    aforo_publico           BOOLEAN       NOT NULL DEFAULT TRUE,
    activo                  BOOLEAN       NOT NULL DEFAULT TRUE,
    imagen                  VARCHAR(500),
    user_id                 BIGINT        NOT NULL,
    CONSTRAINT fk_establecimiento_user
        FOREIGN KEY (user_id) REFERENCES users (id)
            ON DELETE RESTRICT,
    -- No puede haber dos establecimientos con el mismo nombre en la misma dirección
    CONSTRAINT uk_establecimiento_nombre_direccion UNIQUE (nombre, direccion)
);

-- Tabla TIPO_ENTRADA (lado "N" de la relación "Ofrece")
-- Es una entidad fuerte: tiene su propio id.
-- Cada tipo de entrada pertenece obligatoriamente a UN establecimiento (establecimiento_id NOT NULL).
-- ON DELETE RESTRICT: no deja borrar un establecimiento si todavía tiene tipos de entrada.
CREATE TABLE tipo_entrada
(
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre             VARCHAR(100)  NOT NULL,
    precio_referencia  DECIMAL(8, 2) NOT NULL,
    cupo               INT,
    establecimiento_id BIGINT        NOT NULL,
    CONSTRAINT fk_tipo_entrada_establecimiento
        FOREIGN KEY (establecimiento_id) REFERENCES establecimiento (id)
            ON DELETE RESTRICT,
    -- Un mismo establecimiento no puede tener dos tipos de entrada con el mismo nombre
    CONSTRAINT uk_tipo_entrada_establecimiento_nombre UNIQUE (establecimiento_id, nombre)
);
