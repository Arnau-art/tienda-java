# 🚀 Tienda — Migración de Symfony (PHP/Twig) a Spring Boot (Java/Thymeleaf)

Aplicación de tienda online migrada completamente desde el proyecto Symfony original
(`symfony-tienda`) a una arquitectura moderna **Java + Spring Boot + Thymeleaf**, con
rediseño visual futurista premium, **modo oscuro/claro**, seguridad completa y tests
automatizados.

---

## 1. Información general

### Descripción

Tienda online tipo *pet shop* con catálogo de productos, carrito de la compra en sesión,
API REST de productos, autenticación de usuarios (registro/login) y panel de
administración con CRUD de productos y miembros del equipo.

### Objetivo de la migración

- Sustituir PHP/Symfony/Twig/Doctrine por una pila Java empresarial mantenible.
- Conservar **todas** las funcionalidades y la base de datos original (MySQL).
- Eliminar deuda técnica: la consulta del carrito concatenaba ids en SQL (inyección),
  no había protección real de `/admin`, y el diseño dependía de una plantilla Bootstrap
  genérica con enlaces rotos.
- Rediseñar la interfaz con estética de plataforma tecnológica premium y modo oscuro/claro.

### Tecnologías utilizadas

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17+ (recomendado Java 21 LTS) |
| Framework | Spring Boot 3.4 (Spring MVC) |
| Plantillas | Thymeleaf + Thymeleaf Spring Security |
| Persistencia | Spring Data JPA / Hibernate |
| Seguridad | Spring Security (BCrypt, CSRF, control de acceso por roles) |
| Validación | Jakarta Bean Validation |
| Base de datos | MySQL 5.7+ (la misma del proyecto original) |
| Build | Maven |
| Tests | JUnit 5, Mockito, MockMvc, Spring Security Test |
| Frontend | CSS propio con variables de tema (sin Bootstrap), JavaScript vanilla |

---

## 2. Comparativa tecnológica (resumen objetivo)

1. **PHP frente a Java**: PHP arranca rápido y despliega fácil en hosting compartido;
   Java ofrece tipado estático, ecosistema de herramientas maduro (IDEs, profilers) y
   mejor comportamiento en aplicaciones de larga vida. Para este proyecto, cualquiera
   de las dos es viable — la migración busca mantenibilidad, no velocidad bruta.
2. **Symfony frente a Spring Boot**: ambos son contenedores DI con módulos
   intercambiables. Symfony es más ágil de configurar; Spring Boot estandariza la
   configuración por convención (`application.yml`, auto-configuración).
3. **Twig frente a Thymeleaf**: motores de plantillas casi equivalentes. Twig es más
   conciso; Thymeleaf es XML-valid y se integra con el ecosistema Spring (seguridad,
   formularios, mensajes).
4. **Doctrine frente a Hibernate**: Doctrine se inspira en Hibernate; los conceptos
   (entidades, repositorios, DQL/JPQL) son los mismos.
5. **Composer frente a Maven**: Composer resuelve dependencias por versión semántica con
   `composer.json`; Maven añade un ciclo de vida de build estandarizado (compilar,
   test, empaquetar) y repositorio central de artefactos.
6. **Arquitectura**: el controlador → servicio → repositorio del original se conserva;
   se añade gestión centralizada de excepciones y configuración por perfiles.
7. **Rendimiento**: Spring MVC + Hibernate pueden superar a PHP-FPM en concurrencia
   alta gracias al pool de hilos; para el tráfico de una tienda pequeña la diferencia
   es despreciable.
8. **Seguridad**: Symfony Security y Spring Security cubren lo mismo (hashing, CSRF,
   firewalls/filtros). Spring Security aquí añade protección real a `/admin` (en el
   original la regla estaba comentada) y corrige la consulta SQL vulnerable del carrito.
9. **Escalabilidad**: ambas escalan horizontalmente; Java suele dar más margen de
   optimización (caché, async, microservicios), al precio de más complejidad.
