package sena.jj.com.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sena.jj.com.model.*;
import sena.jj.com.service.*;
import sena.jj.com.dto.RespuestaPagoDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/factura")
public class FacturacionController {
    
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private IMesaService mesaService;
    
    @Autowired
    private IFacturaService facturaService;
    
    @Autowired
    private IClienteService clienteService;
    
    @Autowired
    private IPaymentGatewayService paymentGatewayService;
    
    @GetMapping("/nueva/{mesaId}")
    public String mostrarFormularioFacturacion(
            @PathVariable Integer mesaId,
            Model model) {
        
        // Obtener datos de la mesa
        Mesa mesa = mesaService.buscarPorId(mesaId);
        if (mesa == null) {
            return "redirect:/mesas";
        }
        
        // Crear factura
        Factura factura = new Factura();
        factura.setFecha(LocalDateTime.now());
        
        // Obtener o crear cliente (en producción, esto vendría de un formulario o sesión)
        Cliente cliente = obtenerClienteEjemplo();
        
        // Configurar relación bidireccional
        factura.setCliente(cliente);
        factura.setMesa(mesa);
        
        // Crear ítems de ejemplo
        List<ItemFactura> itemsEjemplo = new ArrayList<>();
        itemsEjemplo.add(crearItemFactura("Hora de billar", 2, 15000.0));
        itemsEjemplo.add(crearItemFactura("Gaseosa Personal", 2, 4000.0));
        
        // Agregar ítems a la factura
        for (ItemFactura item : itemsEjemplo) {
            factura.agregarItem(item);
        }
        
        // Calcular totales
        factura.calcularTotales();
        
        // Agregar atributos al modelo
        model.addAttribute("factura", factura);
        model.addAttribute("cliente", cliente);
        model.addAttribute("mesa", mesa);
        model.addAttribute("items", factura.getItems());
        model.addAttribute("subtotal", String.format("%,.0f", factura.getSubtotal().doubleValue()));
        model.addAttribute("iva", String.format("%,.0f", factura.getIva().doubleValue()));
        model.addAttribute("total", String.format("%,.0f", factura.getTotal().doubleValue()));
        model.addAttribute("fechaFormateada", factura.getFecha().format(DATE_FORMAT));
        model.addAttribute("horaFormateada", factura.getFecha().format(TIME_FORMAT));
        
        return "administrador/facturacion";
    }
    
