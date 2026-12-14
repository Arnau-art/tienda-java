# CHANGELOG

Todos los cambios importantes de la migración Symfony → Spring Boot.

## [1.0.0] — Migración completa

### Añadido
- Proyecto Spring Boot 3.4 (Java 17+) con Maven: Web, Thymeleaf, Data JPA,
  Security, Validation.
- Entidades JPA `Product`, `Team`, `User` mapeando las tablas MySQL originales
  (roles según guardados como JSON compatible con Doctrine).
- Repositorios Spring Data JPA; consulta parametrizada `findByIdIn` para el carrito.
- `CartService` con `@SessionScope` replicando la lógica original (`_cart`).
- Controladores: `PageController`, `CartController` (vista + REST JSON),
  `ApiController`, `AuthController` (login/register), `AdminController`,
  `AdminProductController` y `AdminTeamController` (CRUD con subida de imágenes).
- Seguridad: form login/logout, CSRF, `/admin/**` con `ROLE_ADMIN`, registro con
  BCrypt y validación; compatibilidad con hashes `$2y$` de Symfony.
- Rediseño visual completo: CSS propio con **tema oscuro/claro** (variables CSS,
  persistencia en localStorage, aplicado pre-pintado), responsive, modales,
  toasts, microanimaciones, iconos SVG inline. Sin Bootstrap ni jQuery.
- API REST del carrito con el mismo contrato JSON que el proyecto PHP.
- Gestión centralizada de excepciones y página de error.
- 20 tests automatizados (JUnit 5, Mockito, MockMvc).
- Documentación: `README.md`, `MIGRATION_ANALYSIS.md`, `MIGRATION_STATUS.md`,
  `database/schema.sql`.

### Cambiado
- Base de datos: misma MySQL `tienda` (usuario `root`, contraseña `sa` por defecto,
  igual que el `.env` original); conexión externalizada a variables de entorno.
- Imágenes de administración: se guardan en `uploads/img` (configurable con
  `TIENDA_UPLOAD_DIR`) y se sirven en `/uploads/img/**`; las originales permanecen
  en `/img`.
- Imágenes estáticas originales copiadas a `src/main/resources/static/img`.

### Seguridad
- Eliminada la inyección SQL de `getFromCart()` (concatenación de ids).
- Activada la protección de `/admin` (estaba comentada en `security.yaml`).
- CSRF activo también en las peticiones AJAX del carrito.

### Eliminado
- Dependencia de Bootstrap 5, jQuery, owlCarousel y easing.js.
- Enlaces muertos de la plantilla: todos los botones apuntan a rutas reales o
  muestran un aviso honesto (caso del checkout, inexistente en el original).
