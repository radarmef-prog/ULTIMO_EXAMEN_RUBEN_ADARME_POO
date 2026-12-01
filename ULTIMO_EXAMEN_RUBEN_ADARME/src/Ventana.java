import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class Ventana extends JFrame implements ActionListener {

    private static final Color FONDO = new Color(0xF2F1ED);
    private static final Color BLANCO = Color.WHITE;
    private static final Color TINTA = new Color(0x222222);
    private static final Color GRIS = new Color(0x6B6B6B);
    private static final Color VERDE = new Color(0x2E5B4E);
    private static final Color VERDE_CLARO = new Color(0xE3ECE8);
    private static final Color TEJA = new Color(0xA85B3C);
    private static final Color DORADO = new Color(0x9A7B3F);
    private static final Color BORDE = new Color(0xD8D4CB);

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final List<Persona> personas = new ArrayList<>();
    private final Deque<Integer> historialNavegacion = new ArrayDeque<>();
    private int indiceActual = -1;
    private boolean actualizandoLista = false;

    private DefaultListModel<String> modeloLista;
    private JList<String> listaPersonas;
    private JTextArea areaDetalles;
    private JTextArea areaResumen;
    private JTextArea areaHistorial;
    private JLabel etiquetaConteo;

    private JButton btnBorrar;
    private JButton btnActualizar;
    private JButton btnAtras;
    private JButton btnSiguiente;
    private JButton btnEliminar;

    public Ventana() {
        super("Registro de personas");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(1020, 620));
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(FONDO);
        raiz.setBorder(new EmptyBorder(14, 14, 14, 14));
        raiz.add(crearCabecera(), BorderLayout.NORTH);
        raiz.add(crearCuerpo(), BorderLayout.CENTER);
        setContentPane(raiz);

        registrarListeners();
        cargarDatos();
        refrescarLista();
        if (!personas.isEmpty()) {
            seleccionar(0, false);
        }

        setVisible(true);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setBackground(VERDE);
        cabecera.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel textos = new JPanel(new BorderLayout(0, 3));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("Registro de personas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        textos.add(titulo, BorderLayout.NORTH);

        etiquetaConteo = new JLabel("0 registros");
        etiquetaConteo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        etiquetaConteo.setForeground(new Color(0xCFE0D8));

        cabecera.add(textos, BorderLayout.CENTER);
        cabecera.add(etiquetaConteo, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setOpaque(false);
        cuerpo.add(crearPanelPersonas(), restriccion(0, 0.24, 0, 8));
        cuerpo.add(crearPanelCentro(), restriccion(1, 0.52, 8, 8));
        cuerpo.add(crearPanelHistorial(), restriccion(2, 0.24, 8, 0));
        return cuerpo;
    }

    private GridBagConstraints restriccion(int columna, double peso, int izquierda, int derecha) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = columna;
        g.gridy = 0;
        g.weightx = peso;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, izquierda, 0, derecha);
        return g;
    }

    private JPanel crearPanelPersonas() {
        JPanel tarjeta = crearTarjeta("PERSONAS", VERDE);

        modeloLista = new DefaultListModel<>();
        listaPersonas = new JList<>(modeloLista);
        listaPersonas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPersonas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        listaPersonas.setForeground(TINTA);
        listaPersonas.setBackground(BLANCO);
        listaPersonas.setSelectionBackground(VERDE);
        listaPersonas.setSelectionForeground(BLANCO);
        listaPersonas.setFixedCellHeight(30);
        listaPersonas.setBorder(new EmptyBorder(2, 2, 2, 2));

        tarjeta.add(crearScroll(listaPersonas), BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.add(crearPanelDetalles(), BorderLayout.CENTER);
        centro.add(crearPanelInferior(), BorderLayout.SOUTH);
        return centro;
    }

    private JPanel crearPanelDetalles() {
        areaDetalles = crearAreaTexto(false);
        JPanel tarjeta = crearTarjeta("DETALLES", VERDE);
        tarjeta.add(crearScroll(areaDetalles), BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelInferior() {
        JPanel inferior = new JPanel(new GridBagLayout());
        inferior.setOpaque(false);
        inferior.setPreferredSize(new Dimension(0, 190));

        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;

        g.gridx = 0;
        g.weightx = 0.45;
        g.insets = new Insets(0, 0, 0, 6);
        inferior.add(crearPanelAcciones(), g);

        g.gridx = 1;
        g.weightx = 0.55;
        g.insets = new Insets(0, 6, 0, 0);
        inferior.add(crearPanelResumen(), g);
        return inferior;
    }

    private JPanel crearPanelAcciones() {
        JPanel tarjeta = crearTarjeta("ACCIONES", TEJA);

        JPanel grilla = new JPanel(new GridBagLayout());
        grilla.setOpaque(false);

        btnBorrar = crearBoton("Borrar", BLANCO, TINTA, BORDE);
        btnActualizar = crearBoton("Actualizar", BLANCO, TINTA, BORDE);
        btnAtras = crearBoton("Atrás", BLANCO, TINTA, BORDE);
        btnSiguiente = crearBoton("Siguiente", BLANCO, TINTA, BORDE);
        btnEliminar = crearBoton("Eliminar todo", new Color(0xF6E7E1), TEJA, TEJA);

        colocarBoton(grilla, btnBorrar, 0, 0, 1);
        colocarBoton(grilla, btnActualizar, 1, 0, 1);
        colocarBoton(grilla, btnAtras, 0, 1, 1);
        colocarBoton(grilla, btnSiguiente, 1, 1, 1);
        colocarBoton(grilla, btnEliminar, 0, 2, 2);

        tarjeta.add(grilla, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelResumen() {
        areaResumen = crearAreaTexto(true);
        JPanel tarjeta = crearTarjeta("RESUMEN", DORADO);
        tarjeta.add(crearScroll(areaResumen), BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelHistorial() {
        areaHistorial = crearAreaTexto(true);
        JPanel tarjeta = crearTarjeta("HISTORIAL DE TRANSACCIONES", TEJA);
        tarjeta.add(crearScroll(areaHistorial), BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearTarjeta(String titulo, Color acento) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 8));
        tarjeta.setBackground(BLANCO);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                new EmptyBorder(10, 12, 12, 12)));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 10));
        etiqueta.setForeground(acento);
        tarjeta.add(etiqueta, BorderLayout.NORTH);
        return tarjeta;
    }

    private JTextArea crearAreaTexto(boolean monoespaciado) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(monoespaciado ? "Consolas" : "Segoe UI", Font.PLAIN,
                monoespaciado ? 12 : 13));
        area.setForeground(TINTA);
        area.setBackground(BLANCO);
        area.setBorder(new EmptyBorder(4, 2, 4, 2));
        return area;
    }

    private JScrollPane crearScroll(Component vista) {
        JScrollPane scroll = new JScrollPane(vista);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BLANCO);
        return scroll;
    }

    private JButton crearBoton(String texto, Color fondo, Color colorTexto, Color borde) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        boton.setBackground(fondo);
        boton.setForeground(colorTexto);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borde),
                new EmptyBorder(7, 12, 7, 12)));
        return boton;
    }

    private void colocarBoton(JPanel grilla, JButton boton, int x, int y, int ancho) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.gridwidth = ancho;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(y == 0 ? 0 : 8, x == 0 ? 0 : 4,
                0, (x == 0 && ancho == 1) ? 4 : 0);
        grilla.add(boton, g);
    }

    private void registrarListeners() {
        listaPersonas.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || actualizandoLista) {
                return;
            }
            int indice = listaPersonas.getSelectedIndex();
            if (indice >= 0) {
                seleccionar(indice, true);
            }
        });

        btnBorrar.addActionListener(this);
        btnActualizar.addActionListener(this);
        btnAtras.addActionListener(this);
        btnSiguiente.addActionListener(this);
        btnEliminar.addActionListener(this);
    }

    private void cargarDatos() {
        personas.addAll(Persona.crearDemo());
    }

    private void refrescarLista() {
        actualizandoLista = true;
        modeloLista.clear();
        for (Persona persona : personas) {
            modeloLista.addElement(persona.getNombre().isBlank()
                    ? "(sin nombre)" : persona.getNombre());
        }
        if (indiceActual >= 0 && indiceActual < modeloLista.size()) {
            listaPersonas.setSelectedIndex(indiceActual);
        }
        actualizandoLista = false;
        etiquetaConteo.setText(personas.size()
                + (personas.size() == 1 ? " registro" : " registros"));
    }

    private void seleccionar(int indice, boolean registrarHistorial) {
        if (indice < 0 || indice >= personas.size()) {
            return;
        }
        if (registrarHistorial && indiceActual != -1 && indiceActual != indice) {
            historialNavegacion.push(indiceActual);
        }
        indiceActual = indice;
        actualizandoLista = true;
        listaPersonas.setSelectedIndex(indice);
        actualizandoLista = false;
        mostrarPersonaActual();
    }

    private void mostrarPersonaActual() {
        if (indiceActual < 0 || indiceActual >= personas.size()) {
            escribir(areaDetalles, "");
            escribir(areaResumen, "");
            escribir(areaHistorial, "");
            return;
        }

        Persona persona = personas.get(indiceActual);
        if (persona.estaVacia()) {
            escribir(areaDetalles, "Sin información registrada para este registro.");
            escribir(areaResumen, "Sin información.");
            escribir(areaHistorial, "Sin transacciones registradas.");
            return;
        }

        escribir(areaDetalles, detalle(persona));
        escribir(areaResumen, resumen(persona));
        escribir(areaHistorial, historialDe(persona));
    }

    private void escribir(JTextArea area, String texto) {
        area.setText(texto);
        area.setCaretPosition(0);
        area.setSelectionStart(0);
        area.setSelectionEnd(0);
    }

    private String detalle(Persona persona) {
        return String.format(
                "Nombre            %s%n%n"
                + "Documento         %s%n%n"
                + "Correo            %s%n%n"
                + "Teléfono          %s%n%n"
                + "Dirección         %s%n%n"
                + "Estado            %s%n%n"
                + "Categoría         %s%n%n"
                + "Observaciones     %s",
                persona.getNombre(), persona.getCedula(), persona.getCorreo(),
                persona.getTelefono(), persona.getDireccion(), persona.getEstado(),
                persona.getCategoria(), persona.getObservaciones());
    }

    private String resumen(Persona persona) {
        return String.format(Locale.US,
                "Movimientos       %d%n%n"
                + "Ingresos          %s%n%n"
                + "Egresos           %s%n%n"
                + "Saldo             %s%n%n"
                + "Nivel             %s",
                persona.getTransacciones().size(), moneda(persona.getIngresos()),
                moneda(persona.getEgresos()), moneda(persona.getSaldo()),
                persona.getNivel());
    }

    private String historialDe(Persona persona) {
        StringBuilder sb = new StringBuilder();
        if (persona.getTransacciones().isEmpty()) {
            return "Sin transacciones registradas.";
        }

        for (Transaccion transaccion : persona.getTransacciones()) {
            sb.append(transaccion.formatear()).append("\n\n");
        }
        sb.append("------------------------\n");
        sb.append(String.format(Locale.US, "Saldo actual: %s", moneda(persona.getSaldo())));
        return sb.toString();
    }

    private String nombreActual() {
        if (indiceActual < 0 || indiceActual >= personas.size()) {
            return "registro";
        }
        String nombre = personas.get(indiceActual).getNombre();
        return nombre.isBlank() ? "registro sin nombre" : nombre;
    }

    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == btnBorrar) {
            borrarInformacion();
        } else if (origen == btnActualizar) {
            actualizarInformacion();
        } else if (origen == btnAtras) {
            irAtras();
        } else if (origen == btnSiguiente) {
            irSiguiente();
        } else if (origen == btnEliminar) {
            eliminarTodo();
        }
    }

    private void borrarInformacion() {
        if (indiceActual < 0 || personas.isEmpty()) {
            aviso("Seleccione un registro para borrar la información.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Borrar la información de " + nombreActual() + "?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        personas.get(indiceActual).limpiar();
        refrescarLista();
        mostrarPersonaActual();
    }

    private void actualizarInformacion() {
        if (indiceActual < 0 || personas.isEmpty()) {
            aviso("Seleccione un registro para actualizar la información.");
            return;
        }

        if (abrirDialogoEdicion(personas.get(indiceActual))) {
            refrescarLista();
            mostrarPersonaActual();
        }
    }

    private void irAtras() {
        if (historialNavegacion.isEmpty()) {
            aviso("No hay registros anteriores en el recorrido.");
            return;
        }
        int anterior = historialNavegacion.pop();
        if (anterior < 0 || anterior >= personas.size()) {
            aviso("El registro anterior ya no existe.");
            return;
        }
        indiceActual = anterior;
        actualizandoLista = true;
        listaPersonas.setSelectedIndex(anterior);
        actualizandoLista = false;
        mostrarPersonaActual();
    }

    private void irSiguiente() {
        if (personas.isEmpty()) {
            aviso("No hay registros para recorrer.");
            return;
        }
        seleccionar((indiceActual + 1) % personas.size(), true);
    }

    private void eliminarTodo() {
        if (personas.isEmpty()) {
            aviso("No hay registros para eliminar.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar todos los registros? Esta acción no se puede deshacer.",
                "Eliminar todo", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        personas.clear();
        modeloLista.clear();
        historialNavegacion.clear();
        indiceActual = -1;
        escribir(areaDetalles, "");
        escribir(areaResumen, "");
        escribir(areaHistorial, "");
        etiquetaConteo.setText("0 registros");
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean abrirDialogoEdicion(final Persona persona) {
        final JDialog dialogo = new JDialog(this, "Actualizar registro", true);

        JTextField campoNombre = crearCampo(persona.getNombre());
        JTextField campoCedula = crearCampo(persona.getCedula());
        JTextField campoCorreo = crearCampo(persona.getCorreo());
        JTextField campoTelefono = crearCampo(persona.getTelefono());
        JTextField campoDireccion = crearCampo(persona.getDireccion());
        JTextField campoEstado = crearCampo(persona.getEstado());
        JTextField campoCategoria = crearCampo(persona.getCategoria());
        JTextField campoObservaciones = crearCampo(persona.getObservaciones());

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        agregarPar(formulario, 0, "Nombre", campoNombre, "Documento", campoCedula);
        agregarPar(formulario, 1, "Correo", campoCorreo, "Teléfono", campoTelefono);
        agregarPar(formulario, 2, "Dirección", campoDireccion, "Estado", campoEstado);
        agregarPar(formulario, 3, "Categoría", campoCategoria,
                "Observaciones", campoObservaciones);

        JPanel tarjetaFormulario = crearTarjeta("DATOS DEL REGISTRO", VERDE);
        tarjetaFormulario.add(formulario, BorderLayout.CENTER);

        DefaultTableModel modelo = new ModeloTransacciones(
                new Object[] { "Fecha", "Descripción", "Monto" });
        for (Transaccion transaccion : persona.getTransacciones()) {
            modelo.addRow(new Object[] { transaccion.getFecha(),
                    transaccion.getDescripcion(),
                    String.format(Locale.US, "%.2f", transaccion.getMonto()) });
        }

        final JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setRowHeight(25);
        tabla.setForeground(TINTA);
        tabla.setBackground(BLANCO);
        tabla.setGridColor(BORDE);
        tabla.setSelectionBackground(VERDE_CLARO);
        tabla.setSelectionForeground(TINTA);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 10));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(90);

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setPreferredSize(new Dimension(640, 170));
        scrollTabla.setBorder(BorderFactory.createLineBorder(BORDE));
        scrollTabla.getViewport().setBackground(BLANCO);

        JButton btnAgregar = crearBoton("Agregar", BLANCO, TINTA, BORDE);
        JButton btnQuitar = crearBoton("Quitar", BLANCO, TINTA, BORDE);

        btnAgregar.addActionListener(ev -> {
            modelo.addRow(new Object[] { LocalDateTime.now().format(FORMATO_FECHA),
                    "Nuevo movimiento", "0.00" });
            int ultima = modelo.getRowCount() - 1;
            tabla.setRowSelectionInterval(ultima, ultima);
            tabla.editCellAt(ultima, 2);
        });

        btnQuitar.addActionListener(ev -> {
            int seleccionada = tabla.getSelectedRow();
            if (seleccionada < 0) {
                JOptionPane.showMessageDialog(dialogo,
                        "Seleccione una transacción para quitar.",
                        "Aviso", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            modelo.removeRow(seleccionada);
        });

        JPanel botonesTabla = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botonesTabla.setOpaque(false);
        botonesTabla.add(btnAgregar);
        botonesTabla.add(btnQuitar);

        JPanel tarjetaTabla = crearTarjeta("HISTORIAL DE TRANSACCIONES", TEJA);
        tarjetaTabla.add(scrollTabla, BorderLayout.CENTER);
        tarjetaTabla.add(botonesTabla, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setOpaque(false);
        contenido.add(tarjetaFormulario, BorderLayout.NORTH);
        contenido.add(tarjetaTabla, BorderLayout.CENTER);

        JPanel encabezado = new JPanel(new GridLayout(0, 1, 0, 2));
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("Editar registro");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(VERDE);
        JLabel subtitulo = new JLabel("Los cambios se guardan al pulsar Guardar.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitulo.setForeground(GRIS);
        encabezado.add(titulo);
        encabezado.add(subtitulo);

        final boolean[] guardado = { false };

        JButton btnGuardar = crearBoton("Guardar", VERDE, Color.WHITE, VERDE);
        JButton btnCancelar = crearBoton("Cancelar", BLANCO, TINTA, BORDE);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnCancelar);
        acciones.add(btnGuardar);

        btnCancelar.addActionListener(ev -> dialogo.dispose());

        btnGuardar.addActionListener(ev -> {
            if (tabla.isEditing() && !tabla.getCellEditor().stopCellEditing()) {
                JOptionPane.showMessageDialog(dialogo,
                        "Termina de editar la celda antes de guardar.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                String nombre = campoNombre.getText().trim();
                if (nombre.isBlank()) {
                    throw new IllegalArgumentException("El nombre no puede estar vacío.");
                }

                List<Transaccion> nuevas = new ArrayList<>();
                for (int i = 0; i < modelo.getRowCount(); i++) {
                    String fecha = celda(modelo, i, 0);
                    String descripcion = celda(modelo, i, 1);
                    String montoTexto = celda(modelo, i, 2);

                    if (fecha.isEmpty() && descripcion.isEmpty() && montoTexto.isEmpty()) {
                        continue;
                    }
                    if (descripcion.isEmpty()) {
                        throw new IllegalArgumentException(
                                "La transacción de la fila " + (i + 1)
                                + " necesita una descripción.");
                    }
                    if (fecha.isEmpty()) {
                        fecha = LocalDateTime.now().format(FORMATO_FECHA);
                    }

                    double monto;
                    try {
                        monto = parsearMonto(montoTexto);
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException(
                                "Monto inválido en la fila " + (i + 1)
                                + ". Ejemplo: 150.00 o -59.99.");
                    }

                    nuevas.add(new Transaccion(fecha, descripcion, monto));
                }

                persona.setNombre(nombre);
                persona.setCedula(campoCedula.getText().trim());
                persona.setCorreo(campoCorreo.getText().trim());
                persona.setTelefono(campoTelefono.getText().trim());
                persona.setDireccion(campoDireccion.getText().trim());
                persona.setEstado(campoEstado.getText().trim());
                persona.setCategoria(campoCategoria.getText().trim());
                persona.setObservaciones(campoObservaciones.getText().trim());
                persona.reemplazarTransacciones(nuevas);

                guardado[0] = true;
                dialogo.dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialogo, ex.getMessage(),
                        "Dato inválido", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(FONDO);
        raiz.setBorder(new EmptyBorder(16, 16, 16, 16));
        raiz.add(encabezado, BorderLayout.NORTH);
        raiz.add(contenido, BorderLayout.CENTER);
        raiz.add(acciones, BorderLayout.SOUTH);

        dialogo.setContentPane(raiz);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
        return guardado[0];
    }

    private String celda(DefaultTableModel modelo, int fila, int columna) {
        Object valor = modelo.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString().trim();
    }

    private double parsearMonto(String texto) {
        String limpio = texto.trim().replace("$", "").replace(" ", "");
        if (limpio.isEmpty()) {
            throw new NumberFormatException();
        }
        if (limpio.contains(",") && limpio.contains(".")) {
            limpio = limpio.replace(",", "");
        } else {
            limpio = limpio.replace(",", ".");
        }
        return Double.parseDouble(limpio);
    }

    private JTextField crearCampo(String valor) {
        JTextField campo = new JTextField(valor);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setForeground(TINTA);
        campo.setBackground(BLANCO);
        campo.setPreferredSize(new Dimension(200, 30));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(6, 8, 6, 8)));
        return campo;
    }

    private void agregarPar(JPanel panel, int fila, String etiquetaA, JTextField campoA,
            String etiquetaB, JTextField campoB) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        g.insets = new Insets(5, 0, 5, 8);
        panel.add(crearEtiqueta(etiquetaA), g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 16);
        panel.add(campoA, g);

        g.gridx = 2;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        g.insets = new Insets(5, 0, 5, 8);
        panel.add(crearEtiqueta(etiquetaB), g);

        g.gridx = 3;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);
        panel.add(campoB, g);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiqueta.setForeground(GRIS);
        return etiqueta;
    }

    private static String moneda(double valor) {
        return String.format(Locale.US, "$%,.2f", valor);
    }

    private static class ModeloTransacciones extends DefaultTableModel {
        ModeloTransacciones(Object[] columnas) {
            super(columnas, 0);
        }

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return true;
        }
    }
}
