package sena.jj.com.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sena.jj.com.model.Mesa;
import sena.jj.com.model.Usuario;
import sena.jj.com.service.IMesaService;

@Controller
@RequestMapping("/billar")
public class BillarController {

    @Autowired
    private IMesaService mesaService;
 
    @GetMapping("")
    public String billar(Model model, HttpSession session) {
        // Verificar sesión
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }
        
        // Obtener todas las mesas de billar
        model.addAttribute("mesas", mesaService.buscarTodasLasMesas());
        model.addAttribute("usuario", usuario);
        return "administrador/billar";
    }
    
    @PostMapping("/mesa/ocupar/{id}")
    public String ocuparMesa(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuario") == null) {
            return "redirect:/";
        }
        mesaService.ocuparMesa(id);
        return "redirect:/billar";
    }
    
    @PostMapping("/mesa/liberar/{id}")
    public String liberarMesa(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuario") == null) {
            return "redirect:/";
        }
        mesaService.liberarMesa(id);
        return "redirect:/billar";
    }
    
    @GetMapping("/mesa/detalle/{id}")
    public String verDetalleMesa(@PathVariable Integer id, Model model, HttpSession session) {
        if (session.getAttribute("usuario") == null) {
            return "redirect:/";
        }
        Mesa mesa = mesaService.buscarPorId(id);
        if (mesa != null) {
            model.addAttribute("mesa", mesa);
            return "administrador/detalle-mesa";
        }
        return "redirect:/billar";
    }
}