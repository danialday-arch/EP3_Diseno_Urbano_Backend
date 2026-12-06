package cl.duoc.disenourbano.model;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelosTest {

    @Test
    void ejercitarGettersSettersYEnumsDeModelos() throws Exception {
        assertTrue(Rol.values().length > 0);
        assertTrue(EstadoEntregable.values().length > 0);
        assertTrue(TipoEntregable.values().length > 0);

        List<Class<?>> entidades = List.of(
                AsientoContable.class,
                Entregable.class,
                Notificacion.class,
                Pago.class,
                Proyecto.class,
                RegistroAuditoria.class,
                Usuario.class
        );

        for (Class<?> clazz : entidades) {
            Object instancia = clazz.getDeclaredConstructor().newInstance();
            assertNotNull(instancia);

            for (Method m : clazz.getDeclaredMethods()) {
                if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                    Class<?> param = m.getParameterTypes()[0];
                    Object valor = valorPorDefecto(param);
                    if (valor != null) {
                        m.invoke(instancia, valor);
                    }
                }
            }
            for (Method m : clazz.getDeclaredMethods()) {
                if ((m.getName().startsWith("get") || m.getName().startsWith("is")) && m.getParameterCount() == 0) {
                    m.invoke(instancia);
                }
            }
        }
    }

    private Object valorPorDefecto(Class<?> tipo) {
        if (tipo == String.class) return "prueba";
        if (tipo == Long.class || tipo == long.class) return 1L;
        if (tipo == Integer.class || tipo == int.class) return 10;
        if (tipo == Double.class || tipo == double.class) return 100.0;
        if (tipo == Boolean.class || tipo == boolean.class) return true;
        if (tipo == LocalDate.class) return LocalDate.now();
        if (tipo == LocalDateTime.class) return LocalDateTime.now();
        if (tipo == Rol.class) return Rol.ADMIN;
        if (tipo == EstadoEntregable.class) return EstadoEntregable.values()[0];
        if (tipo == TipoEntregable.class) return TipoEntregable.values()[0];
        return null;
    }
}