import java.util.List;

/**
 * Casos de prueba sin librerias externas.
 * Ejecutar: java PruebasRegistros
 */
public class PruebasRegistros {
    private static int total = 0, fallos = 0;

    private static void verificar(String caso, boolean condicion) {
        total++;
        if (!condicion) fallos++;
        System.out.printf("%-4s %s%n", condicion ? "OK" : "FAIL", caso);
    }

    /** Registro valido que se modifica un campo a la vez en cada caso. */
    private static RegistroSensor valido() {
        return new RegistroSensor(1, "2026-12-01 08:00", "Laboratorio", 22.5, 55, 'A', true);
    }

    private static boolean esValido(RegistroSensor r) { return ValidadorRegistro.validar(r).isEmpty(); }

    public static void main(String[] args) {
        System.out.println("--- Entradas validas ---");
        verificar("V01 registro completo y correcto", esValido(valido()));
        verificar("V02 temperatura en limite inferior (-50.0)", esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", -50.0, 55, 'A', true)));
        verificar("V03 temperatura en limite superior (60.0)", esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 60.0, 55, 'A', true)));
        verificar("V04 humedad 0 y humedad 100", esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 20.0, 0, 'B', false))
                && esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 20.0, 100, 'C', false)));
        verificar("V05 fecha bisiesta valida (2028-02-29)", esValido(new RegistroSensor(1, "2028-02-29 23:59", "Lab", 20.0, 50, 'A', true)));

        System.out.println("--- Entradas invalidas: datos faltantes ---");
        verificar("I01 registro nulo", !esValido(null));
        verificar("I02 marca de tiempo nula", !esValido(new RegistroSensor(1, null, "Lab", 20.0, 50, 'A', true)));
        verificar("I03 marca de tiempo vacia", !esValido(new RegistroSensor(1, "  ", "Lab", 20.0, 50, 'A', true)));
        verificar("I04 ubicacion vacia", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "", 20.0, 50, 'A', true)));
        verificar("I05 ubicacion nula", !esValido(new RegistroSensor(1, "2026-12-01 08:00", null, 20.0, 50, 'A', true)));
        verificar("I06 temperatura faltante (NaN)", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", Double.NaN, 50, 'A', true)));

        System.out.println("--- Entradas invalidas: rango ---");
        verificar("I07 id = 0", !esValido(new RegistroSensor(0, "2026-12-01 08:00", "Lab", 20.0, 50, 'A', true)));
        verificar("I08 id negativo", !esValido(new RegistroSensor(-5, "2026-12-01 08:00", "Lab", 20.0, 50, 'A', true)));
        verificar("I09 temperatura 60.1 (arriba del limite)", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 60.1, 50, 'A', true)));
        verificar("I10 temperatura -50.1 (debajo del limite)", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", -50.1, 50, 'A', true)));
        verificar("I11 temperatura infinita", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", Double.POSITIVE_INFINITY, 50, 'A', true)));
        verificar("I12 humedad -1", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 20.0, -1, 'A', true)));
        verificar("I13 humedad 101", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 20.0, 101, 'A', true)));

        System.out.println("--- Entradas invalidas: formato ---");
        verificar("I14 fecha con diagonales (01/12/2026 08:00)", !esValido(new RegistroSensor(1, "01/12/2026 08:00", "Lab", 20.0, 50, 'A', true)));
        verificar("I15 fecha inexistente (2026-02-30)", !esValido(new RegistroSensor(1, "2026-02-30 08:00", "Lab", 20.0, 50, 'A', true)));
        verificar("I16 hora inexistente (25:00)", !esValido(new RegistroSensor(1, "2026-12-01 25:00", "Lab", 20.0, 50, 'A', true)));
        verificar("I17 fecha sin hora", !esValido(new RegistroSensor(1, "2026-12-01", "Lab", 20.0, 50, 'A', true)));
        verificar("I18 29 de febrero en ano no bisiesto (2027)", !esValido(new RegistroSensor(1, "2027-02-29 08:00", "Lab", 20.0, 50, 'A', true)));
        verificar("I19 zona 'Z'", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 20.0, 50, 'Z', true)));
        verificar("I20 zona en minuscula 'a'", !esValido(new RegistroSensor(1, "2026-12-01 08:00", "Lab", 20.0, 50, 'a', true)));

        System.out.println("--- Varios errores a la vez ---");
        List<String> errores = ValidadorRegistro.validar(new RegistroSensor(0, null, "", Double.NaN, 200, 'X', true));
        verificar("M01 un registro con todo mal reporta 6 errores", errores.size() == 6);

        System.out.println("--- Contenedor ---");
        ContenedorRegistros c = new ContenedorRegistros(2);
        verificar("C01 contenedor nuevo esta vacio", c.getCantidad() == 0 && c.getRechazados() == 0);
        verificar("C02 promedio de contenedor vacio es 0.0", c.promedioTemperatura() == 0.0);
        verificar("C03 agregar registro valido devuelve lista vacia", c.agregar(valido()).isEmpty() && c.getCantidad() == 1);
        verificar("C04 agregar registro invalido no se guarda y cuenta como rechazado",
                !c.agregar(new RegistroSensor(2, null, "Lab", 20.0, 50, 'A', true)).isEmpty() && c.getCantidad() == 1 && c.getRechazados() == 1);
        c.agregar(new RegistroSensor(3, "2026-12-01 08:05", "Azotea", 31.5, 40, 'B', false));
        verificar("C05 contenedor llena su capacidad (2)", c.getCantidad() == 2);
        verificar("C06 agregar con contenedor lleno se rechaza", !c.agregar(new RegistroSensor(4, "2026-12-01 08:10", "Patio", 20.0, 50, 'C', true)).isEmpty() && c.getCantidad() == 2);
        verificar("C07 promedio = (22.5 + 31.5) / 2 = 27.0", c.promedioTemperatura() == 27.0);
        verificar("C08 sensores activos = 1", c.contarActivos() == 1);
        verificar("C09 obtener con indice fuera de rango devuelve null", c.obtener(5) == null && c.obtener(-1) == null);
        boolean lanzo = false;
        try { new ContenedorRegistros(0); } catch (IllegalArgumentException e) { lanzo = true; }
        verificar("C10 capacidad 0 lanza excepcion", lanzo);

        System.out.println();
        System.out.println("Resultado: " + (total - fallos) + "/" + total + " pruebas correctas.");
        if (fallos > 0) System.exit(1);
    }
}
