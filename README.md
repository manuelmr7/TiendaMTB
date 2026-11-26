<div align="center">

# 🚵 TiendaMTB

**Tienda online de componentes y equipamiento de ciclismo de montaña**, construida con **Java 21 y Jakarta EE** siguiendo el patrón **MVC (modelo 2)**, con control de acceso por roles, panel de administración y seguridad web aplicada.

<p>
  <a href="#-funcionalidades">Funcionalidades</a> •
  <a href="#-arquitectura">Arquitectura</a> •
  <a href="#-seguridad">Seguridad</a> •
  <a href="#-modelo-de-datos">Modelo de datos</a> •
  <a href="#-rutas">Rutas</a> •
  <a href="#-puesta-en-marcha">Puesta en marcha</a> •
  <a href="#-limitaciones-conocidas">Limitaciones</a> •
  <a href="#-roadmap">Roadmap</a>
</p>

![Java 21](https://img.shields.io/badge/Java-21-0F172A?style=for-the-badge&logo=openjdk&logoColor=38BDF8)
![Jakarta EE](https://img.shields.io/badge/Jakarta_EE-Servlets_%26_JSP-0F172A?style=for-the-badge&logo=eclipseide&logoColor=F97316)
![JPA](https://img.shields.io/badge/JPA-EclipseLink-0F172A?style=for-the-badge)
![GlassFish 8](https://img.shields.io/badge/GlassFish-8-0F172A?style=for-the-badge)
![Derby](https://img.shields.io/badge/Apache_Derby-BD-0F172A?style=for-the-badge)
![Bootstrap 5](https://img.shields.io/badge/Bootstrap-5.3-0F172A?style=for-the-badge&logo=bootstrap&logoColor=A855F7)
![HTTPS](https://img.shields.io/badge/HTTPS-obligatorio-0F172A?style=for-the-badge&logo=letsencrypt&logoColor=10B981)

</div>

---

## ✨ Funcionalidades

| 🛍️ Cliente | 🔐 Cuentas | 🛠️ Administración |
| :--- | :--- | :--- |
| Catálogo en tarjetas con imagen, precio y categoría. | Registro con validación en navegador **y** en servidor. | Panel `/admin` con pestañas de **Usuarios** y **Productos**. |
| Ficha de detalle de cada producto. | Comprobación **en vivo** de email duplicado con **Fetch**. | **CRUD completo** de productos con subida de imagen. |
| Interfaz responsive con Bootstrap 5. | Login/logout con sesión renovada y contraseñas cifradas. | Acceso restringido al rol `ADMIN`, comprobado en el servidor. |

---

## 🧱 Arquitectura

Cada petición sigue el modelo 2 de MVC: el **servlet** (controlador) trabaja con el modelo JPA, deja los datos en la petición y reenvía a una **plantilla única** que incluye la vista indicada. Las vistas viven en `WEB-INF`, así que no se pueden abrir directamente desde el navegador.

```mermaid
flowchart LR
    N[Navegador<br/>Bootstrap + JS] -->|HTTPS| F[Filtro<br/>Cabeceras de seguridad]
    F --> C[Controladores<br/>Servlets]
    C -->|autenticación · roles| U[Utilidades<br/>UserUtils · PasswordUtils]
    C -->|JPA · transacciones| M[(Modelo JPA<br/>Apache Derby)]
    C -->|forward · request.view| T[template.jsp]
    T -->|jsp:include| V[Vista JSP]
    V --> N
```

**Convenciones del proyecto**
- El controlador fija el atributo `view` y hace `forward` a `template.jsp`, que incluye `${view}.jsp`.
- Tras un `POST` se hace **redirect** (Post-Redirect-Get). Los avisos (`msg`/`style`) viajan en la sesión y la plantilla los muestra una sola vez.
- Todo texto del usuario se escribe con `<c:out>` (o `textContent` en JavaScript) para evitar XSS.

---

## 🛡️ Seguridad

| Medida | Cómo se aplica |
| :--- | :--- |
| **HTTPS obligatorio** | Certificado autofirmado en el puerto `8181`. `web.xml` declara `CONFIDENTIAL` y GlassFish redirige desde HTTP. |
| **Contraseñas** | PBKDF2WithHmacSHA256, 100 000 iteraciones, *salt* aleatorio de 16 bytes y comparación en tiempo constante (`PasswordUtils`). Política: mínimo 8 caracteres con letras y números, validada en cliente y servidor. |
| **Sesión** | Cookie `HttpOnly` + `Secure`, seguimiento solo por cookie, caducidad de 15 minutos y `changeSessionId()` al iniciar sesión (anti *session fixation*). |
| **Autenticación y autorización** | `UserUtils` relee al usuario de la BD en cada petición y exige el rol. El enlace «Admin» oculto es solo cosmética: el control real está en los controladores (403). |
| **Cabeceras** | `SecurityHeadersFilter` añade `X-Content-Type-Options: nosniff`, `Content-Security-Policy` (`script-src 'self'; frame-ancestors 'none'`) y `Strict-Transport-Security` (solo en peticiones seguras). |
| **Subida de imágenes** | Límite de 2 MB, tipo comprobado por *magic bytes* (JPG, PNG, WEBP), nombre aleatorio (UUID) y limpieza de huérfanas si falla la transacción. |
| **Errores** | Página propia (`/error`) con mensaje genérico; el detalle solo va al log. Los 404, 500 y excepciones no controladas pasan por ella. |
| **Entradas** | El mismo mensaje para email o clave incorrectos, `id` numérico validado (sin `NumberFormatException`) y consultas JPA parametrizadas (sin inyección SQL). |
| **Borrados** | Siempre por `POST`, solo para `ADMIN` y con confirmación en el navegador. |

---

## 🗃️ Modelo de datos

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : clasifica
    USERS {
        long id PK
        string name
        string email UK
        string password "salt:hash (PBKDF2)"
        enum user_role "USER | ADMIN"
    }
    CATEGORY {
        long id PK
        string name UK
    }
    PRODUCT {
        long id PK
        string name
        string descripcion
        float price
        int stock
        string imageFile
        long category_id FK
    }
```

El rol es un `enum` (`@Enumerated(EnumType.STRING)`) guardado en `USERS`, no una tabla aparte. El script `data.sql` carga al arrancar 2 usuarios, 13 categorías y el catálogo inicial.

---

## 🧭 Rutas

| Ruta | Método | Controlador | Qué hace | Acceso |
| :--- | :---: | :--- | :--- | :--- |
| `/home` | GET | `HomeController` | Página principal | Público |
| `/products` | GET | `ProductsController` | Catálogo | Público |
| `/product?id=` | GET | `ProductsController` | Ficha de producto | Público |
| `/user/new` · `/user/save` | GET · POST | `UserController` | Registro | Público |
| `/checkemail` | POST | `CheckEmailController` | Email libre u ocupado (Fetch) | Público |
| `/auth/login` | GET · POST | `AuthController` | Inicio de sesión | Público |
| `/auth/logout` | GET | `AuthController` | Cierre de sesión | Público |
| `/admin` | GET | `AdminController` | Panel: usuarios y productos | `ADMIN` |
| `/admin/products/new` · `edit` · `save` · `delete` | GET · POST | `ProductAdminController` | CRUD de productos | `ADMIN` |
| `/error` | — | `ErrorController` | Página de error genérica | Interno |

---

## 📂 Estructura

<details>
<summary><strong>Ver árbol de directorios</strong></summary>

```text
TiendaMTB/
├── setup/glassfish-resources.xml     # Pool JDBC y recurso jdbc/tienda
├── src/
│   ├── conf/persistence.xml          # Unidad de persistencia TiendaPU (JPA)
│   └── java/
│       ├── data.sql                  # Datos iniciales
│       └── tienda/
│           ├── controlador/          # Servlets: Home, Products, User, Auth, Admin,
│           │                         #   ProductAdmin, CheckEmail, Error
│           ├── filtro/               # SecurityHeadersFilter
│           ├── modelo/               # Users, Role, Category, Product
│           └── util/                 # PasswordUtils, UserUtils
├── web/
│   ├── WEB-INF/
│   │   ├── web.xml                   # Sesión, HTTPS y páginas de error
│   │   ├── glassfish-web.xml
│   │   └── views/                    # template.jsp + vistas (y admin/)
│   ├── css/                          # Bootstrap 5 local + main.css
│   ├── js/                           # functions.js (validación, Fetch) + Bootstrap
│   └── img/                          # Imágenes del catálogo
└── build.xml                         # Empaquetado con Apache Ant
```

</details>

---

## 🚀 Puesta en marcha

**Requisitos:** JDK 21, GlassFish 8, Apache Derby (servidor de red) y NetBeans (o Ant).

### 1. Base de datos
1. Arranca **Derby** en `localhost:1527` y crea la base `tienda_db` con el usuario indicado en `setup/glassfish-resources.xml`.
2. Registra en GlassFish el recurso de ese fichero (`jdbc/tienda`, pool `connPoolTienda`), por ejemplo con `asadmin add-resources setup/glassfish-resources.xml`.
3. **Primera ejecución (crear tablas y datos):** en `src/conf/persistence.xml`, pon temporalmente `jakarta.persistence.schema-generation.database.action` en `drop-and-create` (con `jakarta.persistence.sql-load-script-source` apuntando a `data.sql`), despliega una vez y vuelve a dejarlo en `none`.

> [!IMPORTANT]
> `persistence.xml` está configurado con **`none`**, porque la instancia en producción conserva su catálogo y no debe borrarse en cada despliegue. Con `none`, JPA **no crea ni modifica tablas**: una base de datos nueva necesita la primera ejecución con `drop-and-create` descrita arriba.
>
> `drop-and-create` **borra y recrea las tablas** en cada despliegue y recarga `data.sql`: úsalo solo para arrancar desde cero.

### 2. HTTPS
GlassFish trae un certificado autofirmado de desarrollo en el puerto `8181`. El navegador avisará de que no es de confianza: acepta la excepción para continuar.

### 3. Compilar y desplegar
Desde **NetBeans**: `Clean and Build` → `Run`. O con Ant:

```bash
ant dist      # genera dist/TiendaMTB.war
```

### 4. Acceder

```text
https://localhost:8181/tienda/
```

(`http://localhost:8080/tienda/` redirige automáticamente a HTTPS.)

### 👤 Usuarios de prueba

| Rol | Email | Contraseña |
| :--- | :--- | :--- |
| Administrador | `admin@tienda.es` | `1234` |
| Cliente | `usuario@gmail.com` | `1234` |

> Son credenciales de desarrollo. La política de 8 caracteres con letras y números solo se exige al registrar usuarios nuevos.

---

## ⚠️ Limitaciones conocidas

- **`SameSite` en la cookie de sesión:** la versión de GlassFish usada no aplica el atributo configurado en `web.xml`.
- **Precio como `float`:** simple, pero impreciso para dinero. Lo correcto sería `BigDecimal`.
- **Esquema con `none`:** no hay creación automática de tablas, así que una base nueva requiere una primera ejecución con `drop-and-create`. Se usa `none` para no perder datos en producción.
- **Certificado autofirmado:** válido para desarrollo; en producción haría falta uno emitido por una CA.
- **Pool JDBC en el repositorio:** `glassfish-resources.xml` incluye credenciales de desarrollo. En un entorno real irían fuera del código.

---

## 🗺️ Roadmap

- [x] Catálogo y ficha de producto
- [x] Registro, login y roles
- [x] Panel de administración con CRUD de productos e imágenes
- [x] Fetch para comprobar el email
- [x] HTTPS, cabeceras de seguridad y página de error genérica
- [ ] **Carrito** en sesión
- [ ] **Pedidos** (`Orders` / `OrderLine`) con comprobación de propietario
- [ ] Precio con `BigDecimal`
- [ ] Filtrado del catálogo por categoría con Fetch (JSON)

---

<div align="center">

Desarrollado por **Manuel Martín Rodrigo** ([@manuelmr7](https://github.com/manuelmr7))  
Grado en Ingeniería Informática · **Universidad de Huelva (UHU)**

</div>