    @PostMapping("/procesar")
    public String procesarFactura(
            @ModelAttribute("factura") Factura factura,
            @RequestParam String metodoPago,
            @RequestParam(required = false) String numeroTarjeta,
            @RequestParam(required = false) String fechaVencimiento,
            @RequestParam(required = false) String cvv,
            Model model) {
        
        try {
            // Validar que la factura no sea nula
            if (factura == null) {
                throw new IllegalArgumentException("La factura no puede ser nula");
            }
            
            // Validar método de pago
            if (metodoPago == null || metodoPago.trim().isEmpty()) {
                throw new IllegalArgumentException("Debe seleccionar un método de pago");
            }
            
            // Inicializar la factura si es necesario
            factura.setFecha(LocalDateTime.now());
            factura.setMetodoPago(metodoPago);
            factura.setEstadoPago(Factura.ESTADO_PENDIENTE);
            
            // Validar que la factura tenga ítems
            if (factura.getItems() == null || factura.getItems().isEmpty()) {
                // Si no hay ítems, crear algunos de ejemplo
                List<ItemFactura> itemsEjemplo = new ArrayList<>();
                itemsEjemplo.add(crearItemFactura("Hora de billar", 2, 15000.0));
                itemsEjemplo.add(crearItemFactura("Gaseosa Personal", 2, 4000.0));
                
                for (ItemFactura item : itemsEjemplo) {
                    factura.agregarItem(item);
                }
            }
            
            // Asegurarse de que los ítems tengan referencia a la factura
            for (ItemFactura item : factura.getItems()) {
                if (item != null) {
                    item.setFactura(factura);
                }
            }
            
            // Recalcular totales
            factura.calcularTotales();
            
            // Validar total
            if (factura.getTotal() == null || factura.getTotal().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El total de la factura debe ser mayor a cero");
            }
            
            // Guardar la factura en la base de datos
            factura = facturaService.save(factura);
            
            // Si el pago es en efectivo, marcarlo como completado automáticamente
            if (Factura.METODO_EFECTIVO.equals(metodoPago)) {
                factura.setEstadoPago(Factura.ESTADO_COMPLETADO);
                factura = facturaService.save(factura);
                return "redirect:/factura/completada/" + factura.getId() + "?metodo=" + metodoPago;
            }
            
            // Para otros métodos de pago, procesar a través de la pasarela
            Object detallesPago = null;
            if (Factura.METODO_TARJETA_CREDITO.equals(metodoPago) || 
                Factura.METODO_TARJETA_DEBITO.equals(metodoPago)) {
                
                // Validar datos de la tarjeta
                if (numeroTarjeta == null || numeroTarjeta.trim().isEmpty() ||
                    fechaVencimiento == null || fechaVencimiento.trim().isEmpty() ||
                    cvv == null || cvv.trim().isEmpty()) {
                    throw new IllegalArgumentException("Faltan datos de la tarjeta de crédito/débito");
                }
                
                // Crear objeto con detalles de la tarjeta
                detallesPago = Map.of(
                    "numeroTarjeta", numeroTarjeta.replaceAll("\\s+", ""),
                    "fechaVencimiento", fechaVencimiento.trim(),
                    "cvv", cvv.trim()
                );
            }
            
            // Procesar el pago
            RespuestaPagoDTO respuesta = paymentGatewayService.procesarPago(factura, metodoPago, detallesPago);
            
            // Actualizar estado según el resultado
            if (respuesta.isExitoso()) {
                factura.setEstadoPago(Factura.ESTADO_COMPLETADO);
                factura = facturaService.save(factura);
                return "redirect:/factura/completada/" + factura.getId() + "?metodo=" + metodoPago;
            } else {
                factura.setEstadoPago(Factura.ESTADO_FALLIDO);
                factura = facturaService.save(factura);
                return "redirect:/factura/error-pago/" + factura.getId();
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error al procesar la factura: " + e.getMessage());
            e.printStackTrace(); // Para depuración
            return "error";
        }
    }
    
    @GetMapping("/completada/{facturaId}")
    public String mostrarConfirmacion(
            @PathVariable Integer facturaId,
            @RequestParam(required = false) String metodoPago,
            Model model) {
        
        try {
            // Obtener la factura de la base de datos
            Factura factura = facturaService.findById(facturaId)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));
            
            // Si se proporcionó un método de pago, actualizarlo
            if (metodoPago != null && !metodoPago.isEmpty()) {
                factura.setMetodoPago(metodoPago);
                factura = facturaService.save(factura);
            }
            
            // Formatear valores para la vista
            model.addAttribute("factura", factura);
            model.addAttribute("cliente", factura.getCliente());
            model.addAttribute("mesa", factura.getMesa());
            model.addAttribute("items", factura.getItems());
            model.addAttribute("subtotal", String.format("%,.0f", factura.getSubtotal().doubleValue()));
            model.addAttribute("iva", String.format("%,.0f", factura.getIva().doubleValue()));
            model.addAttribute("total", String.format("%,.0f", factura.getTotal().doubleValue()));
            model.addAttribute("fechaFormateada", factura.getFecha().format(DATE_FORMAT));
            model.addAttribute("horaFormateada", factura.getFecha().format(TIME_FORMAT));
        
            return "administrador/factura-completada";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar la factura: " + e.getMessage());
            return "error";
        }
    }
    
    @GetMapping("/imprimir/{facturaId}")
    public String imprimirFactura(
            @PathVariable Integer facturaId,
            Model model) {
        try {
            // Obtener la factura de la base de datos
            Factura factura = facturaService.getById(facturaId);
            
            // Formatear valores para la vista de impresión
            model.addAttribute("factura", factura);
            model.addAttribute("cliente", factura.getCliente());
            model.addAttribute("mesa", factura.getMesa());
            model.addAttribute("items", factura.getItems());
            model.addAttribute("subtotal", String.format("%,.0f", factura.getSubtotal().doubleValue()));
            model.addAttribute("iva", String.format("%,.0f", factura.getIva().doubleValue()));
            model.addAttribute("total", String.format("%,.0f", factura.getTotal().doubleValue()));
            model.addAttribute("fechaFormateada", factura.getFecha().format(DATE_FORMAT));
            model.addAttribute("horaFormateada", factura.getFecha().format(TIME_FORMAT));
            
            return "administrador/factura-imprimir";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar la factura para imprimir: " + e.getMessage());
            return "error";
        }
    }
    
    @GetMapping("/error-pago/{facturaId}")
    public String mostrarErrorPago(@PathVariable Integer facturaId, Model model) {
        try {
            Factura factura = facturaService.findById(facturaId)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada"));
                
            model.addAttribute("factura", factura);
            model.addAttribute("cliente", factura.getCliente());
            model.addAttribute("error", "El pago no pudo ser procesado. Por favor, intente con otro método de pago.");
            
            return "administrador/error-pago";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar la información del pago: " + e.getMessage());
            return "error";
        }
    }
    
    // Métodos auxiliares
    private Cliente obtenerClienteEjemplo() {
        try {
            // Intentar obtener un cliente existente
            List<Cliente> clientes = clienteService.findAll();
            if (clientes != null && !clientes.isEmpty()) {
                return clientes.get(0);
            }
            
            // Si no hay clientes, crear uno nuevo
            Cliente cliente = new Cliente();
            cliente.setNombre("Cliente Mostrador");
            cliente.setEmail("cliente@ejemplo.com");
            cliente.setTelefono("3001234567");
            
            // Guardar el cliente en la base de datos
            return clienteService.save(cliente);
            
        } catch (Exception e) {
            // En caso de error, crear un cliente temporal
            Cliente cliente = new Cliente();
            cliente.setNombre("Cliente Temporal");
            cliente.setEmail("temporal@ejemplo.com");
            cliente.setTelefono("0000000000");
            return cliente;
        }
    }
    
    private ItemFactura crearItemFactura(String descripcion, int cantidad, double precioUnitario) {
        ItemFactura item = new ItemFactura();
        item.setDescripcion(descripcion);
        
        // Establecer cantidad y precio unitario (esto automáticamente calcula el total)
        item.setCantidad(cantidad);
        item.setPrecioUnitario(BigDecimal.valueOf(precioUnitario));
        
        // Asegurarse de que el total esté calculado
        item.calcularTotal();
        
        return item;
    }
}
