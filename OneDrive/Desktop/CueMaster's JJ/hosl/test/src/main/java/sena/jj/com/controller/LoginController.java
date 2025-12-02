package sena.jj.com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import sena.jj.com.model.Usuario;
import sena.jj.com.service.IUsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private IUsuarioService usuarioService;

    @GetMapping("/")
    public String loginForm(Model model, @RequestParam(required = false) String error) {
        if (error != null) {
            String mensaje;
            switch (error) {
                case "email":
                    mensaje = "El correo electrónico no está registrado.";
                    break;
                case "password":
                    mensaje = "La contraseña es incorrecta. Inténtalo de nuevo.";
                    break;
                default:
                    mensaje = "Credenciales incorrectas. Inténtalo de nuevo.";
            }
            model.addAttribute("error", mensaje);
        }
        return "index";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, 
                       @RequestParam String password, 
                       HttpSession session,
                       Model model) {
        
        try {
            Usuario usuario = usuarioService.buscarForEmailYPassword(email, password);

            if (usuario != null) {
                session.setAttribute("usuario", usuario);

                if ("1".equals(usuario.getRol())) {
                    return "redirect:/administrador";
                } else {
                    return "redirect:/usuario/mis-pedidos";
                }
            }
        } catch (RuntimeException e) {
            String mensaje = e.getMessage();
            String errorType = "credenciales";

            if ("Usuario no encontrado".equals(mensaje)) {
                errorType = "email";
            } else if ("Contraseña incorrecta".equals(mensaje)) {
                errorType = "password";
            }

            return "redirect:/?error=" + errorType;
        }
        return "redirect:/?error=credenciales";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "index";
    }
}