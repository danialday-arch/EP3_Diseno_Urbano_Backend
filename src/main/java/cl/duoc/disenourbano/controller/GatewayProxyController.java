package cl.duoc.disenourbano.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import java.util.Collections;

@RestController
@Profile("gateway")
@CrossOrigin(origins = "*")
public class GatewayProxyController {

    private final RestTemplate restTemplate = new RestTemplate();

    private String resolverDestino(String uri) {
        if (uri.startsWith("/api/auth") || uri.startsWith("/api/v1/auth")) return "http://localhost:8081";
        if (uri.startsWith("/api/usuarios") || uri.startsWith("/api/v1/usuarios")) return "http://localhost:8082";
        if (uri.startsWith("/api/proyectos") || uri.startsWith("/api/v1/proyectos") || uri.startsWith("/api/obras")) return "http://localhost:8083";
        if (uri.startsWith("/api/entregables") || uri.startsWith("/api/v1/entregables") || uri.startsWith("/api/avances")) return "http://localhost:8084";
        if (uri.startsWith("/api/pagos") || uri.startsWith("/api/v1/pagos") || uri.startsWith("/api/ventas") || uri.startsWith("/api/v1/ventas") || uri.startsWith("/api/adelantos")) return "http://localhost:8085";
        if (uri.startsWith("/api/contabilidad") || uri.startsWith("/api/v1/contabilidad")) return "http://localhost:8086";
        if (uri.startsWith("/api/auditoria") || uri.startsWith("/api/v1/auditoria")) return "http://localhost:8087";
        if (uri.startsWith("/api/notificaciones") || uri.startsWith("/api/v1/notificaciones")) return "http://localhost:8088";
        return null;
    }

    @RequestMapping("/api/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        String uri = request.getRequestURI();
        String baseUrl = resolverDestino(uri);
        if (baseUrl == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(("Ruta no enrutada en Gateway: " + uri).getBytes());
        }
        String query = request.getQueryString();
        String targetUrl = baseUrl + uri + (query != null ? "?" + query : "");

        HttpHeaders headers = new HttpHeaders();
        Collections.list(request.getHeaderNames()).forEach(h -> {
            if (!h.equalsIgnoreCase("host") && !h.equalsIgnoreCase("content-length")) {
                headers.addAll(h, Collections.list(request.getHeaders(h)));
            }
        });

        try {
            HttpEntity<byte[]> entity = new HttpEntity<>(body, headers);
            return restTemplate.exchange(targetUrl, HttpMethod.valueOf(request.getMethod()), entity, byte[].class);
        } catch (HttpStatusCodeException ex) {
            return ResponseEntity.status(ex.getStatusCode()).headers(ex.getResponseHeaders()).body(ex.getResponseBodyAsByteArray());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(("Microservicio destino caido (" + baseUrl + "): " + ex.getMessage()).getBytes());
        }
    }

    @GetMapping("/api/health")
    public ResponseEntity<java.util.Map<String, String>> health() {
        java.util.Map<String, Integer> servicios = java.util.Map.of(
                "auth", 8081, "usuarios", 8082, "proyectos", 8083, "entregables", 8084,
                "ventas", 8085, "contabilidad", 8086, "auditoria", 8087, "notificaciones", 8088
        );
        java.util.Map<String, String> estado = new java.util.LinkedHashMap<>();
        servicios.forEach((nombre, puerto) -> {
            try (java.net.Socket socket = new java.net.Socket()) {
                socket.connect(new java.net.InetSocketAddress("localhost", puerto), 200);
                estado.put(nombre + " (" + puerto + ")", "UP");
            } catch (Exception e) {
                estado.put(nombre + " (" + puerto + ")", "DOWN");
            }
        });
        return ResponseEntity.ok(estado);
    }
}