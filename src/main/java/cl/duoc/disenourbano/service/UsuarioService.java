package cl.duoc.disenourbano.service;

import cl.duoc.disenourbano.dto.UsuarioRequest;
import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> listarClientes() {
        return usuarioRepository.findByRol(Rol.CLIENTE);
    }

    public Usuario crear(UsuarioRequest datos) {
        if (vacio(datos.nombre()) || vacio(datos.correo()) || datos.rol() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete nombre, correo y rol.");
        }
        String correo = datos.correo().trim().toLowerCase();
        if (!correo.matches("\\S+@\\S+\\.\\S+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo no es válido.");
        }
        if (datos.clave() == null || datos.clave().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres.");
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con el correo " + correo + ".");
        }
        Usuario usuario = new Usuario(datos.nombre().trim(), correo, passwordEncoder.encode(datos.clave()), datos.rol());
        return usuarioRepository.save(usuario);
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
