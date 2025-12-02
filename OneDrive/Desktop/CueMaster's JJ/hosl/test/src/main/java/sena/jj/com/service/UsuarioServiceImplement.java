package sena.jj.com.service;

import sena.jj.com.model.Usuario;
import sena.jj.com.repository.IUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImplement implements IUsuarioService {

    @Autowired
    private IUsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public Usuario guardarUsuario(Usuario usuario) {
        // Verificar si el email ya existe
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }
        
        // Establecer el rol por defecto como "2" si no se especifica
        if (usuario.getRol() == null || usuario.getRol().trim().isEmpty()) {
            usuario.setRol("2");
        }
        
        // Cifrar la contraseña si no está ya cifrada
        if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$")) {
            String encodedPassword = passwordEncoder.encode(usuario.getPassword());
            usuario.setPassword(encodedPassword);
        }
        
        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        if (usuario.getFechaRegistro() == null) {
            usuario.setFechaRegistro(java.time.LocalDateTime.now());
        }
        
        // Guardar el usuario
        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario buscarForEmailYPassword(String email, String password) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            
            // Verificar si el usuario está activo
            if (!usuario.getActivo()) {
                throw new RuntimeException("Usuario desactivado");
            }
            
            // Verificar contraseña usando PasswordEncoder
            if (passwordEncoder.matches(password, usuario.getPassword())) {
                return usuario;
            } else {
                throw new RuntimeException("Contraseña incorrecta");
            }
        } else {
            throw new RuntimeException("Usuario no encontrado");
        }
    }

    @Override
    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Override
    public boolean existePorEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        return usuarioOpt.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    public Usuario save(Usuario usuario) {
        // Asegurarse de que el rol esté establecido (por defecto "2" para usuarios nuevos)
        if (usuario.getRol() == null || usuario.getRol().trim().isEmpty()) {
            usuario.setRol("2");
        }
        
        // Cifrar la contraseña siempre para nuevos usuarios o si se está actualizando
        if (usuario.getPassword() != null) {
            // Si la contraseña no empieza con el prefijo de BCrypt, la ciframos
            if (!usuario.getPassword().startsWith("$2a$")) {
                String encodedPassword = passwordEncoder.encode(usuario.getPassword());
                usuario.setPassword(encodedPassword);
            }
        }
        
        // Asegurarse de que el usuario esté activo
        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        if (usuario.getFechaRegistro() == null) {
            usuario.setFechaRegistro(java.time.LocalDateTime.now());
        }
        
        return usuarioRepository.save(usuario);
    }

    @Override
    public void delete(Long id) {
        usuarioRepository.deleteById(id);
    }
}