// Esta parte pone lado a lado el reporte del estudiante y el objeto encontrado. Así el encargado
// puede comparar los datos y las pistas.

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

final class ComparacionSolicitud_swing extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient Ficha reporte = new Ficha("Reporte del estudiante");
    private final transient Ficha hallazgo = new Ficha("Hallazgo vinculado");

    // Cada cuadro ocupa el mismo espacio.
    ComparacionSolicitud_swing() {
        super(new GridLayout(1, 2, 12, 0));
        setOpaque(false);
        add(reporte.panel);
        add(hallazgo.panel);
    }

    // Si hay una solicitud elegida, la pantalla muestra los dos registros. Si se quita la
    // selección, limpia los cuadros.
    void mostrar(ReporteExtravio extravio, ObjetoEncontrado encontrado) {
        if (extravio == null) {
            reporte.mostrar("", "", "");
            hallazgo.mostrar("", "", "");
            return;
        }

        String datosReporte = "Objeto extraviado: " + extravio.getNombreObjeto() + "\n"
                + "Fecha y lugar: " + extravio.getFecha() + " · " + extravio.getLugar() + "\n"
                + "Descripción del objeto: " + extravio.getDescripcion() + "\n"
                + "Estado: " + extravio.getEstado();
        if (extravio.getVerificacion() != null) {
            datosReporte += "\nVerificación registrada: " + extravio.getVerificacion();
        }
        String datosHallazgo = "Objeto hallado: " + encontrado.getNombreObjeto() + "\n"
                + "Fecha y lugar: " + encontrado.getFecha() + " · " + encontrado.getLugar() + "\n"
                + "Descripción del objeto: " + encontrado.getDescripcionPublica() + "\n"
                + "Estado: " + encontrado.getEstado() + "\n"
                + "Punto de custodia: " + encontrado.getPuntoCustodia();

        // Cada cuadro muestra el código, la pista y los datos del registro que le toca.
        reporte.mostrar(extravio.getCodigo(), extravio.getPistaPropiedad(), datosReporte);
        hallazgo.mostrar(encontrado.getCodigo(), encontrado.getDetalleReservado(), datosHallazgo);
    }

    // El reporte y el hallazgo usan el mismo tipo de cuadro.
    private static final class Ficha {
        private final JPanel panel = Estilo_swing.tarjeta(10);
        private final JLabel codigo = new JLabel();
        private final JTextArea pista = texto(3);
        private final JTextArea datos = texto(3);

        private Ficha(String nombre) {
            JLabel titulo = new JLabel(nombre);
            Estilo_swing.titulo(titulo, 15f);
            Estilo_swing.titulo(codigo, 13f);
            codigo.setForeground(Estilo_swing.SECUNDARIO);
            JPanel encabezado = new JPanel(new BorderLayout(8, 0));
            encabezado.setOpaque(false);
            encabezado.add(titulo, BorderLayout.LINE_START);
            encabezado.add(codigo, BorderLayout.LINE_END);
            panel.add(encabezado, BorderLayout.NORTH);

            JLabel etiqueta = new JLabel("Pista de propiedad");
            Estilo_swing.titulo(etiqueta, 13f);
            etiqueta.setLabelFor(pista);
            pista.setBackground(Estilo_swing.SELECCION);
            pista.getAccessibleContext().setAccessibleName("Pista de propiedad · " + nombre);
            JPanel destacado = new JPanel(new BorderLayout(0, 4));
            destacado.setBackground(Estilo_swing.SELECCION);
            destacado.setBorder(Estilo_swing.espacio(5, 9));
            destacado.add(etiqueta, BorderLayout.NORTH);
            destacado.add(desplazamiento(pista), BorderLayout.CENTER);

            datos.setForeground(Estilo_swing.SECUNDARIO);
            datos.getAccessibleContext().setAccessibleName("Datos · " + nombre);
            JPanel contenido = new JPanel(new BorderLayout(0, 8));
            contenido.setOpaque(false);
            contenido.add(destacado, BorderLayout.NORTH);
            contenido.add(desplazamiento(datos), BorderLayout.CENTER);
            panel.add(contenido, BorderLayout.CENTER);
        }

        // El cuadro muestra el texto nuevo desde el principio.
        private void mostrar(String identificador, String propiedad, String detalle) {
            codigo.setText(identificador);
            pista.setText(!identificador.isEmpty() && propiedad.isBlank() ? "Sin pista registrada" : propiedad);
            pista.setCaretPosition(0);
            datos.setText(detalle);
            datos.setCaretPosition(0);
        }

        // Aquí se prepara el espacio donde se lee el texto.
        private static JTextArea texto(int filas) {
            JTextArea texto = new JTextArea(filas, 18);
            texto.setEditable(false);
            texto.setLineWrap(true);
            texto.setWrapStyleWord(true);
            Estilo_swing.texto(texto, Estilo_swing.PANEL, Estilo_swing.TEXTO, 13f);
            return texto;
        }

        private static JScrollPane desplazamiento(JTextArea texto) {
            JScrollPane panel = new JScrollPane(texto, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            panel.setBorder(Estilo_swing.espacio(0, 0));
            Estilo_swing.desplazamiento(panel);
            return panel;
        }
    }
}