10. **Ventajas e inconvenientes**: PHP = menor coste de entrada; Java = mayor coste
    inicial, mejor robustez a largo plazo. No hay un ganador universal: depende del
    equipo y del contexto.

---

## 3. Documentación técnica

### Arquitectura

```
src/main/java/com/tienda/
├── config/        SecurityConfig (seguridad), WebConfig (recursos subidos),
│                  GlobalModelAttributes (contador del carrito en todas las vistas)
├── controller/    PageController, CartController, ApiController, AuthController
├── controller/admin  (en el paquete controller: AdminController, AdminProductController,
│                      AdminTeamController) — CRUD del panel de administración
├── entity/        Product, Team, User (mapean las tablas originales)
├── repository/    ProductRepository, TeamRepository, UserRepository (Spring Data JPA)
├── service/       ProductService, TeamService, CartService (sesión), UserService
├── dto/           CartItem, CartUpdateRequest (contratos JSON del carrito)
├── exception/     GlobalExceptionHandler (errores centralizados)
└── util/          TiendaUtil (resolución de URLs de imagen en plantillas)
```

### Rutas

| Ruta | Descripción | Acceso |
|---|---|---|
| `/` | Home con productos | Público |
| `/about`, `/service`, `/price`, `/testimonial`, `/contact`, `/blog`, `/blog/detail` | Páginas estáticas | Público |
| `/team` | Equipo (desde la base de datos) | Público |
| `/product` | Catálogo con modales y añadir al carrito | Público |
| `/cart` | Carrito (sesión HTTP) | Público |
| `/cart/add` `POST`, `/cart/update` `PATCH`, `/cart/delete` `DELETE` | API del carrito (JSON) | Público (con CSRF) |
| `/api/productos/{id}` | Detalle de producto en JSON | Público |
| `/login`, `/logout`, `/register` | Autenticación | Público |
| `/admin`, `/admin/products`, `/admin/team` + CRUD | Panel de administración | **ROLE_ADMIN** |

### Base de datos y relaciones

Tres tablas (sin relaciones entre sí, igual que el original): `product(id, name,
photo, price)`, `team(id, name, designation, photo)`, `user(id, email, roles,
password)` con índice único en `email`. Script completo en
[`database/schema.sql`](database/schema.sql). El modo `ddl-auto: validate` garantiza
que el esquema JPA coincide con el existente **sin tocar los datos**.

### Autenticación y seguridad

- Formulario de login propio (`/login`) con gestión de errores y cierre de sesión
  (`/logout`), igual que el firewall original de Symfony.
- Registro con validación (email válido y único, contraseña mínimo 6 caracteres,
  confirmación) y hash **BCrypt**.
- **Compatibilidad**: los usuarios existentes de Symfony (hashes `$2y$`) siguen
  pudiendo iniciar sesión — Spring Security acepta los prefijos `$2a$`, `$2b$` y `$2y$`.
- CSRF activo en formularios y en las llamadas `fetch` (token por meta tag + cabecera
  `X-CSRF-TOKEN`).
- `/admin/**` requiere rol `ADMIN` (regla que en el `security.yaml` original estaba
  comentada y se ha activado).
- La consulta vulnerable del carrito (`WHERE p.id IN ($ids)` concatenado) se ha
  sustituido por una consulta parametrizada `findByIdIn`.

### Rendimiento

- Consulta parametrizada única para el carrito (era N consultas/concatenación SQL).
- `open-in-view: false` para evitar consultas implícitas en la vista.
- Listados ordenados por clave primaria; sin paginación porque el volumen es pequeño.
- CSS/JS propios sin frameworks pesados; fuentes con `preconnect`.

---

## 4. Instalación y puesta en marcha

### Requisitos

