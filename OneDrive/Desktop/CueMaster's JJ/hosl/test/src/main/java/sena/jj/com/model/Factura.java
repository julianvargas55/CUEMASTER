package sena.jj.com.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "facturas")
public class Factura {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    
    @ManyToOne
    @JoinColumn(name = "mesa_id", nullable = false)
    private Mesa mesa;
    
    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemFactura> items = new ArrayList<>();
    
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fecha = LocalDateTime.now();
    
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal iva = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    
    @Column(name = "metodo_pago", nullable = false, length = 20)
    private String metodoPago;
    
    @Column(name = "estado_pago", nullable = false, length = 20)
    private String estadoPago;

    // Datos de pago con Stripe (opcional)
    @Column(name = "stripe_session_id")
    private String stripeSessionId;

    @Column(name = "stripe_payment_intent_id")
    private String stripePaymentIntentId;

    @Column(name = "stripe_amount")
    private Long stripeAmount; // monto cobrado en centavos

    @Column(name = "stripe_currency", length = 10)
    private String stripeCurrency;

    @Column(name = "stripe_paid_at")
    private LocalDateTime stripePaidAt;
    
    // Constantes para los métodos de pago
    public static final String METODO_EFECTIVO = "EFECTIVO";
    public static final String METODO_TARJETA_CREDITO = "TARJETA_CREDITO";
    public static final String METODO_TARJETA_DEBITO = "TARJETA_DEBITO";
    public static final String METODO_TRANSFERENCIA = "TRANSFERENCIA";
    
    // Constantes para los estados de pago
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_COMPLETADO = "COMPLETADO";
    public static final String ESTADO_FALLIDO = "FALLIDO";
    public static final String ESTADO_REEMBOLSADO = "REEMBOLSADO";
    
    // Métodos de utilidad
    public void agregarItem(ItemFactura item) {
        items.add(item);
        item.setFactura(this);
        calcularTotales();
    }
    
    public void eliminarItem(ItemFactura item) {
        items.remove(item);
        item.setFactura(null);
        calcularTotales();
    }
    
    public void calcularTotales() {
        // Calcular subtotal sumando los totales de los ítems
        this.subtotal = items.stream()
            .map(ItemFactura::getTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
            
        // Calcular IVA (19% del subtotal)
        this.iva = this.subtotal.multiply(new BigDecimal("0.19"))
                              .setScale(2, RoundingMode.HALF_UP);
                              
        // Calcular total (subtotal + IVA)
        this.total = this.subtotal.add(this.iva)
                               .setScale(2, RoundingMode.HALF_UP);
    }
    
    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public void setMesa(Mesa mesa) {
        this.mesa = mesa;
    }

    public List<ItemFactura> getItems() {
        return items;
    }

    public void setItems(List<ItemFactura> items) {
        this.items = items;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getSubtotal() {
        return subtotal != null ? subtotal : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal != null ? 
            subtotal.setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
    
    // Método de conveniencia para establecer el subtotal desde Double
    public void setSubtotal(Double subtotal) {
        setSubtotal(subtotal != null ? BigDecimal.valueOf(subtotal) : null);
    }

    public BigDecimal getIva() {
        return iva != null ? iva : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public void setIva(BigDecimal iva) {
        this.iva = iva != null ? 
            iva.setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
    
    // Método de conveniencia para establecer el IVA desde Double
    public void setIva(Double iva) {
        setIva(iva != null ? BigDecimal.valueOf(iva) : null);
    }

    public BigDecimal getTotal() {
        return total != null ? total : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public void setTotal(BigDecimal total) {
        this.total = total != null ? 
            total.setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
    
    // Método de conveniencia para establecer el total desde Double
    public void setTotal(Double total) {
        setTotal(total != null ? BigDecimal.valueOf(total) : null);
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        // Validar que el método de pago sea uno de los permitidos
        if (metodoPago != null && !metodoPago.isEmpty()) {
            this.metodoPago = metodoPago;
        } else {
            this.metodoPago = METODO_EFECTIVO; // Valor por defecto
        }
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        // Validar que el estado de pago sea uno de los permitidos
        if (estadoPago != null && !estadoPago.isEmpty()) {
            this.estadoPago = estadoPago;
        } else {
            this.estadoPago = ESTADO_PENDIENTE; // Valor por defecto
        }
    }

    public String getStripeSessionId() {
        return stripeSessionId;
    }

    public void setStripeSessionId(String stripeSessionId) {
        this.stripeSessionId = stripeSessionId;
    }

    public String getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public void setStripePaymentIntentId(String stripePaymentIntentId) {
        this.stripePaymentIntentId = stripePaymentIntentId;
    }

    public Long getStripeAmount() {
        return stripeAmount;
    }

    public void setStripeAmount(Long stripeAmount) {
        this.stripeAmount = stripeAmount;
    }

    public String getStripeCurrency() {
        return stripeCurrency;
    }

    public void setStripeCurrency(String stripeCurrency) {
        this.stripeCurrency = stripeCurrency;
    }

    public LocalDateTime getStripePaidAt() {
        return stripePaidAt;
    }

    public void setStripePaidAt(LocalDateTime stripePaidAt) {
        this.stripePaidAt = stripePaidAt;
    }
}
