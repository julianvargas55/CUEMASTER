package sena.jj.com.service;

import sena.jj.com.model.Factura;
import sena.jj.com.dto.RespuestaPagoDTO;

public interface IPaymentGatewayService {
    
    /**
     * Procesa un pago a través de la pasarela de pagos
     * @param factura La factura a pagar
     * @param metodoPago Método de pago a utilizar
     * @param detallesPago Detalles adicionales del pago (como tarjeta de crédito, etc.)
     * @return RespuestaPagoDTO con el resultado del pago
     */
    RespuestaPagoDTO procesarPago(Factura factura, String metodoPago, Object detallesPago);
    
    /**
     * Reembolsa un pago previamente realizado
     * @param transaccionId ID de la transacción a reembolsar
     * @param monto Monto a reembolsar
     * @return RespuestaPagoDTO con el resultado del reembolso
     */
    RespuestaPagoDTO reembolsarPago(String transaccionId, java.math.BigDecimal monto);
    
    /**
     * Verifica el estado de un pago
     * @param facturaId ID de la factura a verificar
     * @return Estado actual del pago (PENDIENTE, COMPLETADO, RECHAZADO, etc.)
     */
    String verificarEstadoPago(Integer facturaId);
}
