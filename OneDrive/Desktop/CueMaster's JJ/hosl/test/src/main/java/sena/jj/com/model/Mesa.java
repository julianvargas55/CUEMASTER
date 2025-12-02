package sena.jj.com.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "mesa")
public class Mesa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String numero;
    private Integer capacidad;
    private String estado;
    private String tipo;

    private LocalDateTime inicioUso;

    @OneToMany(mappedBy = "mesa")
    private List<Reservas> reservas;

    public Mesa() {
        this.estado = "DISPONIBLE";
    }

    // Getters y setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public LocalDateTime getInicioUso() { return inicioUso; }
    public void setInicioUso(LocalDateTime inicioUso) { this.inicioUso = inicioUso; }
    public List<Reservas> getReservas() { return reservas; }
    public void setReservas(List<Reservas> reservas) { this.reservas = reservas; }
}