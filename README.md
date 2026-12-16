# InduzTek - Backend

API REST desarrollada con Spring Boot, Java y MySQL.

## Codigo fuente

[Acceder al proyecto backend](./InduztekBackend)

## Tecnologias

- Java
- Spring Boot
- Maven
- MySQL
- JPA / Hibernate

## Pruebas unitarias

Las pruebas usan JUnit 5 y Mockito (sin base de datos), y están en `InduztekBackend/src/test/java/com/induztek/api/`:

- `service/`: `ClienteServiceTest`, `TipoUsuarioServiceTest` y `UserServiceTest` (crear, editar, eliminar, duplicados, no encontrado y login).
- `controller/`: `ClienteControllerTest` y `UserControllerTest` (códigos 200, 201, 204, 400, 401, 404 y 409).

Para ejecutarlas:

```
cd InduztekBackend
./mvnw test -Dtest='*ServiceTest,*ControllerTest'
```

## Frontend

https://github.com/carlosVasquezGonzalez/InduzTek
