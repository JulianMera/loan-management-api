# Sistema de Gestión de Préstamos Bancarios

API REST en **Spring Boot** con autenticación JWT, CRUD de usuarios y préstamos, caché Ehcache y frontend en **React**. Incluye colección **Postman** para validar los flujos de negocio.

## Contenido del repositorio

```
proyecto/
├── loan-management-api/       ← Backend (este repositorio)
└── loan-management-frontend/  ← Frontend React (repo hermano)
```

---

## Requisitos

| Herramienta | Versión mínima | Uso |
|-------------|----------------|-----|
| Docker Desktop | 20+ | Levantar todo el ambiente (recomendado) |
| Java JDK | 17 | Desarrollo local del backend |
| Node.js | 18+ | Desarrollo local del frontend |
| Postman | Cualquiera | Probar la API |

---

## Servicios disponibles

Con el ambiente en ejecución tendrás:

| Servicio | URL | Descripción |
|----------|-----|-------------|
| **Frontend** | http://localhost:3000 | Interfaz web (usuario y admin) |
| **API REST** | http://localhost:8080 | Backend Spring Boot |
| **PostgreSQL** | `localhost:5432` | Base de datos (`loans_db`) |

### Credenciales por defecto

| Rol | Email | Contraseña |
|-----|-------|------------|
| Administrador | `admin@bank.com` | `admin123` |
| Usuario | `user@test.com` | `secret123` |

El admin se crea automáticamente al iniciar el backend. El usuario de prueba puede registrarse desde la API o Postman.

---

## Opción 1 — Levantar con Docker (recomendado)

### 1. Clonar los repositorios

```bash
git clone https://github.com/JulianMera/loan-management-api.git
git clone https://github.com/JulianMera/loan-management-frontend.git
```

Estructura esperada:

```
proyecto/
├── loan-management-api/
└── loan-management-frontend/
```

### 2. Iniciar todos los servicios

```bash
cd loan-management-api
docker compose up -d --build
```

### 3. Verificar que todo esté corriendo

```bash
docker compose ps
```

Deberías ver `loans_postgres`, `loans_backend` y `loans_frontend` en estado **Up**.

### 4. Acceder a la aplicación

- **Web:** http://localhost:3000
- **API:** http://localhost:8080

### Comandos útiles

```bash
# Ver logs en tiempo real
docker compose logs -f

# Detener servicios
docker compose down

# Detener y eliminar datos de la base de datos
docker compose down -v

# Reconstruir tras cambios en el código
docker compose up -d --build
```

### Notas Docker

- Asegúrate de que los puertos **3000**, **8080** y **5432** estén libres antes de ejecutar `docker compose up`.
- El frontend hace proxy de `/api` al backend dentro de la red Docker; no necesitas configurar CORS para usar la app web.
- Postman debe apuntar directamente a `http://localhost:8080`.

---

## Opción 2 — Desarrollo local (sin Docker)

### Base de datos

```bash
cd loan-management-api
docker compose up -d db
```

### Backend

```bash
cd loan-management-api
# Windows PowerShell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\gradlew.bat bootRun
```

La API quedará en http://localhost:8080

### Frontend

```bash
cd loan-management-frontend
npm install
npm run dev
```

La app quedará en http://localhost:5173 (usa proxy Vite hacia el backend).

### Tests unitarios

```bash
cd loan-management-api
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\gradlew.bat test
```

---

## Colección Postman

Los archivos están en `postman/`:

| Archivo | Descripción |
|---------|-------------|
| `Loan-Management-API.postman_collection.json` | Todos los endpoints organizados por carpetas |
| `Loan-Management-Local.postman_environment.json` | Variables de entorno (URL, credenciales, tokens) |

### Importar en Postman

1. Abre Postman → **Import**
2. Importa ambos archivos de la carpeta `postman/`
3. Selecciona el environment **Loan Management - Local** (esquina superior derecha)

### Variables del environment

| Variable | Valor por defecto | Descripción |
|----------|-------------------|-------------|
| `baseUrl` | `http://localhost:8080` | URL del backend |
| `adminEmail` | `admin@bank.com` | Email del administrador |
| `adminPassword` | `admin123` | Contraseña del admin |
| `userEmail` | `user@test.com` | Email del usuario de prueba |
| `userPassword` | `secret123` | Contraseña del usuario |
| `adminToken` | *(vacío)* | Se guarda automáticamente al hacer login admin |
| `userToken` | *(vacío)* | Se guarda automáticamente al registrar/login usuario |
| `loanId` | `1` | Se actualiza al crear o consultar préstamos |
| `userId` | `2` | Se actualiza al crear usuarios vía admin |

