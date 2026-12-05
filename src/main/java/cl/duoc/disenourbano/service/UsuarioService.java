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

    public Usuario actualizar(Long id, UsuarioRequest datos) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario."));
        if (vacio(datos.nombre()) || vacio(datos.correo()) || datos.rol() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete nombre, correo y rol.");
        }
        String correo = datos.correo().trim().toLowerCase();
        if (!correo.matches("\\S+@\\S+\\.\\S+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo no es válido.");
        }
        usuarioRepository.findByCorreo(correo).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya pertenece a otro usuario.");
            }
        });
        usuario.setNombre(datos.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(datos.rol());
        if (datos.clave() != null && !datos.clave().isBlank()) {
            if (datos.clave().length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres.");
            }
            usuario.setClave(passwordEncoder.encode(datos.clave()));
        }
        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id, String correoAdminActual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario."));
        if (usuario.getCorreo().equalsIgnoreCase(correoAdminActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puede eliminar su propio usuario administrador.");
        }
        try {
            usuarioRepository.deleteById(id);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar el usuario porque tiene proyectos o pagos asociados.");
        }
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}