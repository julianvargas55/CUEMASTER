package sena.jj.com.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sena.jj.com.model.Reservas;
import sena.jj.com.repository.IReservasRepository;

@Service
public class ReservasServiceImplement implements IReservasService {

    @Autowired
    private IReservasRepository reservasRepository;

    @Override
    public List<Reservas> findAll() {
        return reservasRepository.findAll();
    }

    @Override
    public Reservas findById(Integer id) {
        return reservasRepository.findById(id).orElse(null);
    }

    @Override
    public Reservas save(Reservas reserva) {
        return reservasRepository.save(reserva);
    }

    @Override
    public void delete(Integer id) {
        reservasRepository.deleteById(id);
    }

    @Override
    public List<Reservas> findByEstado(String estado) {
        return reservasRepository.findByEstado(estado);
    }

    @Override
    public List<Reservas> findByMesaId(Integer mesaId) {
        return reservasRepository.findByMesaId(mesaId);
    }

    @Override
    public List<Reservas> findByClienteId(Integer clienteId) {
        return reservasRepository.findByClienteId(clienteId);
    }
}
