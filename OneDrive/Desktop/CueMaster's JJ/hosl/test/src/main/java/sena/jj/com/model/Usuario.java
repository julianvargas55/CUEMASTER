package sena.jj.com.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String nombre;
    private String email;
    private String password;
    private String rol;
    private Boolean activo;

    @Column(name = "fecha_registro")
    private java.time.LocalDateTime fechaRegistro;

    private String resetToken;
    private java.time.LocalDateTime resetTokenExpiration;

    // Datos de perfil adicionales
    private String telefono;
    private String direccion;
    private String fotoPerfil; // Ruta o URL de la imagen de perfil

    // Clasificación de cliente (NUEVO, FRECUENTE, VIP, etc.)
    private String tipoCliente;

    @OneToMany(mappedBy = "usuario")
    private List<Pedido> pedidos;
    
    public Usuario() {
        this.activo = true;
        this.rol = "2"; // Default role as "2"
        this.fechaRegistro = java.time.LocalDateTime.now();
    }
    
    // Constructor para registro fácil
    public Usuario(String nombre, String email, String password) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.activo = true;
        this.rol = "2"; // Default role as "2"
        this.fechaRegistro = java.time.LocalDateTime.now();
    }
    
    // Getters y setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public java.time.LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(java.time.LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }

    public java.time.LocalDateTime getResetTokenExpiration() { return resetTokenExpiration; }
    public void setResetTokenExpiration(java.time.LocalDateTime resetTokenExpiration) { this.resetTokenExpiration = resetTokenExpiration; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }

    public String getTipoCliente() { return tipoCliente; }
    public void setTipoCliente(String tipoCliente) { this.tipoCliente = tipoCliente; }

    public List<Pedido> getPedidos() { return pedidos; }
    public void setPedidos(List<Pedido> pedidos) { this.pedidos = pedidos; }
}