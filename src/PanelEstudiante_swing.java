// Esta es la pantalla del estudiante. Aquí puede reportar un objeto perdido, consultar el estado
// con su código y pedir que revisen un hallazgo.

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class PanelEstudiante_swing extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String GUIA_CUSTODIA = "Ingresa el código de un reporte activo.";
    private static final String GUIA_SEGUIMIENTO = "Usa el código que recibiste al reportar un extravío.";
    private final transient GestorObjetosPerdidos gestor;
    private final Interfaz_swing interfaz;
    private final JTextField codigo = Estilo_swing.campoTexto(9);
    private final JTextArea seguimiento = new JTextArea(3, 18);
    private final JLabel codigoConsultado = new JLabel();
    private final JLabel estado = Estilo_swing.etiquetaRedondeada();
    private final JLabel resumen = new JLabel(GUIA_CUSTODIA);
    private final JLabel seleccion = new JLabel();
    // Aquí se define qué dato público del hallazgo aparece en cada columna.
    private final TablaRegistros_swing<ObjetoEncontrado> hallazgos = new TablaRegistros_swing<>(
            (objeto, columna) -> switch (columna) {
                case 0 -> objeto.getCodigo();
                case 1 -> objeto.getNombreObjeto();
                case 2 -> objeto.getFecha();
                case 3 -> objeto.getLugar();
                default -> objeto.getDescripcionPublica();
            }, "Código", "Objeto hallado", "Fecha", "Lugar del hallazgo", "Descripción");
    private final JButton solicitar;
    private boolean consultaAbierta;
    private transient ReporteExtravio reporteConsultado;

    // El panel reúne la consulta, el seguimiento y la tabla de objetos.
    PanelEstudiante_swing(GestorObjetosPerdidos gestor, Interfaz_swing interfaz) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.gestor = gestor;
        this.interfaz = interfaz;
        setBackground(Estilo_swing.FONDO);
        setBorder(Estilo_swing.espacio(16, 20));

        JButton consultar = interfaz.boton("Consultar seguimiento", this::consultarSeguimiento);
        JPanel encabezado = new JPanel(new GridBagLayout());
        encabezado.setOpaque(false);
        JPanel consulta = panelConsulta(consultar);
        JPanel estadoReporte = panelSeguimiento();
        double proporcionConsulta = 1.15;
        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridy = 0;
        posicion.fill = GridBagConstraints.BOTH;
        posicion.weightx = proporcionConsulta;
        posicion.insets = new Insets(0, 0, 0, 13);
        encabezado.add(consulta, posicion);
        posicion.weightx = 1;
        posicion.insets = new Insets(0, 0, 0, 0);
        int anchoSeguimiento = (int) Math.round(consulta.getPreferredSize().width / proporcionConsulta);
        posicion.ipadx = Math.max(0, anchoSeguimiento - estadoReporte.getPreferredSize().width);
        encabezado.add(estadoReporte, posicion);
        add(ajustarAlContenido(encabezado));

        solicitar = interfaz.boton("Solicitar revisión del objeto seleccionado", this::solicitarRevision);
        solicitar.setEnabled(false);
        Estilo_swing.boton(solicitar, true);
        add(Box.createVerticalStrut(13));
        add(ajustarAlContenido(panelHallazgos()));
        add(Box.createVerticalGlue());

        hallazgos.alSeleccionar(objeto -> actualizarBotonSolicitud());
        // Al oprimir Enter se consulta el código. Si el código cambia, se limpia lo que se
        // mostraba antes.
        codigo.addActionListener(evento -> consultar.doClick(0));
        codigo.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent evento) { limpiarConsulta(); }
            @Override public void removeUpdate(DocumentEvent evento) { limpiarConsulta(); }
            @Override public void changedUpdate(DocumentEvent evento) { limpiarConsulta(); }
        });
    }

    // Aquí van el campo para escribir el código y los botones para consultar.
    private JPanel panelConsulta(JButton consultar) {
        JLabel etiqueta = new JLabel("Código de reporte");
        Estilo_swing.titulo(etiqueta, 15f);
        etiqueta.setLabelFor(codigo);
        codigo.setPreferredSize(new Dimension(128, 34));
        codigo.setBorder(Estilo_swing.contorno(Estilo_swing.BORDE, 12, 4, 9));
        codigo.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent evento) {
                codigo.setBorder(Estilo_swing.contorno(Estilo_swing.ACENTO, 12, 4, 9));
            }
            @Override public void focusLost(FocusEvent evento) {
                codigo.setBorder(Estilo_swing.contorno(Estilo_swing.BORDE, 12, 4, 9));
            }
        });
        JPanel campo = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        campo.setOpaque(false);
        campo.add(codigo);

        JButton verCustodia = interfaz.boton("Ver objetos en custodia", this::consultarCustodia);
        Estilo_swing.boton(consultar, false);
        Estilo_swing.boton(verCustodia, false);
        Box acciones = Box.createHorizontalBox();
        acciones.add(consultar);
        acciones.add(Box.createHorizontalStrut(8));
        acciones.add(verCustodia);

        JPanel panel = Estilo_swing.tarjeta(14);
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    // Esta parte prepara el espacio donde aparecen el código, el estado y el mensaje del reporte.
    private JPanel panelSeguimiento() {
        JLabel titulo = new JLabel("Seguimiento del reporte");
        Estilo_swing.titulo(titulo, 15f);
        Estilo_swing.titulo(codigoConsultado, 16f);
        Estilo_swing.titulo(estado, 12f);
        estado.setBorder(Estilo_swing.espacio(3, 9));
        estado.setVisible(false);
        Box identificacion = Box.createHorizontalBox();
        identificacion.add(codigoConsultado);
        identificacion.add(Box.createHorizontalStrut(9));
        identificacion.add(estado);

        JPanel cabecera = new JPanel(new BorderLayout(0, 5));
        cabecera.setOpaque(false);
        cabecera.add(titulo, BorderLayout.NORTH);
        cabecera.add(identificacion, BorderLayout.CENTER);

        seguimiento.setEditable(false);
        Estilo_swing.texto(seguimiento, Estilo_swing.PANEL, Estilo_swing.SECUNDARIO, 13f);
        seguimiento.setLineWrap(true);
        seguimiento.setWrapStyleWord(true);
        seguimiento.setText(GUIA_SEGUIMIENTO);
        seguimiento.getAccessibleContext().setAccessibleName(titulo.getText());
        JScrollPane texto = new JScrollPane(seguimiento, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        texto.setBorder(Estilo_swing.espacio(0, 0));
        Estilo_swing.desplazamiento(texto);

        JPanel panel = Estilo_swing.tarjeta(14);
        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(texto, BorderLayout.CENTER);
        return panel;
    }

    // Aquí se arma la tabla de objetos en custodia y se agrega el botón para pedir una revisión.
    private JPanel panelHallazgos() {
        JLabel titulo = new JLabel("Objetos en custodia");
        Estilo_swing.titulo(titulo, 15f);
        Estilo_swing.textoSecundario(resumen);
        JPanel cabecera = new JPanel(new BorderLayout(10, 0));
        cabecera.setOpaque(false);
        cabecera.setBorder(Estilo_swing.espacio(12, 14));
        cabecera.add(titulo, BorderLayout.LINE_START);
        cabecera.add(resumen, BorderLayout.LINE_END);

        hallazgos.anchoColumna(0, 86);
        hallazgos.anchoColumna(1, 141);
        hallazgos.anchoColumna(2, 112);
        hallazgos.anchoColumna(3, 168);
        hallazgos.anchoColumna(4, 194);
        hallazgos.resaltarColumna(1);
        hallazgos.integrarEnTarjeta();
        Estilo_swing.textoSecundario(seleccion);
        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.setOpaque(false);
        pie.setBorder(Estilo_swing.espacio(11, 14));
        pie.add(seleccion, BorderLayout.CENTER);
        pie.add(solicitar, BorderLayout.LINE_END);

        JPanel panel = Estilo_swing.tarjeta(0);
        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(hallazgos, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    // El panel toma la altura que necesita su contenido.
    private static JPanel ajustarAlContenido(JPanel contenido) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(contenido);
        return panel;
    }

    // Al guardar un reporte nuevo, el panel pone su código en la pantalla y muestra el
    // seguimiento.
    void reportar() {
        FormularioRegistros_swing.reporte(this, gestor, null, nuevo -> {
            codigo.setText(nuevo.getCodigo());
            consultarSeguimiento();
            interfaz.actualizarTrasCambios();
            Dialogos_swing.aviso(this, "Reporte guardado", "Conserva tu código: " + nuevo.getCodigo());
        });
    }

    // El panel le pide al gestor el reporte que corresponde al código escrito.
    private void consultarSeguimiento() {
        reporteConsultado = gestor.consultarReporte(codigo.getText());
        mostrarSeguimiento();
        actualizarBotonSolicitud();
    }

    // El panel muestra el estado con un color y pone el mensaje que le corresponde.
    private void mostrarSeguimiento() {
        codigoConsultado.setText(reporteConsultado.getCodigo());
        estado.setText(reporteConsultado.getEstado().toString());
        switch (reporteConsultado.getEstado()) {
            case ABIERTO -> {
                estado.setBackground(Estilo_swing.SELECCION);
                estado.setForeground(Estilo_swing.ACENTO);
            }
            case EN_REVISION -> {
                estado.setBackground(new Color(0x493921));
                estado.setForeground(new Color(0xF4D28F));
            }
            case LISTO_PARA_ENTREGA, RESUELTO -> {
                estado.setBackground(new Color(0x203E35));
                estado.setForeground(new Color(0xA4E4C9));
            }
        }
        estado.setVisible(true);
        seguimiento.setText(reporteConsultado.getRespuesta());
        seguimiento.setCaretPosition(0);
    }

    // Primero se busca el reporte y después se carga la lista de objetos en custodia que se puede
    // consultar con ese código.
    private void consultarCustodia() {
        consultarSeguimiento();
        cargarCustodia();
        consultaAbierta = true;
    }

    // La tabla muestra los hallazgos que devuelve el gestor y cuántos hay.
    private void cargarCustodia() {
        hallazgos.mostrar(dato -> gestor.consultarHallazgosEnCustodia(reporteConsultado.getCodigo(), dato));
        int cantidad = hallazgos.cantidad();
        resumen.setText(switch (cantidad) {
            case 0 -> "No hay objetos en custodia.";
            case 1 -> "1 hallazgo";
            default -> cantidad + " hallazgos";
        });
        actualizarBotonSolicitud();
    }

    // Para pedir la revisión, el panel envía el código del reporte y el del objeto que se
    // escogió.
    private void solicitarRevision() {
        ObjetoEncontrado objeto = hallazgos.seleccionado();
        if (objeto != null && reporteConsultado != null) {
            gestor.solicitarRevision(reporteConsultado.getCodigo(), objeto.getCodigo());
            interfaz.actualizarTrasCambios();
        }
    }

    // Si hay cambios, se vuelve a leer el reporte. Si ya se resolvió, la tabla de objetos se
    // limpia.
    void actualizar() {
        if (reporteConsultado == null) {
            return;
        }
        try {
            consultarSeguimiento();
        } catch (IllegalArgumentException error) {
            limpiarConsulta();
            seguimiento.setText(error.getMessage());
            return;
        }
        if (reporteConsultado.getEstado() == ReporteExtravio.Estado.RESUELTO) {
            consultaAbierta = false;
            hallazgos.mostrar(dato -> { });
            resumen.setText("Ingresa un reporte activo para ver los objetos en custodia.");
        } else if (consultaAbierta) {
            cargarCustodia();
        }
    }

    // Si se escribe otro código, la información anterior se quita de la pantalla.
    private void limpiarConsulta() {
        reporteConsultado = null;
        consultaAbierta = false;
        hallazgos.mostrar(dato -> { });
        codigoConsultado.setText("");
        estado.setVisible(false);
        seguimiento.setText(GUIA_SEGUIMIENTO);
        resumen.setText(GUIA_CUSTODIA);
        actualizarBotonSolicitud();
    }

    // El botón de revisión se activa si se eligió un objeto y el reporte sigue abierto.
    private void actualizarBotonSolicitud() {
        ObjetoEncontrado objeto = hallazgos.seleccionado();
        String detalle = objeto == null ? null
                : "Seleccionado · " + objeto.getNombreObjeto() + " (" + objeto.getCodigo() + ")";
        seleccion.setText(detalle);
        seleccion.setToolTipText(detalle);
        solicitar.setEnabled(objeto != null && reporteConsultado != null
                && reporteConsultado.getEstado() == ReporteExtravio.Estado.ABIERTO);
    }
}
