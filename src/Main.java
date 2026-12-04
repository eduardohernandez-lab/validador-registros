import java.util.List;

/**
 * Programa de demostracion (sin menu): procesa registros de ejemplo,
 * muestra cuales se aceptan y cuales se rechazan, y compara tipos.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== PASO 1: Validar y guardar registros ===");
        ContenedorRegistros contenedor = new ContenedorRegistros(10);

        RegistroSensor[] entradas = {
                new RegistroSensor(1, "2026-12-01 08:00", "Laboratorio 1", 22.5, 55, 'A', true),
                new RegistroSensor(2, "2026-12-01 08:05", "Azotea", 31.0, 40, 'B', true),
                new RegistroSensor(3, "2026-12-01 08:10", "Bodega", 85.0, 50, 'C', true),
                new RegistroSensor(4, "01/12/2026 08:15", "Patio", 20.0, 60, 'A', false),
                new RegistroSensor(5, null, "", Double.NaN, -1, 'A', true),
                new RegistroSensor(6, "2026-12-01 08:20", "Cafeteria", 18.4, 70, 'C', false),
                new RegistroSensor(7, "2026-12-01 08:25", "Pasillo", 25.0, 120, 'Z', true)
        };

        for (int i = 0; i < entradas.length; i++) {
            List<String> errores = contenedor.agregar(entradas[i]);
            if (errores.isEmpty()) {
                System.out.println("Registro " + entradas[i].getId() + " -> ACEPTADO");
            } else {
                System.out.println("Registro " + entradas[i].getId() + " -> RECHAZADO");
                for (String e : errores) System.out.println("    - " + e);
            }
        }

        System.out.println();
        System.out.println("=== PASO 2: Resumen ===");
        System.out.println("Registros procesados: " + entradas.length);
        System.out.println("Aceptados: " + contenedor.getCantidad());
        System.out.println("Rechazados: " + contenedor.getRechazados());
        System.out.printf("Temperatura promedio de los aceptados: %.2f C%n", contenedor.promedioTemperatura());
        System.out.println("Sensores activos entre los aceptados: " + contenedor.contarActivos());

        System.out.println();
        System.out.println("=== PASO 3: Primitivos en arreglos paralelos vs objetos ===");
        // Con primitivos: un arreglo por atributo. Si se reordena uno, los demas se desalinean.
        double[] temps = {22.5, 31.0, 18.4};
        int[] humedades = {55, 40, 70};
        char[] zonas = {'A', 'B', 'C'};
        System.out.println("Con arreglos de primitivos (3 arreglos separados):");
        for (int i = 0; i < temps.length; i++)
            System.out.println("  posicion " + i + ": " + temps[i] + " C, " + humedades[i] + "%, zona " + zonas[i]);

        // Con objetos: cada registro lleva todos sus datos juntos.
        System.out.println("Con un arreglo de objetos RegistroSensor (1 arreglo):");
        for (int i = 0; i < contenedor.getCantidad(); i++)
            System.out.println("  " + contenedor.obtener(i));

        System.out.println();
        System.out.println("=== PASO 4: Tabla comparativa de tipos (valores reales de Java) ===");
        System.out.printf("%-9s %-8s %-45s %s%n", "Tipo", "Memoria", "Rango", "Uso en el programa");
        System.out.printf("%-9s %-8s %-45s %s%n", "int", Integer.BYTES + " bytes",
                Integer.MIN_VALUE + " a " + Integer.MAX_VALUE, "id, humedad");
        System.out.printf("%-9s %-8s %-45s %s%n", "double", Double.BYTES + " bytes",
                "+-" + Double.MAX_VALUE + " (15-16 digitos)", "temperatura");
        System.out.printf("%-9s %-8s %-45s %s%n", "char", Character.BYTES + " bytes",
                (int) Character.MIN_VALUE + " a " + (int) Character.MAX_VALUE + " (Unicode)", "zona");
        System.out.printf("%-9s %-8s %-45s %s%n", "boolean", "1 byte*", "true o false", "activo");
        System.out.printf("%-9s %-8s %-45s %s%n", "Objeto", "variable", "referencia + atributos internos", "RegistroSensor");
        System.out.println("* El tamano exacto de boolean depende de la JVM; lo comun es 1 byte.");
    }
}
