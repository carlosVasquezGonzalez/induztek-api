INSERT IGNORE INTO tipo_usuarios (id, tipo_usuario) VALUES
    (1, 'Gerente'), (2, 'Técnico');

INSERT IGNORE INTO users (nombre, usuario, password, profile_image_uri, tipo_usuario_id) VALUES
    ('Carlos Gerente', 'gerente', '1234', NULL, 1),
    ('Juan Técnico', 'tecnico', '1234', NULL, 2);