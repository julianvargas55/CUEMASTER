package sena.jj.com.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoRegistro(String destino, String nombre) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html>");
            sb.append("<html lang='es'>");
            sb.append("<head>");
            sb.append("<meta charset='UTF-8'>");
            sb.append("<title>Bienvenido a Billar JJ</title>");
            sb.append("<style>");
            sb.append("body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }");
            sb.append(".container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }");
            sb.append(".header { background-color: #1f2937; color: #ffffff; padding: 16px 24px; text-align: center; font-size: 20px; font-weight: bold; }");
            sb.append(".content { padding: 24px; color: #111827; line-height: 1.5; font-size: 14px; }");
            sb.append(".btn { display: inline-block; margin-top: 16px; padding: 10px 18px; background-color: #10b981; color: #ffffff; text-decoration: none; border-radius: 4px; font-weight: 600; }");
            sb.append(".footer { padding: 16px 24px; font-size: 12px; color: #6b7280; text-align: center; background-color: #f9fafb; }");
            sb.append("</style>");
            sb.append("</head>");
            sb.append("<body>");
            sb.append("<div class='container'>");
            sb.append("<div class='header'>BIENVENIDO A BILLAR JJ</div>");
            sb.append("<div class='content'>");
            sb.append("<p>Hola <strong>").append(nombre).append("</strong>,</p>");
            sb.append("<p>Nos complace darte la bienvenida a <strong>Billar JJ</strong>. Tu registro se ha completado de manera exitosa.</p>");
            sb.append("<p>A partir de este momento, ya puedes iniciar sesión en nuestra plataforma y disfrutar de todos nuestros servicios.</p>");
            sb.append("<p>Puedes ingresar nuevamente a la plataforma desde el siguiente enlace:</p>");
            sb.append("<p><a class='btn' href='http://localhost:62906/'>Ir a Billar JJ</a></p>");
            sb.append("<p>Si no reconoces este registro o tienes alguna inquietud, por favor contáctanos para poder ayudarte.</p>");
            sb.append("<p>Cordialmente,<br>Equipo Billar JJ</p>");
            sb.append("</div>");
            sb.append("<div class='footer'>.....</div>");
            sb.append("</div>");
            sb.append("</body>");
            sb.append("</html>");

            helper.setTo(destino);
            helper.setSubject("Bienvenido a Billar JJ");
            helper.setText(sb.toString(), true);

            mailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo de registro", e);
        }
    }

    public void enviarCorreoClienteVIP(String destino, String nombre) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html>");
            sb.append("<html lang='es'>");
            sb.append("<head>");
            sb.append("<meta charset='UTF-8'>");
            sb.append("<title>Cliente VIP - Billar JJ</title>");
            sb.append("<style>");
            sb.append("body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }");
            sb.append(".container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }");
            sb.append(".header { background-color: #0f766e; color: #ffffff; padding: 16px 24px; text-align: center; font-size: 20px; font-weight: bold; }");
            sb.append(".content { padding: 24px; color: #111827; line-height: 1.5; font-size: 14px; }");
            sb.append(".btn { display: inline-block; margin-top: 16px; padding: 10px 18px; background-color: #0f766e; color: #ffffff; text-decoration: none; border-radius: 4px; font-weight: 600; }");
            sb.append(".footer { padding: 16px 24px; font-size: 12px; color: #6b7280; text-align: center; background-color: #f9fafb; }");
            sb.append("</style>");
            sb.append("</head>");
            sb.append("<body>");
            sb.append("<div class='container'>");
            sb.append("<div class='header'>ESTADO VIP ACTIVADO</div>");
            sb.append("<div class='content'>");
            sb.append("<p>Hola <strong>").append(nombre).append("</strong>,</p>");
            sb.append("<p>A partir de este momento eres cliente <strong>VIP</strong> en Billar JJ.</p>");
            sb.append("<p>Disfrutarás de beneficios preferenciales como descuentos, promociones especiales y prioridad en algunas reservas.</p>");
            sb.append("<p>Ingresa a tu panel de usuario para seguir disfrutando de nuestros servicios:</p>");
            sb.append("<p><a class='btn' href='http://localhost:62906/usuario/mis-pedidos'>Ver mis beneficios VIP</a></p>");
            sb.append("<p>Gracias por seguir con nosotros.</p>");
            sb.append("<p>Cordialmente,<br>Equipo Billar JJ</p>");
            sb.append("</div>");
            sb.append("<div class='footer'>.......</div>");
            sb.append("</div>");
            sb.append("</body>");
            sb.append("</html>");

            helper.setTo(destino);
            helper.setSubject("¡Te has convertido en cliente VIP - Billar JJ!");
            helper.setText(sb.toString(), true);

            mailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo de cliente VIP", e);
        }
    }

    public void enviarCorreoClientePremium(String destino, String nombre) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html>");
            sb.append("<html lang='es'>");
            sb.append("<head>");
            sb.append("<meta charset='UTF-8'>");
            sb.append("<title>Cliente PREMIUM - Billar JJ</title>");
            sb.append("<style>");
            sb.append("body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }");
            sb.append(".container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }");
            sb.append(".header { background-color: #1d4ed8; color: #ffffff; padding: 16px 24px; text-align: center; font-size: 20px; font-weight: bold; }");
            sb.append(".content { padding: 24px; color: #111827; line-height: 1.5; font-size: 14px; }");
            sb.append(".btn { display: inline-block; margin-top: 16px; padding: 10px 18px; background-color: #1d4ed8; color: #ffffff; text-decoration: none; border-radius: 4px; font-weight: 600; }");
            sb.append(".footer { padding: 16px 24px; font-size: 12px; color: #6b7280; text-align: center; background-color: #f9fafb; }");
            sb.append("</style>");
            sb.append("</head>");
            sb.append("<body>");
            sb.append("<div class='container'>");
            sb.append("<div class='header'>ESTADO PREMIUM ACTIVADO</div>");
            sb.append("<div class='content'>");
            sb.append("<p>Hola <strong>").append(nombre).append("</strong>,</p>");
            sb.append("<p>Tu fidelidad con Billar JJ te ha llevado al nivel <strong>PREMIUM</strong>.</p>");
            sb.append("<p>A partir de ahora tendrás mejores descuentos, promociones especiales y beneficios adicionales en tus reservas.</p>");
            sb.append("<p>Ingresa a tu panel de usuario para conocer y aprovechar tus beneficios:</p>");
            sb.append("<p><a class='btn' href='http://localhost:62906/usuario/mis-pedidos'>Ver mis beneficios PREMIUM</a></p>");
            sb.append("<p>Gracias por seguir escogiendo nuestros servicios.</p>");
            sb.append("<p>Cordialmente,<br>Equipo Billar JJ</p>");
            sb.append("</div>");
            sb.append("<div class='........</div>");
            sb.append("</div>");
            sb.append("</body>");
            sb.append("</html>");

            helper.setTo(destino);
            helper.setSubject("¡Ahora eres cliente PREMIUM - Billar JJ!");
            helper.setText(sb.toString(), true);

            mailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo de cliente PREMIUM", e);
        }
    }

    public void enviarCorreoClienteElite(String destino, String nombre) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html>");
            sb.append("<html lang='es'>");
            sb.append("<head>");
            sb.append("<meta charset='UTF-8'>");
            sb.append("<title>Cliente ELITE - Billar JJ</title>");
            sb.append("<style>");
            sb.append("body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }");
            sb.append(".container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }");
            sb.append(".header { background-color: #b91c1c; color: #ffffff; padding: 16px 24px; text-align: center; font-size: 20px; font-weight: bold; }");
            sb.append(".content { padding: 24px; color: #111827; line-height: 1.5; font-size: 14px; }");
            sb.append(".btn { display: inline-block; margin-top: 16px; padding: 10px 18px; background-color: #b91c1c; color: #ffffff; text-decoration: none; border-radius: 4px; font-weight: 600; }");
            sb.append(".footer { padding: 16px 24px; font-size: 12px; color: #6b7280; text-align: center; background-color: #f9fafb; }");
            sb.append("</style>");
            sb.append("</head>");
            sb.append("<body>");
            sb.append("<div class='container'>");
            sb.append("<div class='header'>ESTADO ELITE ACTIVADO</div>");
            sb.append("<div class='content'>");
            sb.append("<p>Hola <strong>").append(nombre).append("</strong>,</p>");
            sb.append("<p>¡Felicitaciones! Has alcanzado el nivel <strong>ELITE</strong> en Billar JJ.</p>");
            sb.append("<p>Disfrutarás de los mejores descuentos, promociones exclusivas y prioridad máxima en nuestras reservas.</p>");
            sb.append("<p>Ingresa a tu panel de usuario para disfrutar al máximo de tus beneficios:</p>");
            sb.append("<p><a class='btn' href='http://localhost:62906/usuario/mis-pedidos'>Ver mis beneficios ELITE</a></p>");
            sb.append("<p>Gracias por ser uno de nuestros clientes más importantes.</p>");
            sb.append("<p>Cordialmente,<br>Equipo Billar JJ</p>");
            sb.append("</div>");
            sb.append("<div class='footer'>........</div>");
            sb.append("</div>");
            sb.append("</body>");
            sb.append("</html>");

            helper.setTo(destino);
            helper.setSubject("¡Has alcanzado el nivel ELITE - Billar JJ!");
            helper.setText(sb.toString(), true);

            mailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo de cliente ELITE", e);
        }
    }

    public void enviarCorreoRestablecerPassword(String destino, String nombre, String token) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            String url = "http://localhost:62906/reset-password?token=" + token;

            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html>");
            sb.append("<html lang='es'>");
            sb.append("<head>");
            sb.append("<meta charset='UTF-8'>");
            sb.append("<title>Restablecer contraseña - Billar JJ</title>");
            sb.append("<style>");
            sb.append("body { font-family: Arial, sans-serif; background-color: #0f172a; margin: 0; padding: 0; }");
            sb.append(".container { max-width: 600px; margin: 20px auto; background-color: #020617; border-radius: 12px; overflow: hidden; box-shadow: 0 10px 25px rgba(15,23,42,0.7); border: 1px solid #1f2937; }");
            sb.append(".header { background: linear-gradient(90deg,#0284c7,#22c55e); color: #ffffff; padding: 20px 28px; text-align: center; font-size: 22px; font-weight: bold; }");
            sb.append(".content { padding: 28px; color: #e5e7eb; line-height: 1.6; font-size: 14px; background: radial-gradient(circle at top left,#0f172a,#020617); }");
            sb.append(".btn { display: inline-block; margin-top: 18px; padding: 12px 22px; background: linear-gradient(90deg,#0ea5e9,#22c55e); color: #ffffff!important; text-decoration: none; border-radius: 999px; font-weight: 600; box-shadow: 0 8px 20px rgba(34,197,94,0.35); }");
            sb.append(".btn:hover { filter: brightness(1.05); }");
            sb.append(".footer { padding: 18px 24px; font-size: 12px; color: #6b7280; text-align: center; background-color: #020617; border-top: 1px solid #111827; }");
            sb.append("</style>");
            sb.append("</head>");
            sb.append("<body>");
            sb.append("<div class='container'>");
            sb.append("<div class='header'>Solicitud de restablecimiento de contraseña</div>");
            sb.append("<div class='content'>");
            sb.append("<p>Hola <strong>").append(nombre).append("</strong>,</p>");
            sb.append("<p>Hemos recibido una solicitud para restablecer la contraseña de tu cuenta en <strong>Billar JJ</strong>.</p>");
            sb.append("<p>Para crear una nueva contraseña, haz clic en el siguiente botón:</p>");
            sb.append("<p><a class='btn' href='").append(url).append("'>Restablecer contraseña</a></p>");
            sb.append("<p>Si tú no realizaste esta solicitud, puedes ignorar este mensaje. Tu contraseña actual seguirá siendo válida.</p>");
            sb.append("<p>Por seguridad, este enlace expirará en aproximadamente 1 hora.</p>");
            sb.append("<p>Cordialmente,<br>Equipo Billar JJ</p>");
            sb.append("</div>");
            sb.append("<div class='footer'>.........</div>");
            sb.append("</div>");
            sb.append("</body>");
            sb.append("</html>");

            helper.setTo(destino);
            helper.setSubject("Restablecer contraseña - Billar JJ");
            helper.setText(sb.toString(), true);

            mailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo de restablecimiento de contraseña", e);
        }
    }
}
