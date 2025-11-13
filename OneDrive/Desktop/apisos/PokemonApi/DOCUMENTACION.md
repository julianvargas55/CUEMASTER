# DOCUMENTACIÓN - PokemonApi

## Arquitectura
- Capa Modelo: `sena.adso.model.PokemonRecord`
- Capa DAO: `PokemonRecordDAO` y `PokemonRecordDAOImpl`
- Capa Servlet: `PokemonServlet`
- Util: `DatabaseConnection`, `LocalDateAdapter`, `LocalDateTimeAdapter`
- Vista: `index.jsp`, `js/app.js`

## Flujo Principal
1. Usuario consulta PokéAPI por nombre/ID.
2. Servidor llama a `https://pokeapi.co/api/v2/pokemon/{param}` y a `species` para nombre japonés.
3. Se precarga el formulario con datos dinámicos.
4. Usuario completa datos del entrenador y guarda.
5. CRUD contra MySQL mediante DAO.

## Validaciones
- Cliente: `app.js` valida campos requeridos y email.
- Servidor: try/catch, respuestas JSON, códigos HTTP 4xx/5xx.

## Base de Datos
- Script: `database.sql`
- Tabla: `pokemon_records`
- Índices: por `nombre` y `apodo`.

## Despliegue
- Configurar `DatabaseConnection` con credenciales.
- Compilar: `mvn clean package`.
- Desplegar el WAR en Tomcat/GlassFish.

## Pruebas
- Postman: importar `Postman_Collection_PokemonApi.json`.
