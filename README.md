# Api To-do List  

Se uso Spring Boot v3 + Java v17 + PostgreSQL v17 + Swagger/OpenAPI

**Características principales**:

- Crear nuevos usuarios
- Autenticar usuarios y generar un TOKEN(accessToken)
- Crear, Leer, Actualizar y Eliminar tareas
- Un USER solo puede crear, ver, editar yeliminar sus propias tareas.
- Un ADMIN puede ver y eliminar las tareas decualquier usuario.


## NOTAS

- Este API tiene un prefijo **( /api/v1 )**
- Este Postman Collection tiene definido una variable 
    - **BASE_URL_TASKS** con valor _**http://localhost:8080/api/v1/tasks**_
    - **BASE_URL_AUTH** con valor _**http://localhost:8080/api/v1/auth**_
    - **TOKEN**
- Los endpoint publicos son **/**, **/swagger-ui.html**, **/api/v1/auth/login** y **/api/v1/auth/register**
- Los endpoint protegidos son **/api/v1/tasks/**** 
- La documentación de la API son **/**, **/swagger-ui.html**
- Los métodos HTTP GET, PATCH, DELETE requieren de un **id,** en Postman Collection se incluyen **id** fake consulte más **id** en **GET {{BASE_URL_TASKS}} (Ver tareas)**

## Datos insertados

### Usuarios (5 registros)
| Username | Nombre | Rol | Contraseña (BCrypt) |
|----------|--------|-----|---------------------|
| john.doe | John Doe | USER | user123 |
| jane.smith | Jane Smith | USER | user123 |
| kaler.thror | Kale Thor | USER | user123 |
| patrick.job | Patrick Job | USER | user123 |
| admin | Admin User | ADMIN | admin123 |

> Todos los usuarios están habilitados (`enabled = true`)

### Tareas (35 registros)
Distribución por usuario:
- **John Doe** (user_id=1): 7 tareas
- **Jane Smith** (user_id=2): 7 tareas  
- **Kale Thor** (user_id=3): 7 tareas
- **Patrick Job** (user_id=4): 7 tareas
- **Admin User** (user_id=5): 7 tareas

#### Estados de tareas por usuario
- **COMPLETED**: 9 tareas
- **IN_PROGRESS**: 12 tareas  
- **PENDING**: 14 tareas

## Cómo levantar AUTOMATICA con Docker Y Docker Compose

1. **Requisitos**
   
    - Docker y docker-composer
    - Eliminar archivo `.env`
    - Puerto `8080` libre en tu máquina (o ajusta `APP_PORT` en `docker-compose.yml`)

2. **Levantar la API en contenedores**:
   
```shell
docker-compose up
# o, si quieres reconstruir:
docker-compose up --build
```

## Cómo ejecutar MANUALMENTE con Maven / Jar 

1. **Requisitos**
   
    - Java 17 instalado y `JAVA_HOME` apuntando alJDK.
    - Maven 3.x (el proyecto incluye `mvnw` si notienes Maven globalmente).
    - Crear un archivo `.env` apartir de `.env.example`
    - Puerto `8080` libre en tu máquina (o ajusta `APP_PORT` en `.env`)


## Comandos Extra

Instalar dependecias
   
```shell
mvn clean install
# o, si quieres omitir tests:
mvn clean install -DskipTests
```

Inciar o Ejecutar la API
  
```shell
mvn spring-boot:run
# O usando el jar generado:
java -jar target/todo_list-0.0.1-SNAPSHOT.jar
```

Ejecutar todas las pruebas

```shell
mvn test
```

Genera un sitio web estático para el proyecto, que incluye documentación sobre dependencias, cobertura de pruebas, informes de errores, etc. El sitio se genera en el directorio target/site.

```shell
mvn site
```

Genera un reporte de la pruebas, después puede abrir el archivo **target/site/jacoco/index.html**

**Tener la base de datos PostgreSQL corriendo para Mockito**

```shell
mvn clean test
```

Muestra qué contenedores están activos y su estado

```shell
docker compose ps
```

Detiene los contenedores y elimina los recursos (redes, contenedores).

```shell
docker compose down
```

Elimina  todo los recursos (redes, contenedores / huerfanos, imágenes, volúmenes).

```shell
docker compose down -v --rmi all --remove-orphans
```

# Vista Previas

![preview_01.png](/screenshots/preview_01.png)

![preview_02.png](/screenshots/preview_02.png)

![preview_03.png](/screenshots/preview_03.png)

![preview_04.png](/screenshots/preview_04.png)

![preview_05.png](/screenshots/preview_05.png)
