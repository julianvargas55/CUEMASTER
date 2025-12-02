package sena.jj.com.controller;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import sena.jj.com.model.Mesa;
import sena.jj.com.model.Pedido;
import sena.jj.com.model.Producto;
import sena.jj.com.model.Reservas;
import sena.jj.com.model.Usuario;
import sena.jj.com.service.IMesaService;
import sena.jj.com.service.IProductoService;
import sena.jj.com.service.IReservasService;
import sena.jj.com.service.IUsuarioService;
import sena.jj.com.service.IConfiguracionService;
import sena.jj.com.service.PedidoService;

@Controller
@RequestMapping("/administrador")
public class AdministradorController {

    @Autowired
    private IUsuarioService usuarioService;
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private IReservasService reservasService;
    
    @Autowired
    private IProductoService productoService;
    
    @Autowired
    private IMesaService mesaService;

    @Autowired
    private IConfiguracionService configuracionService;

    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        try {
            // Validar sesión y rol de administrador
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            if (usuario == null || !"1".equals(usuario.getRol())) {
                return "redirect:/";
            }
            
            // Cargar datos del dashboard
            cargarDatosDashboard(model, usuario);
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar el dashboard: " + e.getMessage());
            model.addAttribute("pedidos", new ArrayList<>());
        }
        
