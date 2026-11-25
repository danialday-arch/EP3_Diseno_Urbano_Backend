package cl.duoc.disenourbano.service;

import cl.duoc.disenourbano.dto.LoginRequest;
import cl.duoc.disenourbano.dto.LoginResponse;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import cl.duoc.disenourbano.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest datos) {
        if (datos.correo() == null || datos.correo().isBlank() || datos.clave() == null || datos.clave().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingrese su correo y contraseña.");
        }
        Usuario usuario = usuarioRepository.findByCorreo(datos.correo().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
        if (!passwordEncoder.matches(datos.clave(), usuario.getClave())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }
        return respuesta(usuario);
    }

    public LoginResponse renovar(String correo) {
        return respuesta(perfil(correo));
    }

    public Usuario perfil(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión ya no es válida."));
    }

    private LoginResponse respuesta(Usuario usuario) {
        return new LoginResponse(jwtService.generarToken(usuario), usuario.getNombre(), usuario.getCorreo(), usuario.getRol().name());
    }
}
