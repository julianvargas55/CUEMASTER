package sena.jj.com.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import sena.jj.com.model.Usuario;
import sena.jj.com.model.Pedido;
import sena.jj.com.model.Factura;
import sena.jj.com.model.Cliente;
import sena.jj.com.model.Producto;
import sena.jj.com.model.Reservas;
import sena.jj.com.model.Mesa;
import sena.jj.com.service.PedidoService;
import sena.jj.com.service.IUsuarioService;
import sena.jj.com.service.IProductoService;
import sena.jj.com.service.IReservasService;
import sena.jj.com.service.IClienteService;
import sena.jj.com.service.IMesaService;
import sena.jj.com.service.IFacturaService;
import sena.jj.com.service.IPaymentGatewayService;
import sena.jj.com.service.StripeCheckoutService;
import sena.jj.com.service.EmailService;
import sena.jj.com.dto.TarjetaCreditoDTO;
import sena.jj.com.dto.PagoPSEDTO;
import sena.jj.com.dto.RespuestaPagoDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import java.time.Duration;
import java.time.LocalDateTime;

import com.stripe.model.checkout.Session;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private EmailService emailService;
    
    @Autowired
    private IPaymentGatewayService paymentGatewayService;

    @Autowired
    private StripeCheckoutService stripeCheckoutService;

    @Autowired
    private IProductoService productoService;

    @Autowired
    private IReservasService reservasService;

    @Autowired
    private IClienteService clienteService;

    @Autowired
    private IMesaService mesaService;

    @Autowired
    private sena.jj.com.service.IConfiguracionService configuracionService;

    @Autowired
    private IFacturaService facturaService;

    @GetMapping("/mis-pedidos")
    public String misPedidos(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        // Lógica de beneficios por tiempo de registro:
        // >= 1 min  -> VIP
        // >= 3 min  -> PREMIUM
        // >= 5 min  -> ELITE
        try {
            if (usuario.getFechaRegistro() != null) {
                java.time.Duration diff = java.time.Duration.between(usuario.getFechaRegistro(), java.time.LocalDateTime.now());
                long minutos = diff.toMinutes();

                String tipoActual = usuario.getTipoCliente();

                // Prioridad de mayor a menor nivel para evitar saltos raros
                if (minutos >= 5 && (tipoActual == null || !"ELITE".equalsIgnoreCase(tipoActual))) {
                    usuario.setTipoCliente("ELITE");
                    usuarioService.save(usuario);
                    session.setAttribute("usuario", usuario);
                    try {
                        emailService.enviarCorreoClienteElite(usuario.getEmail(), usuario.getNombre());
                    } catch (Exception e) {
                        System.err.println("Error enviando correo ELITE: " + e.getMessage());
                    }
                } else if (minutos >= 3 && (tipoActual == null || (!"PREMIUM".equalsIgnoreCase(tipoActual) && !"ELITE".equalsIgnoreCase(tipoActual)))) {
                    usuario.setTipoCliente("PREMIUM");
                    usuarioService.save(usuario);
                    session.setAttribute("usuario", usuario);
                    try {
                        emailService.enviarCorreoClientePremium(usuario.getEmail(), usuario.getNombre());
                    } catch (Exception e) {
                        System.err.println("Error enviando correo PREMIUM: " + e.getMessage());
                    }
                } else if (minutos >= 1 && (tipoActual == null || (!"VIP".equalsIgnoreCase(tipoActual) && !"PREMIUM".equalsIgnoreCase(tipoActual) && !"ELITE".equalsIgnoreCase(tipoActual)))) {
                    usuario.setTipoCliente("VIP");
                    usuarioService.save(usuario);
                    session.setAttribute("usuario", usuario);
                    try {
                        emailService.enviarCorreoClienteVIP(usuario.getEmail(), usuario.getNombre());
                    } catch (Exception e) {
                        System.err.println("Error enviando correo VIP: " + e.getMessage());
                    }
                }
            }
        } catch (Exception ignored) {}

        // Cargar pedidos del usuario, catálogo de productos activos, reservas y mesas disponibles
        try {
            List<Pedido> pedidosUsuario = pedidoService.findByUsuarioId(usuario.getId());
            model.addAttribute("pedidos", pedidosUsuario);
            model.addAttribute("usuario", usuario);
            List<Producto> productosActivos = productoService.findActivos();
            model.addAttribute("productos", productosActivos);

            // Cargar reservas del usuario (si existe cliente asociado)
            Cliente cliente = obtenerOcrearClienteDesdeUsuario(usuario);
            List<Reservas> reservasUsuario = reservasService.findByClienteId(cliente.getId());
            model.addAttribute("reservasUsuario", reservasUsuario);

            // Cargar mesas disponibles (todas) para la sección de juegos en tiempo real
            List<Mesa> mesasDisponibles = mesaService.buscarMesasPorEstado("DISPONIBLE");
            model.addAttribute("mesasJuegos", mesasDisponibles);

            // Mesa en uso por el usuario (si existe en sesión)
            Object mesaEnUsoIdObj = session.getAttribute("mesaEnUsoId");
            if (mesaEnUsoIdObj instanceof Integer) {
                Integer mesaEnUsoId = (Integer) mesaEnUsoIdObj;
                Mesa mesaEnUso = mesaService.buscarPorId(mesaEnUsoId);
                if (mesaEnUso != null && "OCUPADA".equalsIgnoreCase(mesaEnUso.getEstado())) {
                    model.addAttribute("mesaEnUso", mesaEnUso);

                    // Precio por hora según tipo de juego
                    String clavePrecio = "precios.billar_hora";
                    String valorPorDefecto = "25.00";
                    if ("TEJO".equalsIgnoreCase(mesaEnUso.getTipo())) {
                        clavePrecio = "precios.tejo_hora";
                        valorPorDefecto = "30.00";
                    } else if ("BOLIRANA".equalsIgnoreCase(mesaEnUso.getTipo())) {
                        clavePrecio = "precios.bolirana_hora";
                        valorPorDefecto = "35.00";
                    }
                    String precioHora = configuracionService.getValor(clavePrecio, valorPorDefecto);
                    model.addAttribute("precioMesaHora", precioHora);
                } else {
                    // Limpiar si ya no está ocupada
                    session.removeAttribute("mesaEnUsoId");
                }
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar pedidos: " + e.getMessage());
            model.addAttribute("pedidos", new ArrayList<>());
            model.addAttribute("productos", new ArrayList<>());
            model.addAttribute("reservasUsuario", new ArrayList<>());
        }

        return "usuario/Usuario"; // Mantiene la misma vista
    }

    // MÉTODO MEJORADO: Procesar pedido desde el carrito
    @PostMapping("/procesar-pedido")
    public String procesarPedido(@RequestParam String pedidoData,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes,
                                 HttpServletRequest request) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            // Parsear el JSON del carrito
            Double totalCalculado = calcularTotalDesdeJSON(pedidoData);
            
            // Crear nuevo pedido
            Pedido pedido = new Pedido();
            pedido.setUsuario(usuario);
            pedido.setProductos(pedidoData); // Guarda el JSON del carrito
            pedido.setTotal(totalCalculado);
            pedido.setEstado("PENDIENTE");
            
            // Guardar en base de datos
            Pedido pedidoGuardado = pedidoService.guardarPedido(pedido);

            try {
                long amountInCents = Math.round(pedidoGuardado.getTotal() * 100);
                String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
                String successUrl = baseUrl + "/usuario/stripe/success?pedidoId=" + pedidoGuardado.getId() + "&session_id={CHECKOUT_SESSION_ID}";
                String cancelUrl = baseUrl + "/usuario/stripe/cancel?pedidoId=" + pedidoGuardado.getId();

                com.stripe.model.checkout.Session sessionStripe =
                        stripeCheckoutService.crearSesionCheckout(
                                amountInCents,
                                "cop",
                                "Pago pedido #" + pedidoGuardado.getId(),
                                successUrl,
                                cancelUrl
                        );

                // Redirigir directamente al Checkout de Stripe
                return "redirect:" + sessionStripe.getUrl();
            } catch (IllegalStateException e) {
                // Si falta la clave de Stripe, volvemos al flujo normal con mensaje claro
                redirectAttributes.addFlashAttribute("error", e.getMessage());
                return "redirect:/usuario/mis-pedidos";
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "Pedido creado pero hubo un error al iniciar el pago con Stripe: " + e.getMessage());
                return "redirect:/usuario/mis-pedidos";
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al procesar el pedido: " + e.getMessage());
            return "redirect:/usuario/mis-pedidos#reservas-section";
        }
    }

    @GetMapping("/perfil")
    public String perfilUsuario(HttpSession session, Model model) {
        Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
        if (usuarioSesion == null) {
            return "redirect:/";
        }

        try {
            // Refrescar datos desde BD por si han cambiado
            Usuario usuario = usuarioService.findById(usuarioSesion.getId().longValue())
                    .orElse(usuarioSesion);
            model.addAttribute("usuario", usuario);
        } catch (Exception e) {
            model.addAttribute("usuario", usuarioSesion);
        }

        return "usuario/perfil";
    }

    @PostMapping("/perfil")
    public String actualizarPerfil(@RequestParam(required = false) String nombre,
                                   @RequestParam(required = false) String telefono,
                                   @RequestParam(required = false) String direccion,
                                   @RequestParam(required = false) MultipartFile fotoPerfil,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
        if (usuarioSesion == null) {
            return "redirect:/";
        }

        try {
            Usuario usuario = usuarioService.findById(usuarioSesion.getId().longValue())
                    .orElse(usuarioSesion);

            if (nombre != null && !nombre.isBlank()) {
                usuario.setNombre(nombre.trim());
            }
            if (telefono != null && !telefono.isBlank()) {
                usuario.setTelefono(telefono.trim());
            }
            if (direccion != null && !direccion.isBlank()) {
                usuario.setDireccion(direccion.trim());
            }

            // Manejo de foto de perfil
            if (fotoPerfil != null && !fotoPerfil.isEmpty()) {
                try {
                    // Guardar en la misma carpeta que expone WebConfig:
                    // WebConfig mapea /uploads/** -> file:{user.dir}/uploads/
                    // Aquí usamos {user.dir}/uploads/perfiles
                    String projectDir = System.getProperty("user.dir");
                    java.nio.file.Path uploadDir = java.nio.file.Paths.get(
                            projectDir,
                            "uploads", "perfiles");
                    java.nio.file.Files.createDirectories(uploadDir);

                    String originalFilename = fotoPerfil.getOriginalFilename();
                    String extension = "";
                    if (originalFilename != null && originalFilename.contains(".")) {
                        extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
                    }
                    String fileName = "perfil_" + usuario.getId() + "_" + System.currentTimeMillis() + extension;
                    java.nio.file.Path destino = uploadDir.resolve(fileName);
                    fotoPerfil.transferTo(destino.toFile());

                    // Guardamos ruta relativa para usar en las vistas (/uploads/...)
                    String rutaRelativa = "/uploads/perfiles/" + fileName;
                    usuario.setFotoPerfil(rutaRelativa);
                } catch (Exception e) {
                    redirectAttributes.addFlashAttribute("error", "Error al guardar la foto de perfil: " + e.getMessage());
                }
            }

            usuarioService.save(usuario);
            // Actualizar datos en la sesión
            session.setAttribute("usuario", usuario);
            redirectAttributes.addFlashAttribute("exito", "Perfil actualizado correctamente.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el perfil: " + e.getMessage());
        }

        return "redirect:/usuario/perfil";
    }
    
    // ENDPOINTS DE PASARELA DE PAGO
    
    @GetMapping("/pasarela-pago")
    public String pasarelaPago(@RequestParam Integer pedidoId, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }
        
        try {
            Pedido pedido = pedidoService.findById(pedidoId);
            if (pedido == null) {
                model.addAttribute("error", "El pedido no existe o ya fue eliminado");
                return "redirect:/usuario/mis-pedidos";
            }
            if (pedido.getUsuario() == null || !pedido.getUsuario().getId().equals(usuario.getId())) {
                model.addAttribute("error", "No tienes permiso para pagar este pedido");
                return "redirect:/usuario/mis-pedidos";
            }
            
            model.addAttribute("pedido", pedido);
            model.addAttribute("usuario", usuario);
            return "usuario/pasarela-pago";
        } catch (Exception e) {
            model.addAttribute("error", "Error cargando pedido: " + e.getMessage());
            return "redirect:/usuario/mis-pedidos";
        }
    }

    // ===================== STRIPE CHECKOUT =====================

    @PostMapping("/stripe/checkout")
    @ResponseBody
    public Map<String, Object> crearSesionStripe(@RequestParam Integer pedidoId,
                                                 HttpSession session,
                                                 HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            response.put("error", "Usuario no autenticado");
            return response;
        }

        try {
            Pedido pedido = pedidoService.findById(pedidoId);
            if (pedido == null) {
                response.put("error", "El pedido no existe o ya fue eliminado");
                return response;
            }
            if (pedido.getUsuario() == null || !pedido.getUsuario().getId().equals(usuario.getId())) {
                response.put("error", "No tienes permiso para pagar este pedido");
                return response;
            }

            long amountInCents = Math.round(pedido.getTotal() * 100);

            String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
            String successUrl = baseUrl + "/usuario/stripe/success?pedidoId=" + pedido.getId() + "&session_id={CHECKOUT_SESSION_ID}";
            String cancelUrl = baseUrl + "/usuario/stripe/cancel?pedidoId=" + pedido.getId();

            com.stripe.model.checkout.Session sessionStripe =
                    stripeCheckoutService.crearSesionCheckout(
                            amountInCents,
                            "cop",
                            "Pago pedido #" + pedido.getId(),
                            successUrl,
                            cancelUrl
                    );

            response.put("url", sessionStripe.getUrl());
            return response;
        } catch (IllegalStateException e) {
            response.put("error", e.getMessage());
            return response;
        } catch (Exception e) {
            response.put("error", "Error al crear sesión de pago con Stripe: " + e.getMessage());
            return response;
        }
    }

    @GetMapping("/stripe/success")
    public String stripeSuccess(@RequestParam Integer pedidoId,
                                @RequestParam(name = "session_id", required = false) String stripeSessionId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            Pedido pedido = pedidoService.findById(pedidoId);
            if (pedido == null) {
                redirectAttributes.addFlashAttribute("error", "El pedido no existe o ya fue eliminado");
                return "redirect:/usuario/mis-pedidos";
            }
            if (pedido.getUsuario() == null || !pedido.getUsuario().getId().equals(usuario.getId())) {
                redirectAttributes.addFlashAttribute("error", "No tienes permiso para ver este pago");
                return "redirect:/usuario/mis-pedidos";
            }

            // Si tenemos session_id, leemos datos de Stripe y los guardamos en el pedido
            if (stripeSessionId != null && !stripeSessionId.isBlank()) {
                try {
                    Session stripeSession = Session.retrieve(stripeSessionId);
                    pedido.setStripeSessionId(stripeSession.getId());
                    if (stripeSession.getPaymentIntent() != null) {
                        pedido.setStripePaymentIntentId(stripeSession.getPaymentIntent());
                    }
                    if (stripeSession.getAmountTotal() != null) {
                        pedido.setStripeAmount(stripeSession.getAmountTotal());
                    }
                    if (stripeSession.getCurrency() != null) {
                        pedido.setStripeCurrency(stripeSession.getCurrency());
                    }
                    if (stripeSession.getCreated() != null) {
                        java.time.LocalDateTime paidAt = java.time.LocalDateTime.ofEpochSecond(
                                stripeSession.getCreated(), 0, java.time.ZoneOffset.UTC);
                        pedido.setStripePaidAt(paidAt);
                    }
                } catch (Exception ignored) {
                    // Si falla la lectura de Stripe, igual continuamos marcando como pagado
                }
            }

            // Marcamos el pedido como pagado (Stripe ya confirmó el pago antes de redirigir aquí)
            pedido.setEstado("PAGADO");
            pedidoService.guardarPedido(pedido);

            // Crear factura asociada a la mesa que el cliente usó (si existe)
            try {
                Object mesaEnUsoIdObj = session.getAttribute("mesaEnUsoId");
                if (mesaEnUsoIdObj instanceof Integer mesaEnUsoId) {
                    Mesa mesa = mesaService.buscarPorId(mesaEnUsoId);
                    if (mesa != null) {
                        Cliente cliente = obtenerOcrearClienteDesdeUsuario(usuario);

                        Factura factura = new Factura();
                        factura.setCliente(cliente);
                        factura.setMesa(mesa);
                        factura.setFecha(java.time.LocalDateTime.now());

                        // Totales básicos desde el pedido (sin desglosar ítems)
                        factura.setSubtotal(pedido.getTotal());
                        factura.setIva(0.0); // ajusta si manejas IVA distinto
                        factura.setTotal(pedido.getTotal());

                        factura.setMetodoPago(Factura.METODO_TARJETA_CREDITO);
                        factura.setEstadoPago(Factura.ESTADO_COMPLETADO);

                        // Copiar datos de Stripe al nivel de Factura
                        factura.setStripeSessionId(pedido.getStripeSessionId());
                        factura.setStripePaymentIntentId(pedido.getStripePaymentIntentId());
                        factura.setStripeAmount(pedido.getStripeAmount());
                        factura.setStripeCurrency(pedido.getStripeCurrency());
                        factura.setStripePaidAt(pedido.getStripePaidAt());

                        facturaService.save(factura);
                    }
                }
            } catch (Exception ignored) {
                // Si algo falla al crear la factura, no rompemos el flujo de éxito del pago
            }

            redirectAttributes.addFlashAttribute("exito",
                    "Pago realizado correctamente por Stripe. Pedido #" + pedido.getId() + " marcado como PAGADO.");
            return "redirect:/usuario/mis-pedidos";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al procesar la confirmación de pago: " + e.getMessage());
            return "redirect:/usuario/mis-pedidos";
        }
    }

    @GetMapping("/stripe/cancel")
    public String stripeCancel(@RequestParam Integer pedidoId,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            Pedido pedido = pedidoService.findById(pedidoId);
            if (pedido == null || pedido.getUsuario() == null || !pedido.getUsuario().getId().equals(usuario.getId())) {
                redirectAttributes.addFlashAttribute("error", "No tienes permiso para ver este pedido o ya no existe.");
            } else {
                redirectAttributes.addFlashAttribute("error",
                        "El pago fue cancelado en Stripe para el pedido #" + pedido.getId() + ".");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al manejar la cancelación de Stripe: " + e.getMessage());
        }

        return "redirect:/usuario/pasarela-pago?pedidoId=" + pedidoId;
    }
    
    @PostMapping("/procesar-pago-tarjeta")
    @ResponseBody
    public RespuestaPagoDTO procesarPagoTarjeta(@RequestParam Integer pedidoId,
                                               @ModelAttribute TarjetaCreditoDTO tarjetaDTO,
                                               HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            RespuestaPagoDTO error = new RespuestaPagoDTO();
            error.setExitoso(false);
            error.setMensaje("Usuario no autenticado");
            return error;
        }
        
        try {
            Pedido pedido = pedidoService.findById(pedidoId);
            if (pedido == null) {
                RespuestaPagoDTO error = new RespuestaPagoDTO();
                error.setExitoso(false);
                error.setMensaje("El pedido no existe o ya fue eliminado");
                return error;
            }
            if (pedido.getUsuario() == null || !pedido.getUsuario().getId().equals(usuario.getId())) {
                RespuestaPagoDTO error = new RespuestaPagoDTO();
                error.setExitoso(false);
                error.setMensaje("No tienes permiso para pagar este pedido");
                return error;
            }
            
            // Crear factura para el pago
            Factura factura = new Factura();
            factura.setTotal(java.math.BigDecimal.valueOf(pedido.getTotal()));
            // Crear cliente temporal desde usuario
            Cliente cliente = new Cliente();
            cliente.setId(usuario.getId());
            cliente.setNombre(usuario.getNombre());
            cliente.setEmail(usuario.getEmail());
            factura.setCliente(cliente);
            
            // Procesar pago
            RespuestaPagoDTO respuesta = paymentGatewayService.procesarPago(factura, "TARJETA_CREDITO", tarjetaDTO);
            
            if (respuesta.isExitoso()) {
                // Actualizar estado del pedido
                pedido.setEstado("PAGADO");
                pedidoService.guardarPedido(pedido);
            }
            
            return respuesta;
        } catch (Exception e) {
            RespuestaPagoDTO error = new RespuestaPagoDTO();
            error.setExitoso(false);
            error.setMensaje("Error procesando pago: " + e.getMessage());
            return error;
        }
    }
    
    @PostMapping("/procesar-pago-pse")
    @ResponseBody
    public RespuestaPagoDTO procesarPagoPSE(@RequestParam Integer pedidoId,
                                           @ModelAttribute PagoPSEDTO pseDTO,
                                           HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            RespuestaPagoDTO error = new RespuestaPagoDTO();
            error.setExitoso(false);
            error.setMensaje("Usuario no autenticado");
            return error;
        }
        
        try {
            Pedido pedido = pedidoService.findById(pedidoId);
            if (!pedido.getUsuario().getId().equals(usuario.getId())) {
                RespuestaPagoDTO error = new RespuestaPagoDTO();
                error.setExitoso(false);
                error.setMensaje("No tienes permiso para pagar este pedido");
                return error;
            }
            
            // Crear factura para el pago
            Factura factura = new Factura();
            factura.setTotal(java.math.BigDecimal.valueOf(pedido.getTotal()));
            // Crear cliente temporal desde usuario
            Cliente cliente = new Cliente();
            cliente.setId(usuario.getId());
            cliente.setNombre(usuario.getNombre());
            cliente.setEmail(usuario.getEmail());
            factura.setCliente(cliente);
            
            // Procesar pago PSE
            RespuestaPagoDTO respuesta = paymentGatewayService.procesarPago(factura, "PSE", pseDTO);
            
            if (respuesta.isExitoso()) {
                // Actualizar estado del pedido
                pedido.setEstado("PAGADO");
                pedidoService.guardarPedido(pedido);
            }
            
            return respuesta;
        } catch (Exception e) {
            RespuestaPagoDTO error = new RespuestaPagoDTO();
            error.setExitoso(false);
            error.setMensaje("Error procesando pago: " + e.getMessage());
            return error;
        }
    }
    
    @GetMapping("/confirmacion-pago")
    public String confirmacionPago(@RequestParam String transaccionId, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }
        
        model.addAttribute("transaccionId", transaccionId);
        model.addAttribute("usuario", usuario);
        return "usuario/confirmacion-pago";
    }
    
    // Método auxiliar para calcular el total desde el JSON
    private Double calcularTotalDesdeJSON(String pedidoData) {
        try {
            // Parsear JSON simple para extraer el total
            if (pedidoData.contains("\"total\":")) {
                String[] parts = pedidoData.split("\"total\":");
                if (parts.length > 1) {
                    String totalPart = parts[1].split("[,\\}]")[0].trim();
                    return Double.parseDouble(totalPart);
                }
            }
            // Fallback: calcular desde productos individuales
            return calcularTotalDesdeProductos(pedidoData);
        } catch (Exception e) {
            System.err.println("Error calculando total: " + e.getMessage());
            return 0.0;
        }
    }
    
    private Double calcularTotalDesdeProductos(String pedidoData) {
        try {
            Double total = 0.0;
            // Buscar todos los precios en el JSON
            String[] lines = pedidoData.split("\"precio\":");
            for (int i = 1; i < lines.length; i++) {
                String precioStr = lines[i].split("[,\\}]")[0].trim();
                total += Double.parseDouble(precioStr);
            }
            return total;
        } catch (Exception e) {
            return 0.0;
        }
    }

    // ===================== SECCIÓN DE RESERVAS DE USUARIO =====================

    @GetMapping("/reservas")
    public String verReservasUsuario(HttpSession session, Model model) {
        // Redirigimos al panel principal de usuario, donde ya se cargan
        // pedidos, productos y reservas en la vista Usuario.html
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }
        return "redirect:/usuario/mis-pedidos";
    }

    @PostMapping("/reservas/crear")
    public String crearReservaUsuario(@RequestParam String tipoServicio,
                                      @RequestParam String fecha,
                                      @RequestParam String hora,
                                      @RequestParam Integer numPersonas,
                                      @RequestParam(required = false) String comentario,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            Cliente cliente = obtenerOcrearClienteDesdeUsuario(usuario);

            // Combinar fecha y hora en LocalDateTime
            java.time.LocalDateTime fechaReserva =
                    java.time.LocalDateTime.parse(fecha + "T" + hora + ":00");

            Reservas reserva = new Reservas();
            reserva.setCliente(cliente);
            reserva.setFechaReserva(fechaReserva);
            reserva.setTipoServicio(tipoServicio);
            reserva.setNumPersonas(numPersonas);
            reserva.setComentario(comentario);
            reserva.setEstado("PENDIENTE");

            reservasService.save(reserva);
            redirectAttributes.addFlashAttribute("exito",
                    "Reserva creada correctamente. Estado: PENDIENTE");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error al crear reserva: " + e.getMessage());
        }

        return "redirect:/usuario/mis-pedidos#reservas-section";
    }

    @PostMapping("/juegos/solicitar-mesa")
    public String solicitarMesaJuego(@RequestParam String tipoServicio,
                                     @RequestParam Integer mesaId,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            Mesa mesa = mesaService.buscarPorId(mesaId);
            if (mesa == null) {
                redirectAttributes.addFlashAttribute("error", "La mesa seleccionada no existe.");
                return "redirect:/usuario/mis-pedidos#food-beverages-section";
            }

            // Validar que el tipo coincida y que la mesa esté disponible
            if (!tipoServicio.equalsIgnoreCase(mesa.getTipo())) {
                redirectAttributes.addFlashAttribute("error", "El tipo de juego no coincide con la mesa seleccionada.");
                return "redirect:/usuario/mis-pedidos#food-beverages-section";
            }

            if (!"DISPONIBLE".equalsIgnoreCase(mesa.getEstado())) {
                redirectAttributes.addFlashAttribute("error", "La mesa ya no está disponible. Por favor elige otra.");
                return "redirect:/usuario/mis-pedidos#food-beverages-section";
            }

            // Ocupar la mesa en tiempo real (marca OCUPADA y registra inicioUso)
            mesaService.ocuparMesa(mesaId);

            // Guardar mesa en uso en la sesión del usuario
            session.setAttribute("mesaEnUsoId", mesaId);

            String numeroMesa = mesa.getNumero() != null ? mesa.getNumero() : mesa.getId().toString();
            redirectAttributes.addFlashAttribute("exito",
                    "Has solicitado la mesa " + mesa.getTipo() + " #" + numeroMesa + ". Puedes acercarte a jugar.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al solicitar la mesa: " + e.getMessage());
        }

        return "redirect:/usuario/mis-pedidos#food-beverages-section";
    }

    @PostMapping("/juegos/finalizar")
    @ResponseBody
    public Map<String, Object> finalizarJuegoMesa(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            response.put("success", false);
            response.put("message", "Usuario no autenticado");
            return response;
        }

        Object mesaEnUsoIdObj = session.getAttribute("mesaEnUsoId");
        if (!(mesaEnUsoIdObj instanceof Integer)) {
            response.put("success", false);
            response.put("message", "No hay una mesa asociada a tu sesión en este momento.");
            return response;
        }

        Integer mesaId = (Integer) mesaEnUsoIdObj;

        try {
            Mesa mesa = mesaService.buscarPorId(mesaId);
            if (mesa == null || mesa.getInicioUso() == null) {
                response.put("success", false);
                response.put("message", "La mesa no existe o no tiene un tiempo de inicio válido.");
                return response;
            }

            LocalDateTime inicio = mesa.getInicioUso();
            LocalDateTime fin = LocalDateTime.now();
            Duration duration = Duration.between(inicio, fin);

            long segundos = duration.getSeconds();
            long horas = segundos / 3600;
            long minutos = (segundos % 3600) / 60;
            long segRestantes = segundos % 60;

            String tiempoFormateado = String.format("%02d:%02d:%02d", horas, minutos, segRestantes);

            // Determinar precio por hora según tipo de mesa
            String clavePrecio = "precios.billar_hora";
            String valorPorDefecto = "25.00";
            if ("TEJO".equalsIgnoreCase(mesa.getTipo())) {
                clavePrecio = "precios.tejo_hora";
                valorPorDefecto = "30.00";
            } else if ("BOLIRANA".equalsIgnoreCase(mesa.getTipo())) {
                clavePrecio = "precios.bolirana_hora";
                valorPorDefecto = "35.00";
            }

            String precioHoraStr = configuracionService.getValor(clavePrecio, valorPorDefecto);
            double precioHora;
            try {
                precioHora = Double.parseDouble(precioHoraStr.replace(",", "."));
            } catch (NumberFormatException e) {
                precioHora = Double.parseDouble(valorPorDefecto);
            }

            double horasDecimal = segundos / 3600.0;
            double totalJuego = horasDecimal * precioHora;
            // Redondear a pesos enteros para evitar montos ridículamente pequeños (ej: 0.03)
            totalJuego = Math.round(totalJuego);

            // Liberar la mesa
            mesaService.liberarMesa(mesaId);
            session.removeAttribute("mesaEnUsoId");

            String numeroMesa = mesa.getNumero() != null ? mesa.getNumero() : mesa.getId().toString();
            String nombreItem = "Tiempo de juego " + mesa.getTipo() + " #" + numeroMesa;

            response.put("success", true);
            response.put("message", "Juego finalizado correctamente.");
            response.put("tiempo", tiempoFormateado);
            response.put("total", totalJuego);
            response.put("nombreItem", nombreItem);
            response.put("mesaId", mesaId);
            response.put("tipo", mesa.getTipo());
            response.put("numero", numeroMesa);

            return response;
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al finalizar el juego: " + e.getMessage());
            return response;
        }
    }

    @PostMapping("/reservas/{id}/cancelar")
    public String cancelarReservaUsuario(@PathVariable Integer id,
                                         HttpSession session,
                                         RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            Cliente cliente = obtenerOcrearClienteDesdeUsuario(usuario);
            Reservas reserva = reservasService.findById(id);

            if (reserva != null && reserva.getCliente() != null &&
                reserva.getCliente().getId().equals(cliente.getId())) {
                reserva.setEstado("CANCELADA");
                reservasService.save(reserva);
                redirectAttributes.addFlashAttribute("exito",
                        "Reserva cancelada correctamente.");
            } else {
                redirectAttributes.addFlashAttribute("error",
                        "No tienes permiso para cancelar esta reserva.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error al cancelar reserva: " + e.getMessage());
        }

        return "redirect:/usuario/reservas";
    }

    // Helper para obtener o crear un Cliente asociado al Usuario logueado
    private Cliente obtenerOcrearClienteDesdeUsuario(Usuario usuario) {
        return clienteService.findByEmail(usuario.getEmail())
                .orElseGet(() -> {
                    Cliente nuevo = new Cliente();
                    nuevo.setNombre(usuario.getNombre());
                    nuevo.setEmail(usuario.getEmail());
                    nuevo.setTelefono("0000000000");
                    return clienteService.save(nuevo);
                });
    }
}