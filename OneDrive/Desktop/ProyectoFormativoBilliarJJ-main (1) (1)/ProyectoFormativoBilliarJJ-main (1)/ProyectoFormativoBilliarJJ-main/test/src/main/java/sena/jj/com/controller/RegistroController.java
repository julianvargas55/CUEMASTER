package sena.jj.com.controller;

import sena.jj.com.model.Usuario;
import sena.jj.com.service.IUsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/registro")
@CrossOrigin(origins = "*")
public class RegistroController {
    
    @Autowired
    private IUsuarioService usuarioService;
    
    @PostMapping
    public ResponseEntity<?> registrarUsuario(@RequestBody Usuario usuario) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validaciones básicas
            if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "El email es obligatorio");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "La contraseña es obligatoria");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "El nombre es obligatorio");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Registrar el usuario
            Usuario usuarioRegistrado = usuarioService.registrarUsuario(usuario);
            
            response.put("success", true);
            response.put("message", "Usuario registrado exitosamente");
            response.put("usuario", usuarioRegistrado);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error interno del servidor");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // Endpoint para verificar si un email está disponible
    @GetMapping("/verificar-email/{email}")
    public ResponseEntity<?> verificarEmail(@PathVariable String email) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean emailExiste = usuarioService.existeEmail(email);
            
            response.put("email", email);
            response.put("disponible", !emailExiste);
            response.put("message", emailExiste ? "El email ya está registrado" : "Email disponible");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al verificar el email");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}