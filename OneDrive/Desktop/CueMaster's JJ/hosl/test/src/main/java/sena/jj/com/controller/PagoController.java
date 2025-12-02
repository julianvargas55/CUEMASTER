package sena.jj.com.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/pagos")
public class PagoController {

    @Value("${wompi.private.key}")
    private String wompiPrivateKey;

    @Value("${wompi.url}")
    private String wompiUrl;

    @PostMapping("/procesar/nequi")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> procesarPagoNequi(
            @RequestParam("telefono") String telefono,
            @RequestParam("monto") double monto,
            @RequestParam("email") String email) {

        try {
            // Validar número de teléfono (debe comenzar con 3 y tener 10 dígitos)
            if (!telefono.matches("^3\\d{9}$")) {
                return ResponseEntity.badRequest().body(createErrorResponse("Número de teléfono inválido. Debe comenzar con 3 y tener 10 dígitos."));
            }

            // Configurar headers para la API de Wompi
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + wompiPrivateKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Crear el cuerpo de la solicitud para Wompi
            Map<String, Object> paymentRequest = new HashMap<>();
            paymentRequest.put("amount_in_cents", (int) (monto * 100)); // Convertir a centavos
            paymentRequest.put("currency", "COP");
            paymentRequest.put("customer_email", email);

            Map<String, Object> paymentMethod = new HashMap<>();
            paymentMethod.put("type", "NEQUI");
            paymentMethod.put("phone_number", "+57" + telefono);
            paymentRequest.put("payment_method", paymentMethod);

            paymentRequest.put("reference", "BILLAR" + System.currentTimeMillis());
            paymentRequest.put("payment_source_id", 789); // ID de Nequi en Wompi

            // Enviar solicitud a Wompi
            RestTemplate restTemplate = new RestTemplate();
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(paymentRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                wompiUrl + "/transactions",
                request,
                Map.class
            );

            // Procesar la respuesta de Wompi
            if (response.getStatusCode() == HttpStatus.CREATED) {
                Map<String, Object> responseBody = response.getBody();
                Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
                
                // Verificar si el pago fue exitoso
                if ("PENDING".equals(data.get("status"))) {
                    return ResponseEntity.ok(createSuccessResponse("Solicitud de pago enviada a Nequi", data));
                } else {
                    return ResponseEntity.badRequest().body(
                        createErrorResponse("No se pudo procesar el pago con Nequi: " + 
                            data.get("status_message"))
                    );
                }
            } else {
                return ResponseEntity.status(response.getStatusCode())
                    .body(createErrorResponse("Error al procesar el pago con Nequi"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Error interno del servidor: " + e.getMessage()));
        }
    }

    private Map<String, Object> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        return response;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}
