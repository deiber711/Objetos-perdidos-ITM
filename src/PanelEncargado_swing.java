// Esta es la pantalla del encargado. Tiene pestañas para revisar solicitudes, manejar reportes y
// registrar o corregir objetos encontrados.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

final class PanelEncargado_swing extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String GUIA_SOLICITUDES = "Selecciona una solicitud para comparar las pistas de propiedad.";
    private final transient GestorObjetosPerdidos gestor;
    private final Interfaz_swing interfaz;
    private final JLabel resumenSolicitudes = new JLabel();
    private final JLabel avisoSolicitudes = new JLabel(GUIA_SOLICITUDES);
    private final ComparacionSolicitud_swing comparacion = new ComparacionSolicitud_swing();
    // Aquí se define qué datos van en cada columna de las tres tablas.
    private final TablaRegistros_swing<ReporteExtravio> solicitudes = new TablaRegistros_swing<>(
            (r, columna) -> switch (columna) {
                case 0 -> r.getCodigo();
                case 1 -> r.getNombreObjeto();
                case 2 -> r.getCodigoHallazgo();
                default -> r.getRespuesta();
            }, "Reporte", "Objeto extraviado", "Hallazgo", "Seguimiento");
    private final TablaRegistros_swing<ReporteExtravio> reportes = new TablaRegistros_swing<>(
            (r, columna) -> switch (columna) {
                case 0 -> r.getCodigo();
                case 1 -> r.getNombreObjeto();
                case 2 -> r.getDescripcion();
                case 3 -> r.getFecha();
                case 4 -> r.getLugar();
                case 5 -> r.getEstado();
                default -> r.getCodigoHallazgo();
            }, "Código", "Objeto extraviado", "Descripción", "Fecha", "Lugar", "Estado", "Hallazgo");
    private final TablaRegistros_swing<ObjetoEncontrado> hallazgos = new TablaRegistros_swing<>(
            (h, columna) -> switch (columna) {
                case 0 -> h.getCodigo();
                case 1 -> h.getNombreObjeto();
                case 2 -> h.getFecha();
                case 3 -> h.getLugar();
                case 4 -> h.getEstado();
                default -> h.getPuntoCustodia();
            }, "Código", "Objeto hallado", "Fecha", "Lugar", "Estado", "Punto de custodia");

    // El panel prepara las pestañas de Solicitudes, Reportes y Hallazgos y carga sus datos.
    PanelEncargado_swing(GestorObjetosPerdidos gestor, Interfaz_swing interfaz) {
        super(new BorderLayout());
        this.gestor = gestor;
        this.interfaz = interfaz;
        setBackground(Estilo_swing.FONDO);
        setBorder(Estilo_swing.espacio(16, 20));
        JTabbedPane secciones = new JTabbedPane();
        secciones.setUI(new Pestanas());
        secciones.setFont(Estilo_swing.fuente(13f, Font.BOLD));
        secciones.setForeground(Estilo_swing.TEXTO);
        secciones.setBackground(Estilo_swing.FONDO);
        secciones.addTab("Solicitudes", panelSolicitudes());
        secciones.addTab("Reportes", panelReportes());
        secciones.addTab("Hallazgos", panelHallazgos());
        add(secciones);
        actualizar();
    }

    // El encargado puede comparar las pistas, aprobar, descartar o pedir más evidencia.
    private JPanel panelSolicitudes() {
        solicitudes.anchoColumna(0, 90);
        solicitudes.anchoColumna(2, 80);
        solicitudes.anchoColumna(3, 460);
        JPanel listado = panelListado("Solicitudes de revisión", resumenSolicitudes, solicitudes);
        Estilo_swing.textoSecundario(avisoSolicitudes);

        JButton aprobar = interfaz.boton("Aprobar", () -> {
            ReporteExtravio reporte = solicitudes.seleccionado();
            gestor.aprobarRevision(reporte.getCodigo());
            interfaz.actualizarTrasCambios();
            avisoSolicitudes.setText("Aprobada " + reporte.getCodigo() + " · Listo para entrega.");
        });
        JButton descartar = interfaz.boton("Descartar", () -> {
            ReporteExtravio reporte = solicitudes.seleccionado();
            gestor.descartarRevision(reporte.getCodigo());
            interfaz.actualizarTrasCambios();
            avisoSolicitudes.setText("Coincidencia descartada · " + reporte.getCodigo() + " queda abierto.");
        });
        JButton pedirEvidencia = interfaz.boton("Solicitar evidencia", () -> {
            ReporteExtravio reporte = solicitudes.seleccionado();
            gestor.solicitarEvidencia(reporte.getCodigo());
            interfaz.actualizarTrasCambios();
            avisoSolicitudes.setText("Evidencia solicitada · " + reporte.getCodigo() + " sigue en revisión.");
        });
        aprobar.setToolTipText("Aprueba cuando hayas comprobado la propiedad del objeto.");

        JPanel acciones = new JPanel(new BorderLayout(10, 0));
        acciones.setOpaque(false);
        acciones.add(avisoSolicitudes, BorderLayout.CENTER);
        acciones.add(barra(aprobar, descartar, pedirEvidencia), BorderLayout.LINE_END);
        JPanel revision = new JPanel(new BorderLayout(0, 8));
        revision.setOpaque(false);
        revision.add(comparacion, BorderLayout.CENTER);
        revision.add(acciones, BorderLayout.SOUTH);
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(listado, BorderLayout.CENTER);
        panel.add(revision, BorderLayout.SOUTH);

        // Al elegir una solicitud, el panel muestra los datos para comparar y activa sus botones.
        solicitudes.alSeleccionar(reporte -> {
            mostrarComparacion(reporte);
            boolean disponible = reporte != null;
            aprobar.setEnabled(disponible);
            descartar.setEnabled(disponible);
            pedirEvidencia.setEnabled(disponible);
            avisoSolicitudes.setText(disponible ? "" : GUIA_SOLICITUDES);
        });
        aprobar.setEnabled(false);
        descartar.setEnabled(false);
        pedirEvidencia.setEnabled(false);
        mostrarComparacion(null);
        return panel;
    }

    // La fila seleccionada indica qué reporte se va a ver, corregir, borrar o marcar como
    // entregado.
    private JPanel panelReportes() {
        reportes.anchoColumna(1, 132);
        reportes.anchoColumna(2, 150);
        reportes.anchoColumna(3, 123);
        reportes.anchoColumna(5, 170);
        JPanel panel = panelListado("Reportes de extravío",
                new JLabel("Selecciona un reporte para ver los datos y las acciones disponibles."), reportes);
        JButton ver = interfaz.boton("Ver detalle",
                () -> mostrarDetalle(Interfaz_swing.detalle(reportes.seleccionado())));
        JButton corregir = interfaz.boton("Corregir reporte", () -> {
            FormularioRegistros_swing.reporte(this, gestor, reportes.seleccionado(),
                    registro -> interfaz.actualizarTrasCambios());
        });
        // El panel pide confirmación antes de que el gestor borre un reporte.
        JButton eliminar = interfaz.boton("Eliminar registro erróneo", () -> {
            ReporteExtravio reporte = reportes.seleccionado();
            if (Dialogos_swing.confirmarEliminacion(this, "Eliminar reporte",
                    "¿Eliminar el reporte duplicado o erróneo " + reporte.getCodigo() + "?")) {
                gestor.eliminarReporte(reporte.getCodigo());
                interfaz.actualizarTrasCambios();
            }
        });
        // El panel pregunta si el objeto se entregó en persona antes de guardar el cambio.
        JButton entregar = interfaz.boton("Registrar entrega", () -> {
            ReporteExtravio reporte = reportes.seleccionado();
            if (Dialogos_swing.confirmar(this, "Registrar entrega",
                    "¿Se entregó físicamente el hallazgo " + reporte.getCodigoHallazgo() + "?")) {
                gestor.registrarEntrega(reporte.getCodigo());
                interfaz.actualizarTrasCambios();
            }
        });
        // Un reporte abierto se puede corregir o borrar. El botón de entrega se activa cuando
        // está listo para entregar.
        reportes.alSeleccionar(reporte -> {
            ReporteExtravio.Estado estado = reporte == null ? null : reporte.getEstado();
            ver.setEnabled(estado != null);
            corregir.setEnabled(estado == ReporteExtravio.Estado.ABIERTO);
            eliminar.setEnabled(estado == ReporteExtravio.Estado.ABIERTO);
            entregar.setEnabled(estado == ReporteExtravio.Estado.LISTO_PARA_ENTREGA);
        });
        ver.setEnabled(false);
        corregir.setEnabled(false);
        eliminar.setEnabled(false);
        entregar.setEnabled(false);
        panel.add(barra(entregar, ver, corregir, eliminar), BorderLayout.SOUTH);
        return panel;
    }

    // Desde esta tabla se puede registrar un hallazgo nuevo o abrir uno para corregirlo.
    private JPanel panelHallazgos() {
        hallazgos.anchoColumna(1, 154);
        hallazgos.anchoColumna(2, 106);
        hallazgos.anchoColumna(4, 106);
        hallazgos.anchoColumna(5, 190);
        JPanel panel = panelListado("Hallazgos", new JLabel("En custodia y devueltos"), hallazgos);
        JButton crear = interfaz.boton("Registrar un hallazgo",
                () -> FormularioRegistros_swing.hallazgo(this, gestor, null, interfaz::actualizarTrasCambios));
        JButton ver = interfaz.boton("Ver detalle", () -> mostrarDetalle(Interfaz_swing.detalle(hallazgos.seleccionado())));
        JButton corregir = interfaz.boton("Corregir hallazgo",
                () -> FormularioRegistros_swing.hallazgo(this, gestor, hallazgos.seleccionado(), interfaz::actualizarTrasCambios));
        JButton eliminar = interfaz.boton("Eliminar registro erróneo", () -> {
            ObjetoEncontrado hallazgo = hallazgos.seleccionado();
            if (Dialogos_swing.confirmarEliminacion(this, "Eliminar hallazgo",
                    "¿Eliminar el hallazgo duplicado o erróneo " + hallazgo.getCodigo() + "?")) {
                gestor.eliminarHallazgo(hallazgo.getCodigo());
                interfaz.actualizarTrasCambios();
            }
        });
        // La pantalla activa los botones si el objeto está en custodia. Al guardar o borrar, el
        // gestor también revisa si está asociado a un reporte.
        hallazgos.alSeleccionar(hallazgo -> {
            boolean enCustodia = hallazgo != null && hallazgo.getEstado() == ObjetoEncontrado.Estado.EN_CUSTODIA;
            ver.setEnabled(hallazgo != null);
            corregir.setEnabled(enCustodia);
            eliminar.setEnabled(enCustodia);
        });
        ver.setEnabled(false);
        corregir.setEnabled(false);
        eliminar.setEnabled(false);
        panel.add(barra(crear, ver, corregir, eliminar), BorderLayout.SOUTH);
        return panel;
    }

    // El panel vuelve a llenar las tablas con los datos actuales del gestor.
    void actualizar() {
        solicitudes.mostrar(gestor::listarSolicitudesPendientes);
        reportes.mostrar(gestor::listarReportes);
        hallazgos.mostrar(gestor::listarHallazgos);
        int cantidad = solicitudes.cantidad();
        resumenSolicitudes.setText(cantidad + (cantidad == 1 ? " pendiente" : " pendientes"));
        avisoSolicitudes.setText(cantidad == 0 ? "No hay solicitudes por revisar." : GUIA_SOLICITUDES);
    }

    // Se busca el hallazgo de la solicitud para mostrarlo junto al reporte.
    private void mostrarComparacion(ReporteExtravio reporte) {
        comparacion.mostrar(reporte, reporte == null ? null : gestor.consultarHallazgo(reporte.getCodigoHallazgo()));
    }

    // Se abre una ventana con los detalles del registro.
    private void mostrarDetalle(String detalle) {
        Dialogos_swing.aviso(this, "Detalle del registro", detalle);
    }

    // Cada pestaña usa el mismo diseño para el título y la tabla.
    private static JPanel panelListado(String nombre, JLabel resumen, TablaRegistros_swing<?> tabla) {
        JLabel titulo = new JLabel(nombre);
        Estilo_swing.titulo(titulo, 15f);
        Estilo_swing.textoSecundario(resumen);
        JPanel encabezado = new JPanel(new BorderLayout(10, 0));
        encabezado.setOpaque(false);
        encabezado.setBorder(Estilo_swing.espacio(3, 0));
        encabezado.add(titulo, BorderLayout.LINE_START);
        encabezado.add(resumen, BorderLayout.LINE_END);
        JPanel panel = Estilo_swing.tarjeta(14);
        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(tabla, BorderLayout.CENTER);
        return panel;
    }

    // Los botones quedan juntos y la acción principal se resalta.
    private static JPanel barra(JButton principal, JButton... secundarios) {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        barra.setOpaque(false);
        for (JButton boton : secundarios) {
            Estilo_swing.boton(boton, false);
            barra.add(boton);
        }
        Estilo_swing.boton(principal, true);
        barra.add(principal);
        return barra;
    }

    // Aquí se decide cómo se dibuja la pestaña que está seleccionada.
    private static final class Pestanas extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(7, 14, 7, 14);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(0, 0, 10, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics grafico, int ubicacion, int indice,
                int x, int y, int ancho, int alto, boolean seleccionada) {
            if (seleccionada) {
                Graphics2D g = Estilo_swing.suavizado(grafico);
                g.setColor(Estilo_swing.SELECCION);
                g.fillRoundRect(x, y, ancho, alto, 14, 14);
                g.dispose();
            }
        }

        @Override
        protected void paintTabBorder(Graphics grafico, int ubicacion, int indice,
                int x, int y, int ancho, int alto, boolean seleccionada) {
            // El fondo de color indica cuál pestaña está abierta.
        }

        @Override
        protected void paintContentBorder(Graphics grafico, int ubicacion, int indice) {
            // Cada tarjeta ya dibuja su propio borde.
        }
    }
}
