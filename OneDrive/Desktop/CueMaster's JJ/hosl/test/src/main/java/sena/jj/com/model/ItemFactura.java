package sena.jj.com.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "items_factura")
public class ItemFactura {
    
    private static final int ESCALA_DECIMALES = 2;
    private static final RoundingMode MODO_REDONDEO = RoundingMode.HALF_UP;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id", nullable = false)
    private Factura factura;
    
    @Column(name = "producto_id")
    private Integer productoId;
    
    @Column(nullable = false, length = 200)
    private String descripcion;
    
    @Column(nullable = false)
    private Integer cantidad = 1;
    
    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = ESCALA_DECIMALES)
    private BigDecimal precioUnitario = BigDecimal.ZERO.setScale(ESCALA_DECIMALES, MODO_REDONDEO);
    
    @Column(nullable = false, precision = 12, scale = ESCALA_DECIMALES)
    private BigDecimal total = BigDecimal.ZERO.setScale(ESCALA_DECIMALES, MODO_REDONDEO);
    
    // Métodos de utilidad
    public void calcularTotal() {
        if (cantidad != null && precioUnitario != null) {
            BigDecimal cantidadBD = new BigDecimal(cantidad.toString());
            this.total = precioUnitario.multiply(cantidadBD)
                                   .setScale(ESCALA_DECIMALES, MODO_REDONDEO);
        } else {
            this.total = BigDecimal.ZERO.setScale(ESCALA_DECIMALES, MODO_REDONDEO);
        }
    }
    
    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Factura getFactura() {
        return factura;
    }

    public void setFactura(Factura factura) {
        this.factura = factura;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = (descripcion != null && !descripcion.trim().isEmpty()) ? 
            descripcion.trim() : "Producto sin descripción";
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = (cantidad != null && cantidad > 0) ? cantidad : 1;
        calcularTotal();
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        if (precioUnitario != null && precioUnitario.compareTo(BigDecimal.ZERO) >= 0) {
            this.precioUnitario = precioUnitario.setScale(ESCALA_DECIMALES, MODO_REDONDEO);
        } else {
            this.precioUnitario = BigDecimal.ZERO.setScale(ESCALA_DECIMALES, MODO_REDONDEO);
        }
        calcularTotal();
    }
    
    // Método de conveniencia para establecer el precio unitario desde Double
    public void setPrecioUnitario(Double precio) {
        if (precio != null) {
            setPrecioUnitario(BigDecimal.valueOf(precio));
        } else {
            setPrecioUnitario((BigDecimal) null);
        }
    }

    public BigDecimal getTotal() {
        return total;
    }

    // Método privado para establecer el total, solo para uso interno
    private void setTotal(BigDecimal total) {
        if (total != null && total.compareTo(BigDecimal.ZERO) >= 0) {
            this.total = total.setScale(ESCALA_DECIMALES, MODO_REDONDEO);
        } else {
            this.total = BigDecimal.ZERO.setScale(ESCALA_DECIMALES, MODO_REDONDEO);
        }
    }
}
