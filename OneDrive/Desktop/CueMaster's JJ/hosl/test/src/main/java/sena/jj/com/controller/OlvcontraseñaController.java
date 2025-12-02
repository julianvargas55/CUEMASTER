package sena.jj.com.controller;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sena.jj.com.model.Usuario;
import sena.jj.com.repository.IUsuarioRepository;
import sena.jj.com.service.EmailService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
@RequestMapping("/")
public class OlvcontraseñaController {

	@Autowired
	private IUsuarioRepository usuarioRepository;

	@Autowired
	private EmailService emailService;

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@GetMapping("/olv")
	public String olvcontraseña(){
		return "/usuario/olvcontraseña";
	}

	@PostMapping("/olv")
	public String procesarOlvidoPassword(@RequestParam("email") String email, RedirectAttributes redirectAttributes) {
		Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
		if (usuarioOpt.isEmpty()) {
			redirectAttributes.addFlashAttribute("error", "No existe un usuario registrado con ese correo electrónico.");
			return "redirect:/olv";
		}

		Usuario usuario = usuarioOpt.get();
		String token = UUID.randomUUID().toString();
		usuario.setResetToken(token);
		usuario.setResetTokenExpiration(LocalDateTime.now().plusHours(1));
		usuarioRepository.save(usuario);

		emailService.enviarCorreoRestablecerPassword(usuario.getEmail(), usuario.getNombre(), token);
		redirectAttributes.addFlashAttribute("mensaje", "Hemos enviado un enlace de restablecimiento a tu correo electrónico.");
		return "redirect:/olv";
	}

	@GetMapping("/reset-password")
	public String mostrarFormularioReset(@RequestParam("token") String token, Model model, RedirectAttributes redirectAttributes) {
		Optional<Usuario> usuarioOpt = usuarioRepository.findByResetToken(token);
		if (usuarioOpt.isEmpty() || usuarioOpt.get().getResetTokenExpiration() == null
				|| usuarioOpt.get().getResetTokenExpiration().isBefore(LocalDateTime.now())) {
			redirectAttributes.addFlashAttribute("error", "El enlace de restablecimiento no es válido o ha expirado.");
			return "redirect:/olv";
		}

		model.addAttribute("token", token);
		return "/usuario/reset_password";
	}

	@PostMapping("/reset-password")
	public String procesarResetPassword(@RequestParam("token") String token,
			@RequestParam("password") String password,
			@RequestParam("confirmPassword") String confirmPassword,
			RedirectAttributes redirectAttributes) {

		if (password == null || !password.equals(confirmPassword)) {
			redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden.");
			redirectAttributes.addAttribute("token", token);
			return "redirect:/reset-password";
		}

		Optional<Usuario> usuarioOpt = usuarioRepository.findByResetToken(token);
		if (usuarioOpt.isEmpty() || usuarioOpt.get().getResetTokenExpiration() == null
				|| usuarioOpt.get().getResetTokenExpiration().isBefore(LocalDateTime.now())) {
			redirectAttributes.addFlashAttribute("error", "El enlace de restablecimiento no es válido o ha expirado.");
			return "redirect:/olv";
		}

		Usuario usuario = usuarioOpt.get();
		usuario.setPassword(passwordEncoder.encode(password));
		usuario.setResetToken(null);
		usuario.setResetTokenExpiration(null);
		usuarioRepository.save(usuario);

		redirectAttributes.addFlashAttribute("mensaje", "Tu contraseña ha sido actualizada correctamente. Ahora puedes iniciar sesión.");
		return "redirect:/login";
	}

}