### Flujo recomendado para revisores

Ejecuta en orden la carpeta **01 - Flujo de revisión**:

1. Login Admin
2. Registrar Usuario
3. Login Usuario
4. Solicitar Préstamo
5. Ver Mis Préstamos
6. Admin — Ver Pendientes
7. Admin — Aprobar Préstamo
8. Consultar Préstamo por ID

**Opción rápida:** clic derecho en la carpeta → **Run folder** → Run.

Los scripts de test guardan automáticamente `adminToken`, `userToken` y `loanId` en el environment.

### Estructura de la colección

| Carpeta | Contenido |
|---------|-----------|
| **01 - Flujo de revisión** | Flujo end-to-end completo (recomendado para evaluación) |
| **02 - Autenticación** | Register, login usuario, login admin |
| **03 - Préstamos (Usuario)** | Solicitar, listar, consultar, actualizar, eliminar |
| **04 - Préstamos (Admin)** | Listar todos, pendientes, aprobar, rechazar |
| **05 - Usuarios (Admin)** | CRUD completo de usuarios |
| **06 - Casos de error** | Validaciones 401, 403 y 400 |

---

## Endpoints de la API

### Autenticación (público)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/auth/register` | Registro de usuario (rol `USER`) |
| `POST` | `/api/auth/login` | Login — devuelve JWT |

### Préstamos

| Método | Endpoint | Rol | Descripción |
|--------|----------|-----|-------------|
| `POST` | `/api/loans/request` | Usuario | Solicitar préstamo |
| `GET` | `/api/loans/my-loans` | Usuario | Mis préstamos |
| `GET` | `/api/loans/{id}` | Autenticado | Consultar por ID |
| `PUT` | `/api/loans/{id}` | Dueño | Actualizar (solo `PENDING`) |
| `DELETE` | `/api/loans/{id}` | Dueño | Eliminar (solo `PENDING`) |
| `GET` | `/api/loans` | Admin | Listar todos |
| `GET` | `/api/loans/pending` | Admin | Listar pendientes |
| `POST` | `/api/loans/{id}/approve` | Admin | Aprobar |
| `POST` | `/api/loans/{id}/reject` | Admin | Rechazar |

### Usuarios (solo admin)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/users` | Crear usuario |
| `GET` | `/api/users` | Listar usuarios |
| `GET` | `/api/users/{id}` | Obtener por ID |
| `PUT` | `/api/users/{id}` | Actualizar |
| `DELETE` | `/api/users/{id}` | Eliminar |

### Autenticación en las peticiones

Todas las rutas protegidas requieren el header:

```
Authorization: Bearer <token>
```

El token se obtiene en `/api/auth/login` o `/api/auth/register`.

---

## Flujos en la interfaz web

### Usuario (`user@test.com`)

1. Iniciar sesión en http://localhost:3000
2. Solicitar préstamo (monto mínimo $10, plazo en meses)
3. Consultar el estado en **Mis Préstamos**

### Administrador (`admin@bank.com`)

1. Iniciar sesión → redirige al panel admin
2. Ver solicitudes pendientes
3. Aprobar o rechazar cada préstamo

---

## Reglas de negocio

- Solo préstamos en estado `PENDING` pueden modificarse, eliminarse, aprobarse o rechazarse.
- Solo el dueño del préstamo puede actualizarlo o eliminarlo.
- Solo usuarios con rol `ADMIN` pueden aprobar, rechazar y gestionar usuarios.
- Monto mínimo del préstamo: **$10.00**
- Plazo mínimo: **1 mes**

---

## Stack tecnológico

**Backend:** Spring Boot 3 · Spring Security · JWT · Spring Data JPA · PostgreSQL · Ehcache · JUnit 5

**Frontend:** React 19 · React Router · Vite · Nginx (producción Docker)

---

## Solución de problemas

| Problema | Solución |
|----------|----------|
| Puerto 8080 en uso | Detén `bootRun` local o cualquier proceso en ese puerto antes de usar Docker |
| Puerto 5432 en uso | Detén instancias locales de PostgreSQL o el contenedor previo |
| `docker compose` no encuentra el frontend | Verifica que `loan-management-frontend` esté al mismo nivel que `loan-management-api` |
| Postman devuelve 401 | Ejecuta primero login y verifica que `userToken` o `adminToken` tengan valor |
| Postman devuelve 403 en approve | Usa `adminToken`, no `userToken` |
| Usuario no existe en login | Ejecuta **Registrar Usuario** o usa `POST /api/auth/register` |

---

## Licencia

Proyecto de prueba técnica — uso educativo y evaluación.
