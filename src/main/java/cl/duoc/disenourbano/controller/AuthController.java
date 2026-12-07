package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.LoginRequest;
import cl.duoc.disenourbano.dto.LoginResponse;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile({"auth", "default"})
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión y renovación del token JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión con correo y contraseña y entrega un token JWT")
    public LoginResponse login(@RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/renovar")
    @Operation(summary = "Entrega un token nuevo al usuario que ya inició sesión")
    public LoginResponse renovar(Authentication autenticacion) {
        return authService.renovar(autenticacion.getName());
    }

    @GetMapping("/perfil")
    @Operation(summary = "Entrega los datos del usuario que inició sesión")
    public Usuario perfil(Authentication autenticacion) {
        return authService.perfil(autenticacion.getName());
    }
}
