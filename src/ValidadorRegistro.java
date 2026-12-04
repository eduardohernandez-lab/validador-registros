import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de validacion de un RegistroSensor.
 */
public class ValidadorRegistro {
    public static final double TEMP_MIN = -50.0;
    public static final double TEMP_MAX = 60.0;
    public static final int HUMEDAD_MIN = 0;
    public static final int HUMEDAD_MAX = 100;

    // "uuuu" + STRICT rechaza fechas que no existen, como 2026-02-30
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Valida un registro aplicando todas las reglas.
     *
     * Entrada: un RegistroSensor (puede ser null).
     * Salida:  lista de mensajes de error; lista vacia = registro valido.
     * Finitud: termina siempre; solo hace comparaciones, sin ciclos.
     */
    public static List<String> validar(RegistroSensor r) {
        List<String> errores = new ArrayList<>();
        if (r == null) {
            errores.add("El registro es nulo.");
            return errores;
        }

        // Regla 1: id positivo
        if (r.getId() <= 0) errores.add("El id debe ser mayor a 0.");

        // Regla 2: marca de tiempo presente y con formato valido
        String fecha = r.getMarcaTiempo();
        if (fecha == null || fecha.trim().isEmpty()) {
            errores.add("Falta la marca de tiempo.");
        } else {
            try {
                LocalDateTime.parse(fecha, FORMATO);
            } catch (DateTimeParseException e) {
                errores.add("Marca de tiempo invalida (formato aaaa-MM-dd HH:mm): " + fecha);
            }
        }

        // Regla 3: ubicacion presente
        if (r.getUbicacion() == null || r.getUbicacion().trim().isEmpty())
            errores.add("Falta la ubicacion.");

        // Regla 4: temperatura presente y dentro del rango
        double t = r.getTemperatura();
        if (Double.isNaN(t)) {
            errores.add("Falta la temperatura.");
        } else if (t < TEMP_MIN || t > TEMP_MAX) {
            errores.add("Temperatura fuera de rango [" + TEMP_MIN + ", " + TEMP_MAX + "]: " + t);
        }

        // Regla 5: humedad entre 0 y 100
        int h = r.getHumedad();
        if (h < HUMEDAD_MIN || h > HUMEDAD_MAX)
            errores.add("Humedad fuera de rango [" + HUMEDAD_MIN + ", " + HUMEDAD_MAX + "]: " + h);

        // Regla 6: zona A, B o C (mayuscula)
        char z = r.getZona();
        if (z != 'A' && z != 'B' && z != 'C')
            errores.add("Zona invalida (use A, B o C).");

        return errores;
    }
}
