package sena.jj.com.service;

import sena.jj.com.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface IClienteService {
    List<Cliente> findAll();
    Optional<Cliente> findById(Integer id);
    Cliente save(Cliente cliente);
    void delete(Cliente cliente);
    void deleteById(Integer id);
    Optional<Cliente> findByEmail(String email);
}
