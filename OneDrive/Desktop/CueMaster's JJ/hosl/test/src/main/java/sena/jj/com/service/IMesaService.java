package sena.jj.com.service;

import sena.jj.com.model.Mesa;
import java.util.List;
import java.util.Optional;

public interface IMesaService {
    // Métodos existentes
    List<Mesa> findAll();
    Optional<Mesa> findById(Integer id);
    Mesa save(Mesa mesa);
    void deleteById(Integer id);
    List<Mesa> findByEstado(String estado);
    List<Mesa> findByNumero(String numero);
    
    // Nuevos métodos para el módulo de billar
    List<Mesa> buscarTodasLasMesas();
    Mesa buscarPorId(Integer id);
    void ocuparMesa(Integer id);
    void liberarMesa(Integer id);
    List<Mesa> buscarMesasPorEstado(String estado);
    int contarMesasOcupadas();
    int contarMesasDisponibles();
    List<Mesa> buscarMesasPorTipo(String tipo);
    List<Mesa> buscarMesasPorTipoYEstado(String tipo, String estado);
}
