package cl.duoc.disenourbano.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@Profile("gateway")
public class GatewayProxyController {

    private static final Map<String, String> SINONIMOS = new LinkedHashMap<>();

    static {
        SINONIMOS.put("/api/v1/acceso", "http://localhost:8081/api/v1/auth");
        SINONIMOS.put("/api/v1/cuentas", "http://localhost:8082/api/v1/usuarios");
        SINONIMOS.put("/api/v1/obras", "http://localhost:8083/api/v1/proyectos");
        SINONIMOS.put("/api/v1/avances", "http://localhost:8084/api/v1/entregables");
        SINONIMOS.put("/api/v1/adelantos", "http://localhost:8085/api/v1/pagos");
        SINONIMOS.put("/api/v1/libro", "http://localhost:8086/api/contabilidad");
        SINONIMOS.put("/api/v1/bitacora", "http://localhost:8087/api/auditoria");
        SINONIMOS.put("/api/v1/avisos", "http://localhost:8088/api/notificaciones");
    }

    private final RestTemplate restTemplate = new RestTemplate();

    String destino(String uri) {
        for (Map.Entry<String, String> ruta : SINONIMOS.entrySet()) {
            String sinonimo = ruta.getKey();
            if (uri.equals(sinonimo) || uri.startsWith(sinonimo + "/")) {
                return ruta.getValue() + uri.substring(sinonimo.length());
            }
        }
        return null;
    }

    @RequestMapping("/api/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        String uri = request.getRequestURI();
        String destino = destino(uri);
        if (destino == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(("Ruta no publicada en el Gateway: " + uri).getBytes());
        }
        String query = request.getQueryString();
        String url = destino + (query != null ? "?" + query : "");

        HttpHeaders headers = new HttpHeaders();
        if (request.getHeader(HttpHeaders.AUTHORIZATION) != null) {
            headers.set(HttpHeaders.AUTHORIZATION, request.getHeader(HttpHeaders.AUTHORIZATION));
        }
        if (request.getContentType() != null) {
            headers.set(HttpHeaders.CONTENT_TYPE, request.getContentType());
        }

        try {
            ResponseEntity<byte[]> respuesta = restTemplate.exchange(url, HttpMethod.valueOf(request.getMethod()), new HttpEntity<>(body, headers), byte[].class);
            return responder(respuesta.getStatusCode(), respuesta.getHeaders().getContentType(), respuesta.getBody());
        } catch (HttpStatusCodeException ex) {
            MediaType tipo = ex.getResponseHeaders() != null ? ex.getResponseHeaders().getContentType() : null;
            return responder(ex.getStatusCode(), tipo, ex.getResponseBodyAsByteArray());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(("Microservicio no disponible: " + destino).getBytes());
        }
    }

    private ResponseEntity<byte[]> responder(HttpStatusCode estado, MediaType tipo, byte[] cuerpo) {
        ResponseEntity.BodyBuilder respuesta = ResponseEntity.status(estado);
        if (tipo != null) {
            respuesta.contentType(tipo);
        }
        return respuesta.body(cuerpo);
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, Integer> servicios = Map.of(
                "auth", 8081, "usuarios", 8082, "proyectos", 8083, "entregables", 8084,
                "ventas", 8085, "contabilidad", 8086, "auditoria", 8087, "notificaciones", 8088
        );
        Map<String, String> estado = new LinkedHashMap<>();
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
