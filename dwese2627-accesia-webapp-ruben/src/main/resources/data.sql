-- Roles
INSERT IGNORE INTO roles (id, name, display_name, description) VALUES
(1, 'ROLE_ADMIN', 'Administrador', 'Gestiona los usuarios'),
(2, 'ROLE_USER', 'Usuario', 'Gestiona sus propios establecimientos y tipos de entrada');

-- Usuarios de prueba. La contraseña de todos es Accesia123 (se guarda cifrada con BCrypt)
-- El usuario 4 es para entrar con GitHub: en el campo email lleva el nombre de usuario de GitHub
-- El usuario 5 es para entrar con Google y para probar el reseteo de contraseña
INSERT IGNORE INTO users (id, email, password_hash, active, account_non_locked, last_password_change,
                          password_expires_at, failed_login_attempts, email_verified, must_change_password) VALUES
(1, 'admin@accesia.local', '$2a$10$jrCelA4pgwo5N7wGsgGnMO5CxfgAAA0Rf6cE1PFdWBYDKBN9xPlzy', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE),
(2, 'ruben@accesia.local', '$2a$10$I8mKlyARby9F15kiRKBDvOnSpzA2WVh2XMDIWM5x.TGlgQE4INp.y', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE),
(3, 'maria@accesia.local', '$2a$10$Cv/l9QI0QdL3Pt1tZrPN/uwOMoNi3DKMSUcBvMclToOHCXmVSa4ny', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE),
(4, 'RubenRuiz007', '$2a$10$V2ZXI.Y4cAMm5ZeDwPFTjug6YuTxFVhsCtMsnXx.fe83ct7FRf/96', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE),
(5, 'rruizortiz951@gmail.com', '$2a$10$..20FxERG555G.5wQ9Pf9O7BRg2OgL4hItvv003pc41UNan8aFu9m', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE);

-- Roles de cada usuario: el 1 es administrador y los demás son usuarios normales
INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (1, 1), (2, 2), (3, 2), (4, 2), (5, 2);

-- Perfiles
INSERT IGNORE INTO user_profiles (user_id, first_name, last_name, phone_number, bio, locale) VALUES
(2, 'Rubén', 'Ruiz Ortiz', '600000002', 'Dueño de la Sala Luna.', 'es_ES'),
(3, 'María', 'García López', '600000003', 'Dueña de El Rincón de Pepe.', 'es_ES');

-- Establecimientos (cada uno de UN usuario, que es el último número)
-- Cada usuario normal tiene dos: Rubén (1 y 3), María (2 y 4), GitHub (5 y 6) y Google (7 y 8)
INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('Sala Luna', 'DISCOTECA', 'Calle Betis 12, Sevilla', 'Discoteca con música electrónica los fines de semana.',
        500, 15.00, 18, TRUE, TRUE, TRUE, NULL, 2);

INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('El Rincón de Pepe', 'BAR', 'Avenida de la Constitución 5, Sevilla', 'Bar de tapas con terraza.',
        80, 0.00, NULL, FALSE, TRUE, TRUE, NULL, 3);

INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('Cartuja Center Live', 'SALA_CONCIERTOS', 'Calle Leonardo da Vinci 7, Sevilla', 'Sala de conciertos y eventos.',
        1500, 25.00, 16, TRUE, FALSE, TRUE, NULL, 2);

INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('FitZone Alixar', 'GIMNASIO', 'Calle Real 40, Castilleja de la Cuesta', 'Gimnasio con sala de musculación y clases.',
        120, 30.00, 16, TRUE, TRUE, TRUE, NULL, 3);

INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('The Old Pub', 'PUB', 'Calle Feria 21, Sevilla', 'Pub irlandés con música en directo.',
        150, 5.00, 18, FALSE, TRUE, FALSE, NULL, 4);

INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('Gimnasio Triana Fit', 'GIMNASIO', 'Calle San Jacinto 30, Sevilla', 'Gimnasio de barrio con clases dirigidas.',
        90, 25.00, 16, TRUE, TRUE, TRUE, NULL, 4);

INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('Café Teatro Alameda', 'RESTAURANTE', 'Alameda de Hércules 18, Sevilla', 'Restaurante con actuaciones en directo.',
        120, 10.00, NULL, FALSE, TRUE, TRUE, NULL, 5);

INSERT INTO establecimiento (nombre, tipo, direccion, descripcion, aforo_maximo, precio_referencia, edad_minima,
                             exige_cuenta_confirmada, aforo_publico, activo, imagen, user_id)
VALUES ('Sala Bécquer', 'SALA_CONCIERTOS', 'Calle Bécquer 7, Sevilla', 'Sala pequeña para conciertos acústicos.',
        300, 12.00, 16, TRUE, TRUE, TRUE, NULL, 5);

-- Tipos de entrada (cada uno de UN establecimiento)
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('General', 15.00, 400, 1);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('VIP', 40.00, 50, 1);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Lista de invitados', 0.00, 50, 1);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Pista', 25.00, 1200, 3);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Grada', 35.00, 300, 3);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Pase de día', 8.00, NULL, 4);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Bono mensual', 30.00, 100, 4);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Entrada con consumición', 5.00, 150, 5);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Consumición en barra', 3.00, 60, 2);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Reserva de mesa', 10.00, 20, 2);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Socio', 20.00, 100, 5);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Pase de día', 6.00, NULL, 6);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Bono trimestral', 65.00, 50, 6);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Cena con espectáculo', 35.00, 80, 7);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Solo espectáculo', 15.00, 40, 7);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Anticipada', 10.00, 200, 8);
INSERT INTO tipo_entrada (nombre, precio_referencia, cupo, establecimiento_id) VALUES ('Taquilla', 14.00, 100, 8);
