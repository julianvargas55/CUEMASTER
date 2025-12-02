package sena.jj.com.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sena.jj.com.model.Mesa;
import sena.jj.com.repository.IMesaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class IMesaServiceImplement implements IMesaService {

    @Autowired
    private IMesaRepository mesaRepository;

    @Override
    public List<Mesa> findAll() {
        return mesaRepository.findAll();
    }

    @Override
    public Optional<Mesa> findById(Integer id) {
        return mesaRepository.findById(id);
    }
    
    @Override
    public Mesa buscarPorId(Integer id) {
        return mesaRepository.findById(id).orElse(null);
    }

    @Override
    public Mesa save(Mesa mesa) {
        return mesaRepository.save(mesa);
    }

    @Override
    public void deleteById(Integer id) {
        mesaRepository.deleteById(id);
    }

    @Override
    public List<Mesa> findByEstado(String estado) {
        return mesaRepository.findByEstado(estado);
    }
    
    @Override
    public List<Mesa> buscarMesasPorEstado(String estado) {
        return mesaRepository.findByEstado(estado);
    }

    @Override
    public List<Mesa> findByNumero(String numero) {
        return mesaRepository.findByNumero(numero);
    }
    
    @Override
    public List<Mesa> buscarTodasLasMesas() {
        return mesaRepository.findAll();
    }
    
    @Override
    public void ocuparMesa(Integer id) {
        Mesa mesa = buscarPorId(id);
        if (mesa != null) {
            mesa.setEstado("OCUPADA");
            mesa.setInicioUso(LocalDateTime.now());
            mesaRepository.save(mesa);
        }
    }
    
    @Override
    public void liberarMesa(Integer id) {
        Mesa mesa = buscarPorId(id);
        if (mesa != null) {
            mesa.setEstado("DISPONIBLE");
            mesa.setInicioUso(null);
            mesaRepository.save(mesa);
        }
    }
    
    @Override
    public int contarMesasOcupadas() {
        return mesaRepository.countByEstado("OCUPADA");
    }
    
    @Override
    public int contarMesasDisponibles() {
        return mesaRepository.countByEstado("DISPONIBLE");
    }

    @Override
    public List<Mesa> buscarMesasPorTipo(String tipo) {
        return mesaRepository.findByTipo(tipo);
    }

    @Override
    public List<Mesa> buscarMesasPorTipoYEstado(String tipo, String estado) {
        return mesaRepository.findByTipoAndEstado(tipo, estado);
    }
}
