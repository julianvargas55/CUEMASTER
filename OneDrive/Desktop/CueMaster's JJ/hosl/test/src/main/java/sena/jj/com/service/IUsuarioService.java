package sena.jj.com.service;

import sena.jj.com.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface IUsuarioService {
    Usuario guardarUsuario(Usuario usuario);
    Usuario buscarForEmailYPassword(String email, String password); // Nombre corregido
    List<Usuario> findAll();
    boolean existePorEmail(String email);
    Usuario buscarPorEmail(String email);
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findById(Long id);
    Usuario save(Usuario usuario);
    void delete(Long id);
}