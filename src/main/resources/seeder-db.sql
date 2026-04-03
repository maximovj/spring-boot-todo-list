-- ==========================================
-- LIMPIAR TABLAS (mantener integridad)
-- ==========================================
DELETE FROM user_tasks;
DELETE FROM tbl_tasks;
DELETE FROM tbl_users;

-- Reiniciar secuencias (PostgreSQL)
ALTER SEQUENCE tbl_users_user_id_seq RESTART WITH 1;
ALTER SEQUENCE tbl_tasks_task_id_seq RESTART WITH 1;

-- ==========================================
-- INSERTAR USUARIOS
-- ==========================================
-- Nota: Las contraseñas deben estar encriptadas con BCrypt
-- Para 'user123' -> $2a$10$JIO05iXYMsePv/1ZyoMWA.iMUTUuU788ryj3Ljfg2/AudT.o7E0ym
-- Para 'admin123' -> $2a$10$7N6y/8HnrHmEwxEDaBLupeW5afD6bpgG5.wJvIM5yeBkPctLQwsO2

INSERT INTO tbl_users (name, username, email, password, enabled, role) VALUES 
('John Doe', 'john.doe', 'john.doe@example.com', '$2a$10$JIO05iXYMsePv/1ZyoMWA.iMUTUuU788ryj3Ljfg2/AudT.o7E0ym', true, 'USER'),
('Jane Smith', 'jane.smith', 'jane.smith@example.com', '$2a$10$JIO05iXYMsePv/1ZyoMWA.iMUTUuU788ryj3Ljfg2/AudT.o7E0ym', true, 'USER'),
('Kale Thor', 'kaler.thror', 'kale.thor@example.com', '$2a$10$JIO05iXYMsePv/1ZyoMWA.iMUTUuU788ryj3Ljfg2/AudT.o7E0ym', true, 'USER'),
('Patrick Job', 'patrick.job', 'patrick.job@example.com', '$2a$10$JIO05iXYMsePv/1ZyoMWA.iMUTUuU788ryj3Ljfg2/AudT.o7E0ym', true, 'USER'),
('Admin User', 'admin', 'admin@example.com', '$2a$10$7N6y/8HnrHmEwxEDaBLupeW5afD6bpgG5.wJvIM5yeBkPctLQwsO2', true, 'ADMIN');

-- ==========================================
-- INSERTAR TAREAS (7 por cada usuario = 35 tareas)
-- ==========================================
-- John Doe (user_id=1)
INSERT INTO tbl_tasks (task_name, task_description, task_status, user_id) VALUES
('Implementar autenticación JWT', 'Configurar Spring Security con JWT para la API', 'COMPLETED', 1),
('Diseñar base de datos', 'Crear el modelo relacional de usuarios y tareas', 'COMPLETED', 1),
('Desarrollar CRUD de tareas', 'Implementar endpoints para crear, leer, actualizar y eliminar tareas', 'IN_PROGRESS', 1),
('Escribir documentación API', 'Documentar todos los endpoints con Swagger/OpenAPI', 'PENDING', 1),
('Implementar paginación', 'Agregar paginación y ordenamiento a los listados', 'IN_PROGRESS', 1),
('Crear filtros de búsqueda', 'Permitir filtrar tareas por nombre, estado y descripción', 'PENDING', 1),
('Escribir pruebas unitarias', 'Crear pruebas para los servicios y controladores', 'PENDING', 1);

-- Jane Smith (user_id=2)
INSERT INTO tbl_tasks (task_name, task_description, task_status, user_id) VALUES
('Diseñar UI del dashboard', 'Crear prototipos en Figma para el panel de control', 'COMPLETED', 2),
('Desarrollar frontend React', 'Implementar componentes principales de la aplicación', 'IN_PROGRESS', 2),
('Integrar API con frontend', 'Conectar el frontend con los endpoints del backend', 'IN_PROGRESS', 2),
('Optimizar rendimiento', 'Mejorar tiempos de carga y rendimiento general', 'PENDING', 2),
('Implementar modo oscuro', 'Agregar soporte para tema oscuro/claro', 'PENDING', 2),
('Corregir bugs visuales', 'Arreglar problemas de CSS en dispositivos móviles', 'PENDING', 2),
('Agregar animaciones', 'Incluir transiciones y animaciones suaves', 'PENDING', 2);

-- Kale Thor (user_id=3)
INSERT INTO tbl_tasks (task_name, task_description, task_status, user_id) VALUES
('Configurar servidor producción', 'Preparar instancia AWS para deployment', 'COMPLETED', 3),
('Implementar CI/CD', 'Configurar pipeline con GitHub Actions', 'COMPLETED', 3),
('Monitoreo y logging', 'Implementar ELK stack o similar', 'IN_PROGRESS', 3),
('Backup automático', 'Configurar backups diarios de la base de datos', 'IN_PROGRESS', 3),
('Escalabilidad horizontal', 'Preparar arquitectura para múltiples instancias', 'PENDING', 3),
('Seguridad y firewall', 'Configurar reglas de seguridad y WAF', 'PENDING', 3),
('Optimizar consultas SQL', 'Revisar y optimizar queries lentas', 'PENDING', 3);

-- Patrick Job (user_id=4)
INSERT INTO tbl_tasks (task_name, task_description, task_status, user_id) VALUES
('Migrar datos existentes', 'Migrar datos del sistema legacy', 'COMPLETED', 4),
('Implementar caché', 'Agregar Redis para mejorar rendimiento', 'IN_PROGRESS', 4),
('Crear sistema de notificaciones', 'Implementar emails y notificaciones push', 'PENDING', 4),
('Auditoría de acciones', 'Registrar todas las acciones de usuarios', 'PENDING', 4),
('Exportar reportes', 'Generar reportes en PDF y Excel', 'PENDING', 4),
('Implementar roles y permisos', 'Refinar sistema de autorización', 'IN_PROGRESS', 4),
('Dockerizar aplicación', 'Crear Dockerfile y docker-compose', 'COMPLETED', 4);

-- Admin User (user_id=5)
INSERT INTO tbl_tasks (task_name, task_description, task_status, user_id) VALUES
('Supervisar despliegue', 'Coordinar el deployment a producción', 'IN_PROGRESS', 5),
('Revisar código PRs', 'Hacer code review de todos los pull requests', 'IN_PROGRESS', 5),
('Actualizar dependencias', 'Mantener actualizadas las librerías', 'PENDING', 5),
('Gestionar equipo', 'Organizar sprints y asignar tareas', 'COMPLETED', 5),
('Planificar próximas features', 'Definir roadmap del producto', 'IN_PROGRESS', 5),
('Revisar métricas', 'Analizar KPIs y rendimiento del sistema', 'PENDING', 5),
('Mantener documentación', 'Actualizar documentación técnica y de usuario', 'PENDING', 5);