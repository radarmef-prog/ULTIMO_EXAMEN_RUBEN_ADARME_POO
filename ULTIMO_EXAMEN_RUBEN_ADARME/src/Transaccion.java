import java.util.Locale;

public class Transaccion {
    private final String fecha;
    private final String descripcion;
    private final double monto;

    public Transaccion(String fecha, String descripcion, double monto) {
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.monto = monto;
    }

    public String getFecha() {
        return fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getMonto() {
        return monto;
    }

    public String getMontoFormateado() {
        return String.format(Locale.US, "%s$ %,.2f", monto < 0 ? "-" : "+", Math.abs(monto));
    }

    public String formatear() {
        return "• " + fecha + "\n   " + descripcion + "\n   " + getMontoFormateado();
    }
}
