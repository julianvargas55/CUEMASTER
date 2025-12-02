package sena.jj.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sena.jj.com.model.Factura;

public interface IFacturaRepository extends JpaRepository<Factura, Integer> {
    // Puedes agregar métodos personalizados aquí si son necesarios
}
