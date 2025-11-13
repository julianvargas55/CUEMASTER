package sena.adso.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import sena.adso.dao.PokemonRecordDAO;
import sena.adso.dao.PokemonRecordDAOImpl;
import sena.adso.model.PokemonRecord;
import sena.adso.util.LocalDateAdapter;
import sena.adso.util.LocalDateTimeAdapter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;

public class PokemonController extends HttpServlet {

    private final PokemonRecordDAO dao = new PokemonRecordDAOImpl();
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(java.time.LocalDate.class, new LocalDateAdapter())
            .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String action = Optional.ofNullable(req.getParameter("action")).orElse("getAll");
        try (PrintWriter out = resp.getWriter()) {
            switch (action) {
                case "getAll":
                    out.print(gson.toJson(dao.getAll()));
                    break;
                case "getById":
                    int id = Integer.parseInt(req.getParameter("id"));
                    out.print(gson.toJson(dao.getById(id)));
                    break;
                case "search":
                    String q = Optional.ofNullable(req.getParameter("query")).orElse("");
                    out.print(gson.toJson(dao.search(q)));
                    break;
                case "getExternal":
                    String p = Optional.ofNullable(req.getParameter("param")).orElse("");
                    out.print(gson.toJson(fetchPokemon(p)));
                    break;
                default:
                    resp.setStatus(400);
                    out.print("{\"success\":false,\"message\":\"Accion no soportada\"}");
            }
        } catch (Exception e) {
            resp.setStatus(500);
            try (PrintWriter out = resp.getWriter()) {
                out.print("{\"success\":false,\"message\":\"Error en servidor\"}");
            }
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String action = Optional.ofNullable(req.getParameter("action")).orElse("create");
        PrintWriter out = resp.getWriter();
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(req.getInputStream()))) {
            // Read request body
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                body.append(line);
            }
            
            // Log the raw request body for debugging
            System.out.println("Request body: " + body.toString());
            
            // Validate that body is not empty
            if (body.length() == 0) {
                resp.setStatus(400);
                out.print("{\"success\":false,\"message\":\"El cuerpo de la solicitud está vacío\"}");
                return;
            }
            
            // Parse JSON to PokemonRecord
            PokemonRecord pr;
            try {
                pr = gson.fromJson(body.toString(), PokemonRecord.class);
                
                // Log the parsed object
                System.out.println("Parsed PokemonRecord: " + pr);
                
                // Check if parsing was successful
                if (pr == null) {
                    throw new Exception("No se pudo convertir el JSON a un objeto PokemonRecord");
                }
            } catch (Exception e) {
                e.printStackTrace();
                resp.setStatus(400);
                out.print("{\"success\":false,\"message\":\"Error al procesar los datos del formulario: " + 
                         e.getMessage().replace("\"", "\\\"") + "\"}");
                return;
            }
            
            // Validate required fields
            if (pr.getCodigoRegistro() == null || pr.getCodigoRegistro().trim().isEmpty()) {
                resp.setStatus(400);
                out.print("{\"success\":false,\"message\":\"El código de registro es requerido\"}");
                return;
            }
            
            if (pr.getNombre() == null || pr.getNombre().trim().isEmpty()) {
                resp.setStatus(400);
                out.print("{\"success\":false,\"message\":\"El nombre es requerido\"}");
                return;
            }
            
            if (pr.getNombreEntrenador() == null || pr.getNombreEntrenador().trim().isEmpty()) {
                resp.setStatus(400);
                out.print("{\"success\":false,\"message\":\"El nombre del entrenador es requerido\"}");
                return;
            }
            
            if (pr.getEmailEntrenador() == null || pr.getEmailEntrenador().trim().isEmpty()) {
                resp.setStatus(400);
                out.print("{\"success\":false,\"message\":\"El email del entrenador es requerido\"}");
                return;
            }
            
            // Set default values
            if (pr.getEsCapturado() == null) {
                pr.setEsCapturado(false);
            }
            
            if (pr.getFechaRegistro() == null) {
                pr.setFechaRegistro(LocalDateTime.now());
            }
            
            // Process the action
            boolean ok;
            switch (action) {
                case "create":
                    ok = dao.create(pr);
                    out.print("{\"success\":" + ok + "}");
                    break;
                case "update":
                    if (pr.getId() == null || pr.getId() <= 0) {
                        resp.setStatus(400);
                        out.print("{\"success\":false,\"message\":\"ID de Pokémon no válido para actualización\"}");
                        return;
                    }
                    ok = dao.update(pr);
                    out.print("{\"success\":" + ok + "}");
                    break;
                default:
                    resp.setStatus(400);
                    out.print("{\"success\":false,\"message\":\"Acción no soportada: " + action + "\"}");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            String errorMessage = e.getMessage() != null ? e.getMessage() : "Error desconocido";
            out.print("{\"success\":false,\"message\":\"Error en el servidor: " + 
                     errorMessage.replace("\"", "\\\"") + "\"}");
            
            // Imprimir el stack trace completo en la consola del servidor
            System.err.println("Error en doPost:");
            e.printStackTrace();
            
            // Si es una excepción de SQL, imprimir más detalles
            if (e.getCause() != null) {
                System.err.println("Causa:");
                e.getCause().printStackTrace();
            }
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean ok = dao.delete(id);
            out.print("{\"success\":" + ok + "}");
        } catch (Exception e) {
            resp.setStatus(500);
            try (PrintWriter out = resp.getWriter()) {
                out.print("{\"success\":false,\"message\":\"Error en servidor\"}");
            }
            e.printStackTrace();
        }
    }

    private Map<String, Object> fetchPokemon(String param) throws IOException {
        Map<String, Object> result = new HashMap<>();
        if (param == null || param.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "Parametro vacio");
            return result;
        }
        String base = "https://pokeapi.co/api/v2/pokemon/" + param.trim().toLowerCase();
        String pokemonJson = httpGet(base);
        if (pokemonJson == null) {
            result.put("success", false);
            result.put("message", "No encontrado en PokeAPI");
            return result;
        }
        Map<?,?> p = gson.fromJson(pokemonJson, Map.class);
        Map<?,?> species = null;
        try {
            Map<?,?> speciesObj = (Map<?,?>)((Map<?,?>)p.get("species"));
            String url = String.valueOf(speciesObj.get("url"));
            String speciesJson = httpGet(url);
            species = gson.fromJson(speciesJson, Map.class);
        } catch (Exception ignored) {}

        String nombre = String.valueOf(p.get("name"));
        Number id = (Number) p.get("id");
        String sprite = null;
        try {
            Map<?,?> sprites = (Map<?,?>) p.get("sprites");
            sprite = String.valueOf(sprites.get("front_default"));
        } catch (Exception ignored) {}

        String tipo1 = null, tipo2 = null;
        try {
            List<?> tipos = (List<?>) p.get("types");
            if (tipos.size() > 0) tipo1 = String.valueOf(((Map<?,?>)((Map<?,?>)tipos.get(0)).get("type")).get("name"));
            if (tipos.size() > 1) tipo2 = String.valueOf(((Map<?,?>)((Map<?,?>)tipos.get(1)).get("type")).get("name"));
        } catch (Exception ignored) {}

        String habilidad1 = null, habilidad2 = null, habilidadOculta = null;
        try {
            List<?> habilidades = (List<?>) p.get("abilities");
            for (Object o : habilidades) {
                Map<?,?> ab = (Map<?,?>) o;
                boolean hidden = Boolean.TRUE.equals(ab.get("is_hidden"));
                String name = String.valueOf(((Map<?,?>)ab.get("ability")).get("name"));
                if (hidden) habilidadOculta = name; else if (habilidad1 == null) habilidad1 = name; else habilidad2 = name;
            }
        } catch (Exception ignored) {}

        Integer hp=null, atk=null, def=null, spa=null, spd=null, spe=null;
        try {
            List<?> stats = (List<?>) p.get("stats");
            for (Object o : stats) {
                Map<?,?> st = (Map<?,?>) o;
                String statName = String.valueOf(((Map<?,?>)st.get("stat")).get("name"));
                int baseStat = ((Number)st.get("base_stat")).intValue();
                switch (statName) {
                    case "hp": hp = baseStat; break;
                    case "attack": atk = baseStat; break;
                    case "defense": def = baseStat; break;
                    case "special-attack": spa = baseStat; break;
                    case "special-defense": spd = baseStat; break;
                    case "speed": spe = baseStat; break;
                }
            }
        } catch (Exception ignored) {}

        String nombreJapones = null;
        if (species != null) {
            try {
                List<?> names = (List<?>) species.get("names");
                for (Object o : names) {
                    Map<?,?> n = (Map<?,?>) o;
                    Map<?,?> lang = (Map<?,?>) n.get("language");
                    if ("ja-Hrkt".equals(String.valueOf(lang.get("name")))) {
                        nombreJapones = String.valueOf(n.get("name"));
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }

        Map<String,Object> data = new HashMap<>();
        data.put("pokemonId", id == null ? null : id.intValue());
        data.put("nombre", nombre);
        data.put("nombreJapones", nombreJapones);
        data.put("tipo1", tipo1);
        data.put("tipo2", tipo2);
        data.put("spriteUrl", sprite);
        data.put("hp", hp);
        data.put("ataque", atk);
        data.put("defensa", def);
        data.put("ataqueEspecial", spa);
        data.put("defensaEspecial", spd);
        data.put("velocidad", spe);
        try { data.put("altura", ((Number)p.get("height")).doubleValue() / 10.0); } catch (Exception ignored) {}
        try { data.put("peso", ((Number)p.get("weight")).doubleValue() / 10.0); } catch (Exception ignored) {}
        data.put("habilidad1", habilidad1);
        data.put("habilidad2", habilidad2);
        data.put("habilidadOculta", habilidadOculta);

        result.put("success", true);
        result.put("data", data);
        return result;
    }

    private String httpGet(String urlStr) throws IOException {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line; while ((line = br.readLine()) != null) sb.append(line);
                return sb.toString();
            }
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
