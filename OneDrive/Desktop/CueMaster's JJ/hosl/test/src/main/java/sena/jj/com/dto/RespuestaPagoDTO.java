package sena.jj.com.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RespuestaPagoDTO {
    private boolean exitoso;
    private String mensaje;
    private String transaccionId;
    private String metodoPago;
    private BigDecimal monto;
    private String fecha;
    private String estado;

    // Getters and Setters
    public boolean isExitoso() {
        return exitoso;
    }

    public void setExitoso(boolean exitoso) {
        this.exitoso = exitoso;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getTransaccionId() {
        return transaccionId;
    }

    public void setTransaccionId(String transaccionId) {
        this.transaccionId = transaccionId;
    }
    
    public void setCodigoTransaccion(String codigoTransaccion) {
        this.transaccionId = codigoTransaccion;
    }
    
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
    
    public void setFechaProcesamiento(LocalDateTime fechaProcesamiento) {
        this.fecha = fechaProcesamiento.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
