package cl.duoc.disenourbano.repository;

import cl.duoc.disenourbano.model.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    boolean existsByProyectoId(Long proyectoId);

    List<Pago> findByClienteCorreo(String correo);
}
