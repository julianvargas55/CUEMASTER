# PokemonApi

API REST (Java Servlet + JSP) para registrar Pokémon consumiendo PokéAPI y persistiendo en MySQL.

## Requisitos
- Java 8+
- Maven 3+
- Servidor servlet (Tomcat/GlassFish/Payara)
- MySQL 8 (Workbench opcional)

## Instalación
1. Importa el proyecto Maven en NetBeans (File > Open Project > PokemonApi).
2. Crea la BD y tabla:
   - Ejecuta `database.sql` en MySQL Workbench.
3. Configura las credenciales en `src/main/java/sena/adso/util/DatabaseConnection.java` (URL, USER, PASSWORD).
4. Despliega en tu servidor y accede a `http://localhost:8080/PokemonApi/`.

## Endpoints
- GET `/pokemon?action=getAll`
- GET `/pokemon?action=getById&id={id}`
- GET `/pokemon?action=search&query={q}`
- GET `/pokemon?action=getExternal&param={nombre|id}`
- POST `/pokemon?action=create`
- POST `/pokemon?action=update`
- DELETE `/pokemon?id={id}`

## Frontend
- index.jsp con Bootstrap 5, DataTables, SweetAlert2.
- `js/app.js` maneja validaciones, consumo de servlet y PokéAPI.

## API Externa
- PokéAPI: https://pokeapi.co/
- Endpoints usados: `pokemon/{id|name}` y `pokemon-species/{id}` (para nombre japonés).

## Postman
Importa `Postman_Collection_PokemonApi.json` para probar todos los endpoints.
