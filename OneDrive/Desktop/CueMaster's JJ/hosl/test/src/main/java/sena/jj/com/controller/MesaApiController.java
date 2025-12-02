package sena.jj.com.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sena.jj.com.model.Mesa;
import sena.jj.com.service.IMesaService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/mesas")
@Tag(name = "Mesas", description = "API para gestión de mesas de billar")
public class MesaApiController {

    private final IMesaService mesaService;

    public MesaApiController(IMesaService mesaService) {
        this.mesaService = mesaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Obtener todas las mesas", description = "Retorna la lista completa de mesas")
    public ResponseEntity<List<Mesa>> getAllMesas() {
        List<Mesa> mesas = mesaService.findAll();
        return ResponseEntity.ok(mesas);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Obtener mesa por ID", description = "Busca una mesa específica por su ID")
    public ResponseEntity<Mesa> getMesaById(@PathVariable Integer id) {
        Optional<Mesa> mesa = mesaService.findById(id);
        return mesa.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/disponibles")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Obtener mesas disponibles", description = "Retorna las mesas que están disponibles")
    public ResponseEntity<List<Mesa>> getMesasDisponibles() {
        List<Mesa> mesas = mesaService.findByEstado("Disponible");
        return ResponseEntity.ok(mesas);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear mesa", description = "Crea una nueva mesa en el sistema")
    public ResponseEntity<Mesa> createMesa(@RequestBody Mesa mesa) {
        try {
            Mesa nuevaMesa = mesaService.save(mesa);
            return ResponseEntity.ok(nuevaMesa);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar mesa", description = "Actualiza los datos de una mesa existente")
    public ResponseEntity<Mesa> updateMesa(@PathVariable Integer id, @RequestBody Mesa mesa) {
        try {
            Optional<Mesa> mesaExistente = mesaService.findById(id);
            if (mesaExistente.isPresent()) {
                mesa.setId(id);
                Mesa mesaActualizada = mesaService.save(mesa);
                return ResponseEntity.ok(mesaActualizada);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar mesa", description = "Elimina una mesa del sistema")
    public ResponseEntity<Void> deleteMesa(@PathVariable Integer id) {
        try {
            mesaService.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar estado de mesa", description = "Cambia el estado de una mesa (Disponible/Ocupada)")
    public ResponseEntity<Mesa> cambiarEstadoMesa(@PathVariable Integer id, @RequestBody String nuevoEstado) {
        try {
            Optional<Mesa> mesa = mesaService.findById(id);
            if (mesa.isPresent()) {
                Mesa mesaActual = mesa.get();
                mesaActual.setEstado(nuevoEstado);
                Mesa mesaActualizada = mesaService.save(mesaActual);
                return ResponseEntity.ok(mesaActualizada);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
