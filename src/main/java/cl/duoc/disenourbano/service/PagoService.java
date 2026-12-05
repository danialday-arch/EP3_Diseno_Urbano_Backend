package cl.duoc.disenourbano.service;

import cl.duoc.disenourbano.dto.PagoRequest;
import cl.duoc.disenourbano.model.Pago;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.PagoRepository;
import cl.duoc.disenourbano.repository.ProyectoRepository;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagoService {

    private static final int PORCENTAJE_ADELANTO = 10;

    private final PagoRepository pagoRepository;
    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;

    public PagoService(PagoRepository pagoRepository, ProyectoRepository proyectoRepository, UsuarioRepository usuarioRepository) {
        this.pagoRepository = pagoRepository;
        this.proyectoRepository = proyectoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Pago> listar() {
        return pagoRepository.findAll();
    }

    public List<Pago> listarDeCliente(String correo) {
        return pagoRepository.findByClienteCorreo(correo);
    }

    public Pago crear(PagoRequest datos, String correoCliente) {
        if (datos.proyectoId() == null || vacio(datos.nombre()) || vacio(datos.calle()) || vacio(datos.comuna())
                || datos.correo() == null || !datos.correo().trim().matches("\\S+@\\S+\\.\\S+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Revise el proyecto, nombre, correo y dirección.");
        }
        Usuario cliente = usuarioRepository.findByCorreo(correoCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario."));
        Proyecto proyecto = proyectoRepository.findById(datos.proyectoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el proyecto."));
        if (proyecto.getCliente() == null || !proyecto.getCliente().getId().equals(cliente.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puede pagar sus propios proyectos.");
        }
        if ("CANCELADO".equals(proyecto.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede pagar un proyecto cancelado.");
        }
        Pago pago = new Pago();
        pago.setNombre(datos.nombre().trim());
        pago.setCorreo(datos.correo().trim());
        pago.setCalle(datos.calle().trim());
        pago.setComuna(datos.comuna().trim());
        pago.setMonto(proyecto.getEstimatedCost() * PORCENTAJE_ADELANTO / 100);
        pago.setEstado("PAGADO");
        pago.setFecha(LocalDateTime.now());
        pago.setProyecto(proyecto);
        pago.setCliente(cliente);
        return pagoRepository.save(pago);
    }

    public Pago reembolsar(Long id) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el pago."));
        if ("REEMBOLSADO".equals(pago.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este pago ya fue reembolsado.");
        }
        pago.setEstado("REEMBOLSADO");
        return pagoRepository.save(pago);
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}