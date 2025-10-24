package sena.jj.com.service;

import sena.jj.com.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface IUsuarioService {
    
    // Registrar nuevo usuario
    Usuario registrarUsuario(Usuario usuario);
    
    // Obtener todos los usuarios
    List<Usuario> obtenerTodosLosUsuarios();
    
    // Obtener usuario por ID
    Optional<Usuario> obtenerUsuarioPorId(Integer id);
    
    // Obtener usuario por email
    Optional<Usuario> obtenerUsuarioPorEmail(String email);
    
    // Verificar si el email existe
    boolean existeEmail(String email);
    
    // Actualizar usuario
    Usuario actualizarUsuario(Usuario usuario);
    
    // Eliminar usuario
    void eliminarUsuario(Integer id);
}