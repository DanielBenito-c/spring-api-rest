# API REST de usuarios

Requisitos: Java 21 o superior, Maven y MySQL según `docker-compose-db.yml`.

```sh
docker compose -f docker-compose-db.yml up -d
mvn spring-boot:run
```

La API escucha en `http://localhost:8080`.

| Método | Ruta | Resultado |
| --- | --- | --- |
| GET | `/users` | Lista de usuarios en JSON (200) |
| POST | `/users` | Usuario creado en JSON (201) |

```sh
curl http://localhost:8080/users
curl -X POST http://localhost:8080/users -H 'Content-Type: application/json' -d '{"name":"Jesus","email":"jesus@example.com","age":30,"active":true}'
```

`name` es obligatorio (3–20 caracteres). `email` y `age` son opcionales;
la edad debe estar entre 0 y 150. `active` vale `true` si se omite.
El identificador lo genera el servidor.

Las peticiones inválidas devuelven 400 y los conflictos de unicidad, 409.
Los errores usan el formato Problem Details.

```sh
mvn test
```

Las pruebas utilizan H2. Se conserva la configuración existente de base de
datos: `ddl-auto: create` recrea las tablas al arrancar y el inicializador
carga los usuarios de ejemplo.
