package sena.jj.com.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import sena.jj.com.config.PaymentGatewayConfig;
import sena.jj.com.dto.DetallesPagoDTO;
import sena.jj.com.dto.RespuestaPagoDTO;
import sena.jj.com.model.Factura;
import sena.jj.com.service.IPaymentGatewayService;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentGatewayServiceImpl implements IPaymentGatewayService {

    @Autowired
    private PaymentGatewayConfig config;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public RespuestaPagoDTO procesarPago(Factura factura, String metodoPago, Object detallesPago) {
        // Crear DTO de pago
        DetallesPagoDTO pagoDTO = new DetallesPagoDTO();
        pagoDTO.setMetodoPago(metodoPago);
        pagoDTO.setMonto(factura.getTotal());
        pagoDTO.setDescripcion("Pago de factura #" + factura.getId());
        
        if (factura.getCliente() != null) {
            pagoDTO.setEmailCliente(factura.getCliente().getEmail());
        }

        // Si es pago con tarjeta, agregar detalles
        if (detallesPago != null && detallesPago instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, String> tarjeta = (java.util.Map<String, String>) detallesPago;
            pagoDTO.setNumeroTarjeta(tarjeta.get("numeroTarjeta"));
            pagoDTO.setFechaVencimiento(tarjeta.get("fechaVencimiento"));
            pagoDTO.setCvv(tarjeta.get("cvv"));
        }

        // En producción, aquí se haría la llamada real a la API del proveedor de pagos
        // Por ahora, simulamos una respuesta exitosa
        return simularPagoExitoso(pagoDTO);
    }

    @Override
    public RespuestaPagoDTO reembolsarPago(String codigoTransaccion, BigDecimal monto) {
        // Simular reembolso exitoso
        RespuestaPagoDTO respuesta = new RespuestaPagoDTO();
        respuesta.setExitoso(true);
        respuesta.setMensaje("Reembolso procesado exitosamente");
        respuesta.setCodigoTransaccion("REFUND_" + UUID.randomUUID().toString());
        respuesta.setFechaProcesamiento(java.time.LocalDateTime.now());
        respuesta.setMonto(monto);
        respuesta.setEstado("REEMBOLSADO");
        return respuesta;
    }

    @Override
    public String verificarEstadoPago(Integer facturaId) {
        // Simular verificación de estado
        return "COMPLETADO";
    }

    private RespuestaPagoDTO simularPagoExitoso(DetallesPagoDTO pagoDTO) {
        RespuestaPagoDTO respuesta = new RespuestaPagoDTO();
        respuesta.setExitoso(true);
        respuesta.setMensaje("Pago procesado exitosamente");
        respuesta.setCodigoTransaccion("TXN_" + UUID.randomUUID().toString());
        respuesta.setFechaProcesamiento(java.time.LocalDateTime.now());
        respuesta.setMonto(pagoDTO.getMonto());
        respuesta.setMetodoPago(pagoDTO.getMetodoPago());
        respuesta.setEstado("COMPLETADO");
        return respuesta;
    }
}
