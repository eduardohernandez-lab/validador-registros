import java.util.List;

/**
 * Clase contenedora: guarda registros validos en un arreglo de tamano fijo.
 */
public class ContenedorRegistros {
    private final RegistroSensor[] registros;
    private int cantidad;      // registros guardados
    private int rechazados;    // registros que no pasaron la validacion o no cupieron

    public ContenedorRegistros(int capacidad) {
        if (capacidad <= 0)
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0.");
        this.registros = new RegistroSensor[capacidad];
    }

    /**
     * Valida y agrega un registro.
     *
     * Entrada: un RegistroSensor.
     * Salida:  lista de errores; lista vacia = el registro se guardo.
     * Finitud: termina siempre (la validacion no tiene ciclos y la insercion es un solo paso).
     */
    public List<String> agregar(RegistroSensor r) {
        List<String> errores = ValidadorRegistro.validar(r);
        if (!errores.isEmpty()) {
            rechazados++;
            return errores;
        }
        if (cantidad == registros.length) {
            rechazados++;
            errores.add("El contenedor esta lleno (capacidad " + registros.length + ").");
            return errores;
        }
        registros[cantidad] = r;
        cantidad++;
        return errores;
    }

    public int getCantidad() { return cantidad; }
    public int getRechazados() { return rechazados; }
    public int getCapacidad() { return registros.length; }

    /**
     * Promedio de temperatura de los registros guardados.
     * Entrada: ninguna. Salida: promedio en C, o 0.0 si no hay registros.
     * Finitud: el ciclo da exactamente 'cantidad' vueltas, y cantidad <= capacidad.
     */
    public double promedioTemperatura() {
        if (cantidad == 0) return 0.0;
        double suma = 0.0;
        for (int i = 0; i < cantidad; i++) suma += registros[i].getTemperatura();
        return suma / cantidad;
    }

    /**
     * Cuenta los sensores activos (boolean = true).
     * Entrada: ninguna. Salida: entero entre 0 y cantidad.
     */
    public int contarActivos() {
        int activos = 0;
        for (int i = 0; i < cantidad; i++) if (registros[i].isActivo()) activos++;
        return activos;
    }

    public RegistroSensor obtener(int indice) {
        if (indice < 0 || indice >= cantidad) return null;
        return registros[indice];
    }
}
