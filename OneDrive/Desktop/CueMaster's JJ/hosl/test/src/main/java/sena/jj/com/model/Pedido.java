package sena.jj.com.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String productos; // JSON con los productos del carrito
    private Double total;
    private String estado;
    private LocalDateTime fechaCreacion;
    
    // Datos de pago con Stripe
    private String stripeSessionId;
    private String stripePaymentIntentId;
    private Long stripeAmount; // monto cobrado en centavos
    private String stripeCurrency;
    private LocalDateTime stripePaidAt;
    
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    
    // Constructor
    public Pedido() {
        this.estado = "PENDIENTE";
        this.fechaCreacion = LocalDateTime.now();
    }
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getProductos() { return productos; }
    public void setProductos(String productos) { this.productos = productos; }
    
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getStripeSessionId() { return stripeSessionId; }
    public void setStripeSessionId(String stripeSessionId) { this.stripeSessionId = stripeSessionId; }

    public String getStripePaymentIntentId() { return stripePaymentIntentId; }
    public void setStripePaymentIntentId(String stripePaymentIntentId) { this.stripePaymentIntentId = stripePaymentIntentId; }

    public Long getStripeAmount() { return stripeAmount; }
    public void setStripeAmount(Long stripeAmount) { this.stripeAmount = stripeAmount; }

    public String getStripeCurrency() { return stripeCurrency; }
    public void setStripeCurrency(String stripeCurrency) { this.stripeCurrency = stripeCurrency; }

    public LocalDateTime getStripePaidAt() { return stripePaidAt; }
    public void setStripePaidAt(LocalDateTime stripePaidAt) { this.stripePaidAt = stripePaidAt; }
}