package sena.jj.com.service;

import sena.jj.com.model.Usuario;
import sena.jj.com.repository.IUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService implements IUsuarioService {
    
    @Autowired
    private IUsuarioRepository usuarioRepository;
    
    @Override
    public Usuario registrarUsuario(Usuario usuario) {
        // Verificar si el email ya está registrado
        if (existeEmail(usuario.getEmail())) {
            throw new RuntimeException("El email " + usuario.getEmail() + " ya está registrado");
        }
        
        // Aquí podrías encriptar la contraseña antes de guardar
        // usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        
        return usuarioRepository.save(usuario);
    }
    
    @Override
    public List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioRepository.findAll();
    }
    
    @Override
    public Optional<Usuario> obtenerUsuarioPorId(Integer id) {
        return usuarioRepository.findById(id);
    }
    
    @Override
    public Optional<Usuario> obtenerUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }
    
    @Override
    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }
    
    @Override
    public Usuario actualizarUsuario(Usuario usuario) {
        // Verificar que el usuario existe
        if (!usuarioRepository.existsById(usuario.getId())) {
            throw new RuntimeException("Usuario no encontrado con ID: " + usuario.getId());
        }
        return usuarioRepository.save(usuario);
    }
    
    @Override
    public void eliminarUsuario(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}