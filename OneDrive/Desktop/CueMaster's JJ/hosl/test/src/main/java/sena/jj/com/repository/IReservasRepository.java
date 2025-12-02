package sena.jj.com.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sena.jj.com.model.Reservas;

@Repository
public interface IReservasRepository extends JpaRepository<Reservas, Integer> {
    List<Reservas> findByEstado(String estado);
    List<Reservas> findByMesaId(Integer mesaId);
    List<Reservas> findByClienteId(Integer clienteId);
}
