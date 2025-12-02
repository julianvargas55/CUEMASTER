package sena.jj.com.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sena.jj.com.model.Configuracion;
import sena.jj.com.repository.IConfiguracionRepository;

@Service
public class ConfiguracionServiceImpl implements IConfiguracionService {

    @Autowired
    private IConfiguracionRepository configuracionRepository;

    @Override
    public String getValor(String clave, String valorPorDefecto) {
        return configuracionRepository.findById(clave)
                .map(Configuracion::getValor)
                .orElse(valorPorDefecto);
    }

    @Override
    public void guardar(String clave, String valor) {
        Configuracion conf = new Configuracion(clave, valor);
        configuracionRepository.save(conf);
    }
}
