package sena.jj.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sena.jj.com.model.Configuracion;

public interface IConfiguracionRepository extends JpaRepository<Configuracion, String> {
}
