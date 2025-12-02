package sena.jj.com.service;

import sena.jj.com.model.Factura;

import java.util.List;
import java.util.Optional;

public interface IFacturaService {
    List<Factura> findAll();
    Optional<Factura> findById(Integer id);
    Factura save(Factura factura);
    void delete(Factura factura);
    void deleteById(Integer id);
    
    /**
     * Busca una factura por su ID
     * @param id ID de la factura a buscar
     * @return La factura encontrada
     * @throws RuntimeException si no se encuentra la factura
     */
    default Factura getById(Integer id) {
        return findById(id).orElseThrow(() -> new RuntimeException("Factura no encontrada con ID: " + id));
    }
}
