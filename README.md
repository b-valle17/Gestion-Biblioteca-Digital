# Sistema de Gestión de Biblioteca Digital 

Arquitectura de microservicios independientes con Spring Boot, PostgreSQL, Redis (Cache-Aside), NGINX API Gateway y Docker Compose.

## Levantar el sistema

```bash
docker compose up --build
```

## Puertos y Rutas

- **API Gateway (NGINX):** `http://localhost:8080`
- **svc-catalogo:** `8091` 
- **svc-prestamos:** `8092` 
- **svc-miembros:** `8093` 
- **Redis:** `6379`
- **PostgreSQL:** `5433` (interno `5432`, bases `db_catalogo`, `db_prestamos`, `db_miembros`)

## Pruebas a través del API Gateway (puerto 8080)



### 1. svc-catalogo

```bash
# Crear libro
curl -X POST http://localhost:8080/libros \
  -H "Content-Type: application/json" \
  -d '{
    "isbn": "978-0-14-044913-6",
    "titulo": "Crimen y Castigo",
    "autor": "Fiódor Dostoyevski",
    "genero": "Novela psicológica",
    "anioPublicacion": 1866,
    "disponible": true,
    "copiasTotales": 4,
    "copiasDisponibles": 4
  }'

# Consulta 
curl http://localhost:8080/libros/978-3-16-148410-0
```

### 2. svc-prestamos

```bash
# Crear préstamo
curl -X POST http://localhost:8080/prestamos \
  -H "Content-Type: application/json" \
  -d '{
    "isbn": "978-3-16-148410-0",
    "miembroId": "M001"
  }'

# Consulta 
curl http://localhost:8080/prestamos/PRE-1780676532330

# Devolver préstamo (actualiza estado a DEVUELTO e invalida caché)
curl -X PUT http://localhost:8080/prestamos/PRE-1780676532330/devolver
```

### 3. svc-miembros

```bash
# Crear miembro
curl -X POST http://localhost:8080/miembros \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Luis Paredes",
    "email": "luis.paredes@uisrael.edu.ec",
    "tipoMiembro": "DOCENTE"
  }'

# Consulta
curl http://localhost:8080/miembros/M001
```
