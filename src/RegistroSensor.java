/**
 * Registro de una lectura de sensor ambiental.
 * Une varios tipos primitivos y un String en un solo objeto.
 *
 * Datos faltantes (convencion usada en todo el programa):
 *   String  -> null o vacio
 *   double  -> Double.NaN
 *   int     -> -1 (queda fuera del rango valido de humedad)
 *   char    -> '\0'
 */
public class RegistroSensor {
    private final int id;                 // int: identificador, hasta ~2 mil millones
    private final String marcaTiempo;     // String: formato "aaaa-MM-dd HH:mm"
    private final String ubicacion;       // String: texto libre
    private final double temperatura;     // double: grados Celsius con decimales
    private final int humedad;            // int: porcentaje entero 0-100
    private final char zona;              // char: una letra 'A', 'B' o 'C'
    private final boolean activo;         // boolean: sensor encendido (true) o apagado (false)

    public RegistroSensor(int id, String marcaTiempo, String ubicacion,
                          double temperatura, int humedad, char zona, boolean activo) {
        this.id = id;
        this.marcaTiempo = marcaTiempo;
        this.ubicacion = ubicacion;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.zona = zona;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getMarcaTiempo() { return marcaTiempo; }
    public String getUbicacion() { return ubicacion; }
    public double getTemperatura() { return temperatura; }
    public int getHumedad() { return humedad; }
    public char getZona() { return zona; }
    public boolean isActivo() { return activo; }

    @Override
    public String toString() {
        return String.format("RegistroSensor{id=%d, fecha=%s, ubicacion=%s, temp=%.1f C, humedad=%d%%, zona=%c, activo=%b}",
                id, marcaTiempo, ubicacion, temperatura, humedad, zona, activo);
    }
}
