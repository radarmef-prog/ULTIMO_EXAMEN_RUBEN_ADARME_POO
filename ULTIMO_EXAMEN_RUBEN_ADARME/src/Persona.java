import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Persona {
    private String nombre;
    private String cedula;
    private String correo;
    private String telefono;
    private String direccion;
    private String estado;
    private String categoria;
    private String observaciones;
    private List<Transaccion> transacciones;

    public Persona(String nombre, String cedula, String correo, String telefono,
            String direccion, String estado, String categoria, String observaciones,
            List<Transaccion> transacciones) {
        this.nombre = nombre;
        this.cedula = cedula;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.estado = estado;
        this.categoria = categoria;
        this.observaciones = observaciones;
        this.transacciones = transacciones == null ? new ArrayList<>() : transacciones;
    }

    public static List<Persona> crearDemo() {
        return Arrays.asList(
                new Persona(
                        "Isabella Negron",
                        "V-12.345.678",
                        "isabella.negron@correo.com",
                        "+58 414 123 4567",
                        "Av. Libertador, Caracas",
                        "Activa",
                        "Preferencial",
                        "Responde por correo en horario laboral.",
                        Arrays.asList(
                                new Transaccion("01/12/2026", "Depósito de nómina", 1250.00),
                                new Transaccion("28/11/2026", "Pago de servicios", -120.00),
                                new Transaccion("22/11/2026", "Compra de supermercado", -45.50),
                                new Transaccion("18/11/2026", "Transferencia recibida", 300.00))),
                new Persona(
                        "Anyelis Gonzalez",
                        "V-09.876.543",
                        "anyelis.gonzalez@correo.com",
                        "+58 412 987 6543",
                        "Calle 5, Maracaibo",
                        "Activo",
                        "Corporativo",
                        "Facturación mensual consolidada.",
                        Arrays.asList(
                                new Transaccion("30/11/2026", "Pago de alquiler", -300.00),
                                new Transaccion("27/11/2026", "Depósito de nómina", 1450.00),
                                new Transaccion("21/11/2026", "Compra de equipos", -210.00))),
                new Persona(
                        "Victoria Calcaño",
                        "V-15.234.987",
                        "victoria.calcano@correo.com",
                        "+58 424 555 1234",
                        "Av. Bolívar, Valencia",
                        "Activa",
                        "Frecuente",
                        "Prefiere notificaciones por teléfono.",
                        Arrays.asList(
                                new Transaccion("29/11/2026", "Transferencia enviada", -150.00),
                                new Transaccion("26/11/2026", "Depósito de nómina", 980.00),
                                new Transaccion("20/11/2026", "Reembolso recibido", 40.00),
                                new Transaccion("14/11/2026", "Pago de servicios", -90.00))),
                new Persona(
                        "Stefany Gollo",
                        "V-20.111.222",
                        "stefany.gollo@correo.com",
                        "+58 416 333 7788",
                        "Calle 12, Barquisimeto",
                        "Inactivo",
                        "Nuevo",
                        "Pendiente de verificación de datos.",
                        Arrays.asList(
                                new Transaccion("25/11/2026", "Apertura de cuenta", 500.00),
                                new Transaccion("19/11/2026", "Cargo por servicio", -60.00))));
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<Transaccion> getTransacciones() {
        return transacciones;
    }

    public void reemplazarTransacciones(List<Transaccion> nuevas) {
        this.transacciones = nuevas == null ? new ArrayList<>() : nuevas;
    }

    public void limpiar() {
        nombre = "";
        cedula = "";
        correo = "";
        telefono = "";
        direccion = "";
        estado = "";
        categoria = "";
        observaciones = "";
        transacciones = new ArrayList<>();
    }

    public boolean estaVacia() {
        return (nombre == null || nombre.isBlank()) && transacciones.isEmpty();
    }

    public double getIngresos() {
        double total = 0;
        for (Transaccion transaccion : transacciones) {
            if (transaccion.getMonto() > 0) {
                total += transaccion.getMonto();
            }
        }
        return total;
    }

    public double getEgresos() {
        double total = 0;
        for (Transaccion transaccion : transacciones) {
            if (transaccion.getMonto() < 0) {
                total += Math.abs(transaccion.getMonto());
            }
        }
        return total;
    }

    public double getSaldo() {
        return getIngresos() - getEgresos();
    }

    public String getNivel() {
        if (getSaldo() >= 1500) {
            return "Oro";
        }
        if (getSaldo() >= 800) {
            return "Plata";
        }
        return "Base";
    }

    @Override
    public String toString() {
        return nombre;
    }
}
