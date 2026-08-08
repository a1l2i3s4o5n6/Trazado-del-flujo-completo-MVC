# GA — Práctica en clase: Trazado del flujo completo de una petición MVC

**UTEQ – Ing. de Software – Aplicaciones Web | Unidad IV | Formativa | Individual | Presencial | 90 minutos**

**Asignatura:** Aplicaciones Web – Ingeniería de Software – UTEQ 2025-2026
**Entregable:** Ninguno – documentar en cuaderno o editor de texto durante la clase
**Herramientas:** IntelliJ IDEA (CE o Ultimate), proyecto Spring Boot 3 del PFC, Postman

Flujo general:
`solicitud HTTP → DispatcherServlet → HandlerMapping → Filtros de Spring Security → @RestController → @Service → JpaRepository → PostgreSQL → Serialización JSON → Respuesta`

---

## Directrices

1. El docente instala un proyecto Spring Boot 3 en el proyector y muestra el flujo completo de una petición HTTP desde el cliente Angular hasta la respuesta JSON.
2. Agrega un punto de ruptura en el controlador (@RestController) y en la capa de servicio usando el depurador de IntelliJ IDEA para visualizar el flujo en tiempo real: solicitud HTTP → DispatcherServlet → HandlerMapping → filtros de Spring Security → @RestController → @Service → JpaRepository → PostgreSQL → serialización JSON → respuesta.
3. Los estudiantes siguen el flujo en sus propios proyectos del PFC, identificando las clases Java reales donde ocurre cada paso: el filtro JWT (JwtAuthFilter), el controlador, el servicio, el repositorio y la entidad.
4. Cada estudiante documenta en su cuaderno o editor de texto el nombre del archivo Java y el método donde se ejecuta cada paso del flujo en su propio PFC. No se entrega informe.

---

## Tabla de trazado — PFC: demo-backend

Completar con el nombre exacto de la clase Java y el método real del propio PFC (no copiar nombres genéricos).

| # | Componente | Clase Java (nombre exacto) | Método (nombre exacto) | Paquete |
|---|---|---|---|---|
| 1 | Cliente (no es Java) | `static/index.html` (`fetch`) o Postman | `GET /api/v1/productos` con `Authorization: Bearer [token]` | `src/main/resources/static` |
| 2 | Tomcat embebido (automático, no editable) | Gestionado por Spring Boot | — | Spring interno |
| 3 | DispatcherServlet | `DispatcherServlet` | `doDispatch()` | Spring interno |
| 4 | Filtro JWT | `JwtAuthFilter` | `doFilterInternal()` | `ec.edu.uteq.demo.security` |
| 5 | HandlerMapping | `RequestMappingHandlerMapping` | `getHandler()` | Spring interno |
| 6 | Controlador | `ProductoController` | `listarTodos()` | `ec.edu.uteq.demo.producto` |
| 7 | Servicio | `ProductoService` | `listarTodos()` | `ec.edu.uteq.demo.producto` |
| 8 | Repositorio | `ProductoRepository` → `SimpleJpaRepository` | `findAll()` | `ec.edu.uteq.demo.producto` |
| 8a | Entidad JPA (Modelo) | `Producto` (`@Entity`, tabla `productos`) | una instancia por fila del `ResultSet` | `ec.edu.uteq.demo.producto` |
| 9 | Serialización JSON | `MappingJackson2HttpMessageConverter` | `write()` | Spring interno |

---

## Preguntas de análisis

Responder en el cuaderno o editor de texto.

1. En el panel Frames del depurador, cuando la ejecución está dentro del `JwtAuthFilter`, aparecen clases de Spring y Tomcat encima de la suya. ¿Qué representa esa pila de llamadas? ¿En qué orden se ejecutaron esas clases?

**Respuesta:** la pila (Frames) representa el camino de ejecución desde el contenedor hasta el filtro: hilo de Tomcat → `StandardWrapperValve` (valve del contenedor) → `ApplicationFilterChain` (cadena de filtros) → `JwtAuthFilter.doFilterInternal()` (`JwtAuthFilter.java:31`). Confirma que el filtro NO es el punto de entrada: Tomcat y Spring Security ya ejecutaron código antes.

2. Cuando el depurador entra en el servicio, encima del método del servicio aparecen clases como `TransactionInterceptor` y `CglibAopProxy`. ¿Qué está haciendo Spring en ese momento? ¿Por qué es importante que esas clases se ejecuten antes del método del servicio?

**Respuesta:** son proxies de Spring AOP. Al llamar un método `@Transactional`, Spring intercepta la invocación, abre la transacción de BD **antes** del método y la confirma o revierte **al terminar**. En el proyecto el método es `ProductoService.listarTodos()` (`ProductoService.java:17`). Es importante porque garantiza que toda la lógica del servicio corra dentro de una transacción consistente: si algo falla, se revierte todo.

3. Al entrar en el repositorio, el depurador muestra la clase `SimpleJpaRepository` que nunca fue escrita por el equipo. ¿Cómo existe esa clase en tiempo de ejecución si no está en el código fuente del PFC? ¿Qué mecanismo de Spring la genera?

**Respuesta:** Spring Data JPA, al arrancar, detecta las interfaces que extienden `JpaRepository` (como `ProductoRepository`, `ProductoRepository.java:5`) y genera la implementación en tiempo de ejecución mediante un proxy dinámico (`RepositoryFactorySupport` / `ProxyFactory`). `SimpleJpaRepository` es la implementación base del framework que provee `findAll()`, `save()`, etc.

4. Si se envía la solicitud GET sin el encabezado `Authorization: Bearer [token]`, ¿qué paso del flujo detiene la solicitud y qué código HTTP devuelve? ¿En qué clase Java del proyecto ocurre esa decisión?

**Respuesta:** la solicitud pasa por `JwtAuthFilter` sin encabezado, por lo que no se establece autenticación. El bloqueo ocurre **después**, en la regla `.anyRequest().authenticated()` de `SecurityConfig` (`SecurityConfig.java:36`, filtro `AuthorizationFilter` de Spring Security), que devuelve **HTTP 403** (`Http403ForbiddenEntryPoint`). Verificado en la demo: GET sin token → 403.

5. Observando el SQL que Hibernate genera en la consola para el endpoint GET de listado: ¿Hibernate genera un SELECT con todos los campos de la tabla o solo los que el DTO necesita? ¿Qué implicaciones de rendimiento tiene esto cuando la tabla tiene 50 columnas?

**Respuesta:** genera un SELECT con **todas** las columnas: `select p1_0.id, p1_0.categoria, p1_0.nombre, p1_0.precio, p1_0.stock from productos p1_0`, porque `findAll()` consulta la entidad completa (en `demo-backend` ni siquiera hay DTO, el JSON viaja con la entidad `Producto`). Con una tabla de 50 columnas implica más datos transferidos de PostgreSQL a la app, mayor uso de memoria y más latencia. Se recomiendan proyecciones DTO (`select new` en JPQL o interfaces proyectadas) para traer solo los campos necesarios.
