package sena.jj.com.service;

public interface IConfiguracionService {

    String getValor(String clave, String valorPorDefecto);

    void guardar(String clave, String valor);
}
