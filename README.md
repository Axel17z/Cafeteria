# Cafetería · Proyecto Final de Aplicaciones Web

Aplicación web con **dos caras sobre el mismo backend y la misma base de datos**:

- **Panel de administración** (enfoque clásico: Servlets, JSP, JSTL, filtros de sesión y rol): categorías, productos con imagen y pedidos.
- **Portal público** (enfoque moderno: HTML, CSS y JavaScript puros): menú con búsqueda sin recargar, carrito, registro, inicio de sesión, pedidos y perfil. Consume la API REST propia con `fetch` y se protege con JWT.

**Equipo:** Axel Orlando Hernández Félix

## Tecnologías

Java 17 · Jakarta EE 10 (Servlets 6, JSP, JSTL) · Apache Tomcat 10.1 · Maven · MySQL 8 · Gson · HTML5, CSS3 y JavaScript sin frameworks.

## Requisitos previos

- JDK 17 o superior
- Maven 3.9 o superior
- MySQL 8 (o MariaDB 10.5+)
- Apache Tomcat 10.1

## Instalación y ejecución

1. **Clonar el repositorio**
   ```bash
   git clone <url-del-repositorio>
   cd Cafeteria
   ```
2. **Crear la base de datos y los datos de prueba** (¡el script borra la base `cafeteria` si ya existe!):
   ```bash
   mysql -u root -p < db/schema.sql
   ```
   También puedes abrir `db/schema.sql` en MySQL Workbench y ejecutarlo.
3. **Configurar credenciales.** Copia la plantilla `db.properties.example` (en la raíz del proyecto) a `src/main/resources/db.properties` y edítala:
   ```bash
   cp db.properties.example src/main/resources/db.properties
   ```
   Cambia `db.user`, `db.password` y pon un `jwt.secret` largo y aleatorio (`openssl rand -base64 48`).
   `db.properties` está en `.gitignore`: nunca se sube al repositorio.
   Alternativa: define las variables de entorno `DB_URL`, `DB_USER`, `DB_PASSWORD` y `JWT_SECRET`, que tienen prioridad sobre el archivo.
4. **Compilar**
   ```bash
   mvn clean package
   ```
   Genera `target/cafeteria.war`.
5. **Desplegar en Tomcat.** Copia el WAR como `ROOT.war` para que la aplicación quede en la raíz (`http://localhost:8080/`):
   ```bash
   rm -rf $TOMCAT/webapps/ROOT
   cp target/cafeteria.war $TOMCAT/webapps/ROOT.war
   $TOMCAT/bin/startup.sh        # en Windows: startup.bat
   ```
   Si lo copias como `cafeteria.war`, las URL llevarán el prefijo `/cafeteria`.
6. **Imágenes subidas.** Se guardan fuera del WAR en `~/aroma-uploads` (cámbialo con `-Daroma.upload.dir=/ruta`). Si el directorio no existe, se crea solo.

## Direcciones

| Cara | URL |
|------|-----|
| Portal público | http://localhost:8080/portal/index.html |
| Registro | http://localhost:8080/portal/registro.html |
| Perfil del cliente (PUT) | http://localhost:8080/portal/perfil.html |
| Panel de administración | http://localhost:8080/login |

## Usuarios de prueba

| Rol | Correo | Contraseña |
|-----|--------|-----------|
| ADMIN | admin@cafeteria.mx | admin123 |
| CLIENTE | cliente@cafeteria.mx | cliente123 |

Los productos de prueba no traen imagen: súbela desde **Panel → Productos → Editar**.

## API REST

Base: `/api` (con `ROOT.war`). Cuerpos y respuestas en JSON. Los endpoints marcados con 🔒 exigen el header `Authorization: Bearer <token>`.

| Método | Ruta | Descripción | Códigos |
|--------|------|-------------|---------|
| POST | `/auth/registro` | Crea una cuenta de cliente | 201, 400, 500 |
| POST | `/auth/login` | Valida credenciales y emite el JWT | 200, 400, 401, 500 |
| GET | `/categorias` | Lista de categorías | 200, 500 |
| GET | `/productos?q=&categoria=` | Productos disponibles, con filtros | 200, 400, 500 |
| GET | `/productos/{id}` | Detalle de un producto | 200, 404, 500 |
| GET 🔒 | `/perfil` | Datos del usuario del token | 200, 401, 404, 500 |
| PUT 🔒 | `/perfil` | Actualiza los datos del perfil | 200, 400, 401, 404, 500 |
| GET 🔒 | `/pedidos` | Pedidos del usuario | 200, 401, 500 |
| GET 🔒 | `/pedidos/{id}` | Pedido con sus renglones (uno a muchos) | 200, 401, 403, 404, 500 |
| POST 🔒 | `/pedidos` | Crea un pedido `{ "items": [{ "idProducto": 1, "cantidad": 2 }] }` | 201, 400, 401, 500 |
| DELETE 🔒 | `/pedidos/{id}` | Cancela un pedido propio y pendiente (pasa a `CANCELADO`) | 200, 400, 401, 403, 404, 500 |

## Estructura

```
db/schema.sql                       Script de la base de datos con datos de prueba
src/main/java/mx/cafeteria/
  model/        JavaBeans compartidos
  dao/          Acceso a datos (JDBC)
  controller/   Servlets del panel (*AdminServlet) y de la API (Api*Servlet)
  filter/       AuthFilter y RolFilter (panel), JwtFilter (API)
  util/         ConexionBD, Jwt, Api, Archivos, Validar, Flash
db.properties.example                      Plantilla de configuración (se copia a src/main/resources/db.properties)
src/main/webapp/
  WEB-INF/views/   JSP + JSTL del panel y páginas de error (403, 404, 500)
  portal/          HTML, CSS y JS del portal público
  css/             Estilos del panel
```

## Seguridad

- Contraseñas almacenadas con `MD5()` en MySQL, nunca en texto plano.
- Consultas con `PreparedStatement` (sin concatenar datos del usuario).
- Panel protegido por `AuthFilter` (sesión) y `RolFilter` (rol ADMIN); API privada protegida por `JwtFilter` (HS256).
- Credenciales y clave del JWT fuera del repositorio.
