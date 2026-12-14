# MIGRATION_STATUS.md — Estado de la migración

**Estado: ✅ COMPLETADA** (todas las fases implementadas y verificadas)

## Funcionalidades migradas

- [x] Todas las rutas públicas (`/`, `/about`, `/service`, `/product`, `/price`,
      `/team`, `/testimonial`, `/blog`, `/blog/detail`, `/contact`)
- [x] Home y catálogo con productos desde MySQL
- [x] Página de equipo con datos desde MySQL (equivalente al `teamTemplate` de Twig)
- [x] Carrito de sesión completo: vista, add (POST), update (PATCH), delete (DELETE)
      con el mismo contrato JSON que el original
- [x] Modal de ficha de producto vía `GET /api/productos/{id}`
- [x] Login/logout con Spring Security y redirecciones equivalentes
- [x] Registro con validación (email único, contraseña mín. 6, confirmación)
- [x] Panel admin: dashboard con estadísticas + CRUD completo de Product y Team con
      subida de imágenes
- [x] Compatibilidad de hashes bcrypt `$2y$` (usuarios Symfony existentes)

## Funcionalidades pendientes

- Ninguna funcionalidad original quedó sin migrar.
- La pasarela de pago ("Checkout") tampoco existía en el original; el botón informa
  de ello en lugar de ser un enlace muerto.

## Componentes modificados respecto al original

- Consulta del carrito: de concatenación SQL a `findByIdIn` parametrizada.
- Protección `/admin`: regla comentada en Symfony → `hasRole("ADMIN")` activa.
- Diseño completo: Bootstrap/jQuery/owlCarousel → CSS/JS propio, responsive, con
  tema oscuro/claro y microanimaciones.
- Imágenes de administración: `public/img` → `uploads/img` configurable.

## Mejoras realizadas

1. Seguridad: inyección SQL eliminada, CSRF en todas las peticiones, panel admin
   protegido, contraseñas siempre con hash.
2. Calidad: gestión centralizada de excepciones, logging, validación Bean Validation.
3. Rendimiento: `open-in-view: false`, una sola consulta para el carrito.
4. UX: tema oscuro/claro persistente, modales, toasts, diseño responsive completo,
   sin enlaces muertos (todos los botones hacen algo real o informan honestamente).
5. Tests: 20 pruebas automatizadas (JUnit 5 + Mockito + MockMvc).

## Pruebas ejecutadas

```
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0  →  BUILD SUCCESS
```

- `CartServiceTest` (6) — lógica del carrito (add/update/delete/reglas)
- `UserServiceTest` (4) — hash BCrypt, carga de usuario, roles, email único
- `CartControllerTest` (5) — API REST del carrito (201/404/JSON)
- `ApiControllerTest` (2) — API de productos (200/404 con "[]")
- `SecurityRulesTest` (3) — /admin exige autenticación y rol ADMIN

Verificación adicional: compilación completa con `mvn test` y `mvn package`.

## Problemas encontrados y solucionados

| Problema | Solución |
|---|---|
| Hash Symfony `$2y$` vs Spring `$2a$` | BCrypt de Spring Security acepta `$2y$/$2b$/$2a$` — compatibilidad nativa |
| Columna `roles` JSON de Doctrine | Se conserva como `String` JSON y se parsea en la entidad — sin migración de datos |
| `team.photo` es NOT NULL | Validación específica en el alta de miembros |
| CSRF en llamadas fetch | Meta tag `_csrf` + cabecera `X-CSRF-TOKEN` |

## Limitaciones

- La base de datos debe existir previamente (script `database/schema.sql` incluido);
  la aplicación valida el esquema pero no lo crea (`ddl-auto: validate`).
- El checkout/pago no se implementa porque no existía en el original.

## Decisiones arquitectónicas

Ver `MIGRATION_ANALYSIS.md` §5. Resumen: se conserva MySQL, BCrypt, rutas y contrato
JSON; se elimina código vulnerable; se sustituye la plantilla Bootstrap por diseño
propio con doble tema.
