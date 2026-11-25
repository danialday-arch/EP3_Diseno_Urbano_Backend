package cl.duoc.disenourbano.repository;

import cl.duoc.disenourbano.model.Entregable;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntregableRepository extends JpaRepository<Entregable, Long> {

    List<Entregable> findAllByOrderByIdDesc();

    List<Entregable> findByProyectoClienteCorreoOrderByIdDesc(String correo);

    void deleteByProyectoId(Long proyectoId);
}
