package cl.duoc.disenourbano.service;

import cl.duoc.disenourbano.dto.ProyectoRequest;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.EntregableRepository;
import cl.duoc.disenourbano.repository.PagoRepository;
import cl.duoc.disenourbano.repository.ProyectoRepository;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProyectoService {

    private static final List<String> ESTADOS = List.of("PLANIFICADO", "EN CURSO", "ENTREGADO", "CANCELADO");

    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntregableRepository entregableRepository;
    private final PagoRepository pagoRepository;

    public ProyectoService(ProyectoRepository proyectoRepository, UsuarioRepository usuarioRepository,
            EntregableRepository entregableRepository, PagoRepository pagoRepository) {
        this.proyectoRepository = proyectoRepository;
        this.usuarioRepository = usuarioRepository;
        this.entregableRepository = entregableRepository;
        this.pagoRepository = pagoRepository;
    }

    public List<Proyecto> listar() {
        return proyectoRepository.findAll();
    }

    public Proyecto buscarPorCodigo(String codigo) {
        return proyectoRepository.findByCode(codigo.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un proyecto con el código " + codigo + "."));
    }

    public List<Proyecto> listarDeCliente(String correo) {
        return proyectoRepository.findByClienteCorreo(correo);
    }

    public Proyecto crear(ProyectoRequest datos) {
        String codigo = validar(datos);
        if (proyectoRepository.existsByCode(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un proyecto con el código " + codigo + ".");
        }
        Proyecto proyecto = new Proyecto();
        copiar(datos, codigo, proyecto);
        return proyectoRepository.save(proyecto);
    }

    public Proyecto actualizar(Long id, ProyectoRequest datos) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el proyecto."));
        String codigo = validar(datos);
        if (proyectoRepository.existsByCodeAndIdNot(codigo, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un proyecto con el código " + codigo + ".");
        }
        copiar(datos, codigo, proyecto);
        return proyectoRepository.save(proyecto);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!proyectoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el proyecto.");
        }
        if (pagoRepository.existsByProyectoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar un proyecto con pagos registrados.");
        }
        entregableRepository.deleteByProyectoId(id);
        proyectoRepository.deleteById(id);
    }

    private String validar(ProyectoRequest datos) {
        if (vacio(datos.code()) || vacio(datos.name()) || datos.estimatedCost() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete los campos obligatorios (no se aceptan solo espacios).");
        }
        if (datos.estimatedCost() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El costo no puede ser negativo.");
        }
        if (datos.progress() != null && (datos.progress() < 0 || datos.progress() > 100)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El avance debe estar entre 0 y 100.");
        }
        if (datos.status() != null && !ESTADOS.contains(datos.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado no es válido.");
        }
        return datos.code().trim().toUpperCase();
    }

    private void copiar(ProyectoRequest datos, String codigo, Proyecto proyecto) {
        proyecto.setCode(codigo);
        proyecto.setName(datos.name().trim());
        proyecto.setStartDate(datos.startDate());
        proyecto.setStatus(datos.status() == null ? "PLANIFICADO" : datos.status());
        proyecto.setProgress(datos.progress() == null ? 0 : datos.progress());
        proyecto.setEstimatedCost(datos.estimatedCost());
        if (datos.image() != null) {
            proyecto.setImage(datos.image());
        }
        proyecto.setCliente(datos.clienteId() == null ? null : buscarCliente(datos.clienteId()));
    }

    private Usuario buscarCliente(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente."));
        if (usuario.getRol() != Rol.CLIENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario asignado no es un cliente.");
        }
        return usuario;
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