| Software | Versión | Descarga |
|---|---|---|
| JDK | 17 o 21 LTS | https://adoptium.net (o `java -version` para comprobar) |
| Maven | 3.9+ | https://maven.apache.org/download.cgi |
| MySQL | 5.7+ (tienes la 5.7 en `127.0.0.1:3306`) | — |

> La conexión por defecto es la del `.env` original: base de datos `tienda`,
> usuario `root`, contraseña **`sa`**.

### Paso 1 — Crear la base de datos y el usuario admin

Ejecuta el script incluido (desde la terminal, con MySQL accesible):

```bash
mysql -u root -psa < database/schema.sql
```

Esto crea la base de datos `tienda` con las tres tablas y un usuario administrador
de ejemplo: **admin@tienda.com / admin123**.

### Paso 2 — Abrir el proyecto en Antigravity

1. Abre **Antigravity** y selecciona `File → Open Folder…` (o `Open` en la pantalla de
   bienvenida) y elige la carpeta `proyecto-java`.
2. Antigravity detecta automáticamente el `pom.xml` como proyecto Maven e indexa las
   dependencias. Si te lo propone, acepta **"Import as Maven project"** / confía en el
   workspace cuando pregunte por el JDK.
3. Verifica en `Settings → Build, Execution, Deployment → Build Tools → Maven` que el
   **JDK del proyecto** apunta a tu JDK 17/21. Si no lo detecta, añade el JDK manualmente.

### Paso 3 — Arrancar la aplicación

**Opción A — Desde la terminal integrada de Antigravity (recomendado):**

```bash
./mvnw spring-boot:run        # si tu Maven Wrapper está disponible
mvn spring-boot:run           # con Maven instalado en el PATH
```

**Opción B — Desde el panel de Maven de Antigravity:**

Abre la pestaña **Maven** (lateral), despliega `tienda → Plugins → spring-boot` y haz
doble clic en **`spring-boot:run`**.

**Opción C — Con el JAR ya compilado:**

```bash
java -jar target/tienda-1.0.0.jar
```

### Paso 4 — Abrir la tienda

- Tienda: **http://localhost:8080**
- Panel admin: **http://localhost:8080/admin** (admin@tienda.com / admin123)

### Paso 5 — Ejecutar los tests

```bash
mvn test
```

20 tests: lógica del carrito, registro con hash BCrypt, API REST del carrito, API de
productos y reglas de seguridad del panel admin.

### Configuración (variables de entorno)

Todo es opcional; los valores por defecto replican el `.env` original:

| Variable | Por defecto | Descripción |
|---|---|---|
| `TIENDA_DB_URL` | `jdbc:mysql://127.0.0.1:3306/tienda?...` | URL JDBC |
| `TIENDA_DB_USER` | `root` | Usuario de MySQL |
| `TIENDA_DB_PASSWORD` | `sa` | Contraseña de MySQL |
| `TIENDA_UPLOAD_DIR` | `uploads/img` | Dónde se guardan las imágenes subidas desde el admin |

Ejemplo en Antigravity: `Run → Edit Configurations → Environment variables`.

---

## 5. Tema oscuro / claro

- El selector **☀/🌙** está en la barra de navegación (derecha).
- El tema elegido se guarda en `localStorage` y se aplica antes del primer pintado, así
  que **no hay parpadeo** al cambiar de página.
- Por defecto arranca en **modo oscuro**; el tema claro redefine las mismas variables
  CSS (`--bg`, `--surface`, `--text`, …) en `:root[data-theme='light']`.
- Todo el panel de administración también respeta el tema.

---

## 6. Documentación adicional

- [`MIGRATION_ANALYSIS.md`](MIGRATION_ANALYSIS.md) — análisis del proyecto Symfony original y plan de migración.
- [`MIGRATION_STATUS.md`](MIGRATION_STATUS.md) — estado de la migración, decisiones y pruebas.
- [`CHANGELOG.md`](CHANGELOG.md) — registro de cambios importantes.
- [`database/schema.sql`](database/schema.sql) — esquema MySQL y usuario admin.