        return "administrador/administrador";
    }
    
    /**
     * Carga los datos necesarios para el dashboard del administrador
     */
    private void cargarDatosDashboard(Model model, Usuario usuario) {
        try {
            // Cargar usuarios
            List<Usuario> usuarios = usuarioService.findAll();
            model.addAttribute("usuarios", usuarios);
            model.addAttribute("usuario", usuario);
            
            // Cargar pedidos (usando findAll en lugar de obtenerPedidosRecientes)
            List<Pedido> pedidos = pedidoService.findAll();
            model.addAttribute("pedidos", pedidos);
            
            // Cargar estadísticas
            cargarEstadisticas(model, pedidos);
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar datos: " + e.getMessage());
            model.addAttribute("pedidos", new ArrayList<>());
        }
    }
    
    /**
     * Carga las estadísticas del dashboard
     */
    private void cargarEstadisticas(Model model, List<Pedido> pedidos) {
        try {
            // Calcular estadísticas directamente desde la lista de pedidos
            double ingresosDia = pedidos.stream()
                .filter(p -> p.getFechaCreacion() != null && 
                           p.getFechaCreacion().toLocalDate().equals(java.time.LocalDate.now()))
                .mapToDouble(p -> p.getTotal() != null ? p.getTotal() : 0.0)
                .sum();
            
            long pedidosDia = pedidos.stream()
                .filter(p -> p.getFechaCreacion() != null && 
                           p.getFechaCreacion().toLocalDate().equals(java.time.LocalDate.now()))
                .count();
            
            long facturasPendientes = pedidos.stream()
                .filter(p -> p.getEstado() != null && "PENDIENTE".equals(p.getEstado().toUpperCase()))
                .count();
            
            // Usar el servicio de mesas si está disponible, de lo contrario estimar
            int mesasActivas = 0;
            try {
                mesasActivas = mesaService.contarMesasOcupadas();
            } catch (Exception e) {
                // Estimación simple basada en pedidos activos
                mesasActivas = (int) Math.min(pedidosDia, 6); // Máximo 6 mesas
            }
            
            model.addAttribute("ingresosDia", String.format("%.0f", ingresosDia));
            model.addAttribute("pedidosDia", pedidosDia);
            model.addAttribute("facturasPendientes", facturasPendientes);
            model.addAttribute("mesasActivas", mesasActivas);
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al calcular estadísticas: " + e.getMessage());
            // Valores por defecto en caso de error
            model.addAttribute("ingresosDia", 0);
            model.addAttribute("pedidosDia", 0);
            model.addAttribute("facturasPendientes", 0);
            model.addAttribute("mesasActivas", 0);
        }
    }
    
    /**
     * @deprecated Este método ha sido reemplazado por cargarEstadisticas
     */
    @Deprecated
    private void calcularEstadisticas(Model model, List<Pedido> pedidos) {
        cargarEstadisticas(model, pedidos);
    }
    
    // Endpoint para completar pedidos
    @PostMapping("/completar-pedido/{pedidoId}")
    public String completarPedido(@PathVariable Integer pedidoId, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        // Validar que sea administrador
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        
        try {
            // Buscar el pedido por ID
            Pedido pedido = pedidoService.findById(pedidoId);
            
            if (pedido != null) {
                pedido.setEstado("COMPLETADO");
                pedidoService.guardarPedido(pedido);
            }
            
        } catch (Exception e) {
            System.err.println("Error completando pedido: " + e.getMessage());
        }
        
        return "redirect:/administrador";
    }

    @GetMapping("/pedido/{pedidoId}")
    public String verDetallePedido(@PathVariable Integer pedidoId, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        try {
            Pedido pedido = pedidoService.findById(pedidoId);
            if (pedido == null) {
                model.addAttribute("error", "El pedido no existe o ya fue eliminado");
                return "redirect:/administrador";
            }

            model.addAttribute("usuario", usuario);
            model.addAttribute("pedido", pedido);
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar el pedido: " + e.getMessage());
            return "redirect:/administrador";
        }

        return "administrador/detalle-pedido";
    }
    
    // Métodos para redirigir a las páginas index
    @GetMapping("/Billar")
    public String billar(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        
        try {
            // Cargar todas las mesas (más adelante se puede filtrar solo BILLAR si se desea)
            List<Mesa> mesasBillar = mesaService.findAll();
            model.addAttribute("mesas", mesasBillar);

            long mesasDisponibles = mesasBillar.stream()
                .filter(m -> "DISPONIBLE".equalsIgnoreCase(m.getEstado()))
                .count();
            long mesasOcupadas = mesasBillar.stream()
                .filter(m -> "OCUPADA".equalsIgnoreCase(m.getEstado()))
                .count();
            long mesasMantenimiento = mesasBillar.stream()
                .filter(m -> "MANTENIMIENTO".equalsIgnoreCase(m.getEstado()))
                .count();

            model.addAttribute("mesasDisponibles", mesasDisponibles);
            model.addAttribute("mesasOcupadas", mesasOcupadas);
            model.addAttribute("mesasMantenimiento", mesasMantenimiento);
            model.addAttribute("totalMesas", mesasBillar.size());

            long tiempoPromedio = 45;
            long jugadoresActivos = mesasOcupadas * 2;

            model.addAttribute("tiempoPromedio", tiempoPromedio);
            model.addAttribute("jugadoresActivos", jugadoresActivos);

            String precioBillarHora = configuracionService.getValor("precios.billar_hora", "25.00");
            model.addAttribute("precioBillarHora", precioBillarHora);
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar mesas: " + e.getMessage());
            model.addAttribute("mesas", new ArrayList<>());
            model.addAttribute("mesasDisponibles", 0);
            model.addAttribute("mesasOcupadas", 0);
            model.addAttribute("mesasMantenimiento", 0);
            model.addAttribute("totalMesas", 0);
            model.addAttribute("tiempoPromedio", 0);
            model.addAttribute("jugadoresActivos", 0);
            model.addAttribute("precioBillarHora", "25.00");
        }
        
        return "administrador/Billar";
    }
    
    @PostMapping("/billar/nuevo-juego")
    public String iniciarNuevoJuegoBillar(@RequestParam("mesaId") Integer mesaId,
                                          @RequestParam String jugador,
                                          @RequestParam String tipoJuego,
                                          HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        try {
            // Por ahora solo ocupamos la mesa y registramos el inicio de uso.
            // En el futuro se puede persistir jugador y tipo de juego en una entidad de partida.
            mesaService.ocuparMesa(mesaId);
        } catch (Exception e) {
        }

        return "redirect:/administrador/Billar";
    }
    
    @GetMapping("/indextejo")
    public String tejoIndex(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        try {
            // Cargar mesas de tipo TEJO
            List<Mesa> pistasTejo = mesaService.buscarMesasPorTipo("TEJO");
            model.addAttribute("pistas", pistasTejo);

            long pistasOcupadas = pistasTejo.stream()
                .filter(m -> "OCUPADA".equalsIgnoreCase(m.getEstado()))
                .count();

            long canchasDisponibles = pistasTejo.stream()
                .filter(m -> "DISPONIBLE".equalsIgnoreCase(m.getEstado()))
                .count();
            long canchasMantenimiento = pistasTejo.stream()
                .filter(m -> "MANTENIMIENTO".equalsIgnoreCase(m.getEstado()))
                .count();

            model.addAttribute("pistasOcupadas", pistasOcupadas);
            model.addAttribute("totalPistas", pistasTejo.size());
            model.addAttribute("jugadoresActivos", pistasOcupadas * 2);
            model.addAttribute("tiempoPromedio", "45");
            model.addAttribute("ingresosHoy", "$0.00");

            model.addAttribute("canchasActivas", pistasOcupadas);
            model.addAttribute("canchasDisponibles", canchasDisponibles);
            model.addAttribute("canchasMantenimiento", canchasMantenimiento);
            model.addAttribute("totalCanchas", pistasTejo.size());

            // Precio por hora para cálculo de costo en tiempo real
            String precioTejoHora = configuracionService.getValor("precios.tejo_hora", "30.00");
            model.addAttribute("precioTejoHora", precioTejoHora);

        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar pistas de tejo: " + e.getMessage());
            model.addAttribute("pistas", new ArrayList<>());
            model.addAttribute("pistasOcupadas", 0);
            model.addAttribute("totalPistas", 0);
            model.addAttribute("jugadoresActivos", 0);
            model.addAttribute("tiempoPromedio", "0");
            model.addAttribute("ingresosHoy", "$0.00");
            model.addAttribute("canchasActivas", 0);
            model.addAttribute("canchasDisponibles", 0);
            model.addAttribute("canchasMantenimiento", 0);
            model.addAttribute("totalCanchas", 0);
            model.addAttribute("precioTejoHora", "30.00");
        }

        return "administrador/indextejo";
    }
    
    @GetMapping("/indexreservas")
    public String reservasIndex(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        
        try {
            // Cargar todas las reservas
            List<Reservas> todasReservas = reservasService.findAll();
            model.addAttribute("reservas", todasReservas);
            
            // Calcular estadísticas de reservas
            long reservasPendientes = todasReservas.stream()
                .filter(r -> "PENDIENTE".equals(r.getEstado()))
                .count();
            long reservasConfirmadas = todasReservas.stream()
                .filter(r -> "CONFIRMADA".equals(r.getEstado()))
                .count();
            long reservasCanceladas = todasReservas.stream()
                .filter(r -> "CANCELADA".equals(r.getEstado()))
                .count();
            
            model.addAttribute("reservasPendientes", reservasPendientes);
            model.addAttribute("reservasConfirmadas", reservasConfirmadas);
            model.addAttribute("reservasCanceladas", reservasCanceladas);
            model.addAttribute("totalReservas", todasReservas.size());
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reservas: " + e.getMessage());
            model.addAttribute("reservas", new ArrayList<>());
            model.addAttribute("reservasPendientes", 0);
            model.addAttribute("reservasConfirmadas", 0);
            model.addAttribute("reservasCanceladas", 0);
            model.addAttribute("totalReservas", 0);
        }
        
        return "administrador/indexreservas";
    }

    @PostMapping("/reservas/{id}/confirmar")
    public String confirmarReserva(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        Reservas reserva = reservasService.findById(id);
        if (reserva != null) {
            reserva.setEstado("CONFIRMADA");
            reservasService.save(reserva);
        }

        return "redirect:/administrador/indexreservas";
    }

    @PostMapping("/reservas/{id}/cancelar")
    public String cancelarReservaAdmin(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        Reservas reserva = reservasService.findById(id);
        if (reserva != null) {
            reserva.setEstado("CANCELADA");
            reservasService.save(reserva);
        }

        return "redirect:/administrador/indexreservas";
    }
    
    @GetMapping("/indexbolirana")
    public String boliranaIndex(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        try {
            // Cargar mesas de tipo BOLIRANA
            List<Mesa> pistasBolirana = mesaService.buscarMesasPorTipo("BOLIRANA");
            model.addAttribute("pistas", pistasBolirana);

            long pistasOcupadas = pistasBolirana.stream()
                .filter(m -> "OCUPADA".equalsIgnoreCase(m.getEstado()))
                .count();

            long pistasDisponibles = pistasBolirana.stream()
                .filter(m -> "DISPONIBLE".equalsIgnoreCase(m.getEstado()))
                .count();
            long pistasMantenimiento = pistasBolirana.stream()
                .filter(m -> "MANTENIMIENTO".equalsIgnoreCase(m.getEstado()))
                .count();

            model.addAttribute("pistasOcupadas", pistasOcupadas);
            model.addAttribute("totalPistas", pistasBolirana.size());
            model.addAttribute("jugadoresActivos", pistasOcupadas * 2);
            model.addAttribute("tiempoPromedio", "45");
            model.addAttribute("ingresosHoy", "$0.00");

            model.addAttribute("pistasActivas", pistasOcupadas);
            model.addAttribute("pistasDisponibles", pistasDisponibles);
            model.addAttribute("pistasMantenimiento", pistasMantenimiento);

            String precioBoliranaHora = configuracionService.getValor("precios.bolirana_hora", "35.00");
            model.addAttribute("precioBoliranaHora", precioBoliranaHora);

        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar pistas de bolirana: " + e.getMessage());
            model.addAttribute("pistas", new ArrayList<>());
            model.addAttribute("pistasOcupadas", 0);
            model.addAttribute("totalPistas", 0);
            model.addAttribute("jugadoresActivos", 0);
            model.addAttribute("tiempoPromedio", "0");
            model.addAttribute("ingresosHoy", "$0.00");
            model.addAttribute("pistasActivas", 0);
            model.addAttribute("pistasDisponibles", 0);
            model.addAttribute("pistasMantenimiento", 0);
        }

        return "administrador/indexbolirana";
    }

    @PostMapping("/mesas/{id}/ocupar")
    public String ocuparMesaAdmin(@PathVariable Integer id,
                                  @RequestParam String modulo,
                                  HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        try {
            mesaService.ocuparMesa(id);
        } catch (Exception e) {
        }

        return redirigirSegunModulo(modulo);
    }

    @PostMapping("/mesas/{id}/mantenimiento")
    public String marcarMesaMantenimiento(@PathVariable Integer id,
                                          @RequestParam String modulo,
                                          HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        try {
            Mesa mesa = mesaService.buscarPorId(id);
            if (mesa != null) {
                mesa.setEstado("MANTENIMIENTO");
                mesa.setInicioUso(null);
                mesaService.save(mesa);
            }
        } catch (Exception e) {
        }

        return redirigirSegunModulo(modulo);
    }

    @PostMapping("/mesas/crear")
    public String crearMesaAdmin(@RequestParam String numero,
                                 @RequestParam Integer capacidad,
                                 @RequestParam(defaultValue = "BILLAR") String tipo,
                                 @RequestParam(defaultValue = "billar") String modulo,
                                 HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        Mesa mesa = new Mesa();
        mesa.setNumero(numero);
        mesa.setCapacidad(capacidad);
        mesa.setTipo(tipo);
        mesaService.save(mesa);

        return redirigirSegunModulo(modulo);
    }

    @PostMapping("/mesas/{id}/liberar")
    public String liberarMesaAdmin(@PathVariable Integer id,
                                   @RequestParam String modulo,
                                   HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        try {
            mesaService.liberarMesa(id);
        } catch (Exception e) {
        }

        return redirigirSegunModulo(modulo);
    }

    private String redirigirSegunModulo(String modulo) {
        if ("billar".equalsIgnoreCase(modulo)) {
            return "redirect:/administrador/Billar";
        } else if ("bolirana".equalsIgnoreCase(modulo)) {
            return "redirect:/administrador/indexbolirana";
        } else if ("tejo".equalsIgnoreCase(modulo)) {
            return "redirect:/administrador/indextejo";
        }
        return "redirect:/administrador";
    }
    
    @GetMapping("/indexinventario")
    public String inventarioIndex(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        
        try {
            // Cargar todos los productos
            List<Producto> todosProductos = productoService.findAll();
            model.addAttribute("productos", todosProductos);

            // Objeto vacío para el formulario de creación/edición
            if (!model.containsAttribute("producto")) {
                model.addAttribute("producto", new Producto());
            }
            
            // Calcular estadísticas de inventario
            long productosActivos = todosProductos.stream()
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .count();
            long productosInactivos = todosProductos.stream()
                .filter(p -> Boolean.FALSE.equals(p.getActivo()))
                .count();
            long productosBajoStock = todosProductos.stream()
                .filter(p -> p.getStock() != null && p.getStock() < 10)
                .count();
            
            // Calcular valor total del inventario
            double valorTotalInventario = todosProductos.stream()
                .filter(p -> p.getPrecio() != null && p.getStock() != null)
                .mapToDouble(p -> p.getPrecio() * p.getStock())
                .sum();
            
            model.addAttribute("productosActivos", productosActivos);
            model.addAttribute("productosInactivos", productosInactivos);
            model.addAttribute("productosBajoStock", productosBajoStock);
            model.addAttribute("valorTotalInventario", String.format("%.0f", valorTotalInventario));
            model.addAttribute("totalProductos", todosProductos.size());
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar inventario: " + e.getMessage());
            model.addAttribute("productos", new ArrayList<>());
            model.addAttribute("productosActivos", 0);
            model.addAttribute("productosInactivos", 0);
            model.addAttribute("productosBajoStock", 0);
            model.addAttribute("valorTotalInventario", "0");
            model.addAttribute("totalProductos", 0);
        }
        
        return "administrador/indexinventario";
    }

    @PostMapping("/inventario/producto/guardar")
    public String guardarProducto(HttpSession session,
                                  @RequestParam(required = false) Integer id,
                                  @RequestParam String nombre,
                                  @RequestParam(required = false) String descripcion,
                                  @RequestParam(required = false) String categoria,
                                  @RequestParam Double precio,
                                  @RequestParam(required = false) Integer stock,
                                  @RequestParam(defaultValue = "false") boolean activo,
                                  @RequestParam(name = "imagenFile", required = false) MultipartFile imagenFile) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        Producto producto;
        if (id != null) {
            // Edición: buscar existente o crear nuevo si no se encuentra
            producto = productoService.findAll().stream()
                .filter(p -> p.getId() != null && p.getId().equals(id))
                .findFirst()
                .orElse(new Producto());
            producto.setId(id);
        } else {
            producto = new Producto();
        }

        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setCategoria(categoria);

        // Asegurar que el precio y el stock tengan valores válidos, incluso si llegan nulos o vacíos
        producto.setPrecio(precio != null ? precio : 0.0);
        producto.setStock(stock != null ? stock : 0);
        producto.setActivo(activo);

        // Manejo de imagen si se sube un archivo
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String uploadsDir = System.getProperty("user.dir") + "/uploads/productos";
                Path uploadsPath = Paths.get(uploadsDir);
                if (!Files.exists(uploadsPath)) {
                    Files.createDirectories(uploadsPath);
                }

                String extension = "";
                String originalName = imagenFile.getOriginalFilename();
                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(originalName.lastIndexOf('.'));
                }

                String fileName = UUID.randomUUID().toString() + extension;
                Path filePath = uploadsPath.resolve(fileName);
                imagenFile.transferTo(filePath.toFile());

                producto.setImagen(fileName);
            } catch (IOException e) {
                // Si falla la imagen, se guarda el producto sin imagen
            }
        }

        productoService.save(producto);

        return "redirect:/administrador/indexinventario";
    }

    @PostMapping("/inventario/producto/{id}/toggle-activo")
    public String toggleProductoActivo(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        productoService.findAll().stream()
            .filter(p -> p.getId() != null && p.getId().equals(id))
            .findFirst()
            .ifPresent(p -> {
                p.setActivo(Boolean.FALSE.equals(p.getActivo()) || p.getActivo() == null);
                productoService.save(p);
            });

        return "redirect:/administrador/indexinventario";
    }

    @PostMapping("/inventario/producto/{id}/eliminar")
    public String eliminarProducto(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        try {
            productoService.deleteById(id);
        } catch (Exception e) {
            // En un futuro se puede manejar con mensajes de error en el modelo
        }

        return "redirect:/administrador/indexinventario";
    }
    
    @GetMapping("/indexreportes")
    public String reportesIndex(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        
        try {
            // Cargar todos los pedidos para generar reportes
            List<Pedido> todosLosPedidos = pedidoService.findAll();
            
            // Calcular estadísticas del día con validaciones de null
            Double ingresosHoy = todosLosPedidos.stream()
                .filter(p -> p.getFechaCreacion() != null &&
                             p.getTotal() != null &&
                             p.getFechaCreacion().toLocalDate().equals(java.time.LocalDate.now()))
                .mapToDouble(Pedido::getTotal)
                .sum();
            
            long clientesHoy = todosLosPedidos.stream()
                .filter(p -> p.getFechaCreacion() != null &&
                             p.getFechaCreacion().toLocalDate().equals(java.time.LocalDate.now()))
                .count();
            
            long partidasHoy = todosLosPedidos.stream()
                .filter(p -> p.getFechaCreacion() != null &&
                             p.getFechaCreacion().toLocalDate().equals(java.time.LocalDate.now()))
                .count();
            
            // Calcular ocupación (basado en mesas disponibles)
            List<Mesa> todasMesas = mesaService.findAll();
            long mesasOcupadas = todasMesas.stream()
                .filter(m -> "OCUPADA".equals(m.getEstado()))
                .count();
            
            double ocupacionHoy = todasMesas.isEmpty() ? 0.0 : (double) mesasOcupadas / todasMesas.size() * 100;
            
            // Total acumulado de todos los pedidos pagados (histórico)
            Double totalPagadoHistorico = todosLosPedidos.stream()
                .filter(p -> p.getEstado() != null && "PAGADO".equalsIgnoreCase(p.getEstado()))
                .filter(p -> p.getTotal() != null)
                .mapToDouble(Pedido::getTotal)
                .sum();

            model.addAttribute("ingresosHoy", ingresosHoy);
            model.addAttribute("clientesHoy", clientesHoy);
            model.addAttribute("partidasHoy", partidasHoy);
            model.addAttribute("ocupacionHoy", ocupacionHoy);
            model.addAttribute("totalPagadoHistorico", totalPagadoHistorico);

            // Preparar lista de pedidos de hoy para la tabla detallada
            List<Pedido> pedidosHoy = todosLosPedidos.stream()
                .filter(p -> p.getFechaCreacion() != null &&
                             p.getFechaCreacion().toLocalDate().equals(java.time.LocalDate.now()))
                .toList();
            model.addAttribute("pedidosHoy", pedidosHoy);

            // Calcular resumen de productos vendidos hoy
            List<ResumenProductoDia> resumenProductosHoy = calcularResumenProductosDia(pedidosHoy);
            model.addAttribute("resumenProductosHoy", resumenProductosHoy);
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reportes: " + e.getMessage());
            model.addAttribute("ingresosHoy", 0.0);
            model.addAttribute("clientesHoy", 0);
            model.addAttribute("partidasHoy", 0);
            model.addAttribute("ocupacionHoy", 0.0);
            model.addAttribute("pedidosHoy", new java.util.ArrayList<>());
            model.addAttribute("resumenProductosHoy", new java.util.ArrayList<>());
        }
        
        return "administrador/indexreportes";
    }

    // ===================== Resumen diario de productos =====================

    private List<ResumenProductoDia> calcularResumenProductosDia(List<Pedido> pedidosHoy) {
        Map<String, ResumenProductoDia> mapa = new HashMap<>();

        if (pedidosHoy == null) {
            return new ArrayList<>();
        }

        Pattern nombrePattern = Pattern.compile("\"nombre\"\\s*:\\s*\"([^\"]+)\"");
        Pattern precioPattern = Pattern.compile("\"precio\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");

        for (Pedido pedido : pedidosHoy) {
            String data = pedido.getProductos();
            if (data == null) continue;

            try {
                Matcher mNombre = nombrePattern.matcher(data);
                Matcher mPrecio = precioPattern.matcher(data);

                while (mNombre.find() && mPrecio.find()) {
                    String nombre = mNombre.group(1);
                    double precio = Double.parseDouble(mPrecio.group(1));

                    ResumenProductoDia resumen = mapa.getOrDefault(nombre, new ResumenProductoDia(nombre));
                    resumen.incrementar(1, precio);
                    mapa.put(nombre, resumen);
                }
            } catch (Exception ignored) {
                // Si falla el parseo de un pedido, continuamos con los demás
            }
        }

        return new ArrayList<>(mapa.values());
    }

    public static class ResumenProductoDia {
        private String nombre;
        private int cantidad;
        private double total;

        public ResumenProductoDia(String nombre) {
            this.nombre = nombre;
            this.cantidad = 0;
            this.total = 0.0;
        }

        public void incrementar(int cantidad, double importe) {
            this.cantidad += cantidad;
            this.total += importe;
        }

        public String getNombre() { return nombre; }
        public int getCantidad() { return cantidad; }
        public double getTotal() { return total; }
    }
    
    @GetMapping("/indexconfiguracion")
    public String configuracionIndex(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);

        try {
            // Cargar solo usuarios normales (rol = "2"), excluyendo administradores
            List<Usuario> todos = usuarioService.findAll();
            List<Usuario> usuarios = new ArrayList<>();
            if (todos != null) {
                for (Usuario u : todos) {
                    if (u != null && "2".equals(u.getRol())) {
                        usuarios.add(u);
                    }
                }
            }

            model.addAttribute("usuarios", usuarios);

            // === Configuración: cargar valores para las pestañas ===
            // General
            model.addAttribute("confNombreNegocio", configuracionService.getValor("general.nombre_negocio", "JJ Sports Center"));
            model.addAttribute("confTelefono", configuracionService.getValor("general.telefono", "+57 321 456 7890"));
            model.addAttribute("confDireccion", configuracionService.getValor("general.direccion", "Cra 45 #123-45, Bogotá"));
            model.addAttribute("confEmail", configuracionService.getValor("general.email", "info@jjsports.com"));
            model.addAttribute("confModoMantenimiento", configuracionService.getValor("general.modo_mantenimiento", "false"));
            model.addAttribute("confNotificacionesEmail", configuracionService.getValor("general.notificaciones_email", "true"));

            // Precios
            model.addAttribute("confPrecioBillar", configuracionService.getValor("precios.billar_hora", "25.00"));
            model.addAttribute("confPrecioTejo", configuracionService.getValor("precios.tejo_hora", "30.00"));
            model.addAttribute("confPrecioBolirana", configuracionService.getValor("precios.bolirana_hora", "35.00"));
            model.addAttribute("confIva", configuracionService.getValor("precios.iva", "19"));
            model.addAttribute("confDescuentoFidelidad", configuracionService.getValor("precios.descuento_fidelidad", "true"));

            // Sistema
            model.addAttribute("confRespaldoAutomatico", configuracionService.getValor("sistema.respaldo_automatico", "true"));
            model.addAttribute("confRegistroActividad", configuracionService.getValor("sistema.registro_actividad", "true"));
            model.addAttribute("confModoDebug", configuracionService.getValor("sistema.modo_debug", "false"));
            model.addAttribute("confTiempoSesion", configuracionService.getValor("sistema.tiempo_sesion", "120"));
        } catch (Exception e) {
            model.addAttribute("usuarios", new ArrayList<>());
            model.addAttribute("error", "Error al cargar usuarios: " + e.getMessage());
        }

        return "administrador/indexconfiguracion";
    }

    @PostMapping("/config/general")
    public String guardarConfigGeneral(HttpSession session,
                                       @RequestParam String nombreNegocio,
                                       @RequestParam String telefono,
                                       @RequestParam String direccion,
                                       @RequestParam String email,
                                       @RequestParam(name = "modoMantenimiento", required = false) String modoMantenimiento,
                                       @RequestParam(name = "notificacionesEmail", required = false) String notificacionesEmail) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        configuracionService.guardar("general.nombre_negocio", nombreNegocio);
        configuracionService.guardar("general.telefono", telefono);
        configuracionService.guardar("general.direccion", direccion);
        configuracionService.guardar("general.email", email);
        configuracionService.guardar("general.modo_mantenimiento", modoMantenimiento != null ? "true" : "false");
        configuracionService.guardar("general.notificaciones_email", notificacionesEmail != null ? "true" : "false");

        return "redirect:/administrador/indexconfiguracion#general";
    }

    @PostMapping("/config/precios")
    public String guardarConfigPrecios(HttpSession session,
                                       @RequestParam String precioBillar,
                                       @RequestParam String precioTejo,
                                       @RequestParam String precioBolirana,
                                       @RequestParam String iva,
                                       @RequestParam(name = "descuentoFidelidad", required = false) String descuentoFidelidad) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        configuracionService.guardar("precios.billar_hora", precioBillar);
        configuracionService.guardar("precios.tejo_hora", precioTejo);
        configuracionService.guardar("precios.bolirana_hora", precioBolirana);
        configuracionService.guardar("precios.iva", iva);
        configuracionService.guardar("precios.descuento_fidelidad", descuentoFidelidad != null ? "true" : "false");

        return "redirect:/administrador/indexconfiguracion#precios";
    }

    @PostMapping("/config/sistema")
    public String guardarConfigSistema(HttpSession session,
                                       @RequestParam(name = "respaldoAutomatico", required = false) String respaldoAutomatico,
                                       @RequestParam(name = "registroActividad", required = false) String registroActividad,
                                       @RequestParam(name = "modoDebug", required = false) String modoDebug,
                                       @RequestParam String tiempoSesion) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"1".equals(usuario.getRol())) {
            return "redirect:/";
        }

        configuracionService.guardar("sistema.respaldo_automatico", respaldoAutomatico != null ? "true" : "false");
        configuracionService.guardar("sistema.registro_actividad", registroActividad != null ? "true" : "false");
        configuracionService.guardar("sistema.modo_debug", modoDebug != null ? "true" : "false");
        configuracionService.guardar("sistema.tiempo_sesion", tiempoSesion);

        return "redirect:/administrador/indexconfiguracion#sistema";
    }

    @PostMapping("/usuarios/{id}/actualizar")
    public String actualizarUsuarioDesdeAdmin(@PathVariable Long id,
                                              @RequestParam(required = false) String tipoCliente,
                                              @RequestParam(required = false) String rol,
                                              HttpSession session) {
        Usuario admin = (Usuario) session.getAttribute("usuario");
        if (admin == null || !"1".equals(admin.getRol())) {
            return "redirect:/";
        }

        usuarioService.findById(id).ifPresent(usuario -> {
            // Actualizar siempre el tipo de cliente: si viene vacío, se interpreta como "sin beneficio"
            if (tipoCliente != null) {
                if (tipoCliente.isBlank()) {
                    usuario.setTipoCliente(null);
                } else {
                    usuario.setTipoCliente(tipoCliente);
                }
            }
            if (rol != null && !rol.isBlank()) {
                usuario.setRol(rol);
            }
            usuarioService.save(usuario);
        });

        return "redirect:/administrador/indexconfiguracion#usuarios";
    }
}