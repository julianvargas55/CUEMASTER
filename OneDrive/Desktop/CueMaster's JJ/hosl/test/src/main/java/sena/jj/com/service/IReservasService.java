package sena.jj.com.service;

import java.util.List;
import sena.jj.com.model.Reservas;

public interface IReservasService {
    List<Reservas> findAll();
    Reservas findById(Integer id);
    Reservas save(Reservas reserva);
    void delete(Integer id);
    List<Reservas> findByEstado(String estado);
    List<Reservas> findByMesaId(Integer mesaId);
    List<Reservas> findByClienteId(Integer clienteId);
}
