# MIGRATION_ANALYSIS.md — Análisis del proyecto Symfony original

## 1. Estructura del proyecto original (`symfony-tienda`)

Symfony 6.4 (PHP ≥ 8.1) con Twig, Doctrine ORM, EasyAdmin 4 y SecurityBundle.

```
config/               Configuración (security.yaml, doctrine.yaml, twig.yaml…)
migrations/           4 migraciones: team, team.photo, product, user
public/               CSS/JS Bootstrap, imágenes (plantilla "Pet Shop")
src/Controller/       PageController, CartController, ApiController,
                      SecurityController, RegistrationController,
                      Admin/{Dashboard,ProductCrud,TeamCrud}Controller (EasyAdmin)
src/Entity/           Product (name, photo, price), Team (name, designation, photo),
                      User (email, roles JSON, password)
src/Service/          CartService (sesión, clave _cart), ProductsService, TeamService
src/Repository/       ProductRepository (con getFromCart), TeamRepository, UserRepository
templates/            Twig: base, partials (_navigation, _productTemplate, _team),
                      page/*, product/*, cart/*, blog/*, security/login,
                      registration/register
```

## 2. Funcionalidades identificadas

- **Páginas públicas**: `/` (home con productos), `/about`, `/service`, `/product`,
  `/price`, `/team` (equipo desde BD), `/testimonial`, `/blog`, `/blog/detail`, `/contact`.
- **Carrito en sesión** (`_cart` = mapa id → cantidad):
  - `GET /cart` — página del carrito con items y total.
  - `POST /cart/add` (form param `id`) → 201 con JSON del item + `totalItems`.
  - `PATCH /cart/update` (JSON id, quantity) → item actualizado.
  - `DELETE /cart/delete` (JSON id) → `{totalCart, totalItems}`.
  - Regla de negocio: `add` solo añade si el producto no está; `update` solo actúa
    sobre productos ya presentes; `quantity <= 0` elimina.
- **API**: `GET /api/productos/{id}` → JSON `{id,name,photo,price}` o 404 con `"[]"`.
- **Seguridad**: login/logout con formulario (`/login`, `/logout`), registro
  (`/register`) con email + contraseña (mín. 6), hasher `auto` (bcrypt), provider por
  email. EasyAdmin en `/admin` con CRUD de Product y Team (subida de imágenes a
  `public/img`).

## 3. Problemas detectados

| # | Problema | Gravedad |
|---|---|---|
| 1 | `ProductRepository::getFromCart()` concatena ids en DQL (`p.id in ($ids)`) → inyección SQL | 🔴 Alta |
| 2 | `access_control` de `/admin` comentado → el panel admin no estaba protegido | 🔴 Alta |
| 3 | `security.yaml` sin restricciones: cualquiera podía gestionar productos | 🔴 Alta |
| 4 | Plantilla Bootstrap genérica con enlaces muertos ("Shop Now", "Read More" a `href=""`) | 🟡 Media |
| 5 | `ProductsService::toCartItem()` referencia `$this->cart` inyectado (DI roto) | 🟡 Media |
| 6 | Sin paginación ni índices de consulta más allá del UNIQUE de email | 🟢 Baja |
| 7 | Sin tests (PHPUnit no usado) | 🟡 Media |
| 8 | jQuery + Bootstrap + owlCarousel + easing para funciones que se pueden hacer con JS/CSS moderno | 🟢 Baja |

## 4. Plan de migración (aplicado)

| Componente PHP/Twig | Destino Java/Spring |
|---|---|
| Symfony controllers | `@Controller` Spring MVC (mismas rutas y nombres de ruta) |
| EasyAdmin CRUD | Controladores propios `/admin/*` con vistas y subida de archivos |
| Twig (`base`, `partials`, `page/*`) | Thymeleaf con layout flexible (`fragments/layout.html`) |
| CartService (sesión `_cart`) | `CartService` con `@SessionScope`, misma lógica y contrato JSON |
| ProductRepository::getFromCart | `findByIdIn(List<Long>)` parametrizado |
| security.yaml (form_login) | `SecurityFilterChain` con formLogin/logout + CSRF |
| RegistrationFormType | `RegisterForm` record con Bean Validation |
| security.yaml providers.entity | `UserService implements UserDetailsService` |
| `.env` (`DATABASE_URL`) | `application.yml` + variables de entorno |
| Bootstrap + jQuery + owlCarousel | CSS propio con variables de tema oscuro/claro + JS vanilla |
| public/img | `src/main/resources/static/img` (imágenes originales) + `uploads/img` (subidas) |

## 5. Decisiones arquitectónicas

1. **MySQL se conserva** (misma base de datos `tienda`, mismas tablas y datos).
2. **BCrypt en ambos lados**: los hashes `$2y$` de Symfony son válidos en Spring
   Security → las cuentas existentes no se ven afectadas.
3. **`/admin` protegido con ROLE_ADMIN**: la regla existía comentada; se activa porque
   el CRUD es funcional y debe estar protegido.
4. **Subidas fuera del classpath** (`uploads/img`) servidas por un resource handler:
   evita reempaquetar y permite despliegues limpios; las imágenes originales siguen
   en `/img` estático.
5. **Sin DTOs de más**: solo `CartItem`/`CartUpdateRequest`, que fijan el contrato
   JSON original. Las entidades JPA actúan como modelo de dominio.
