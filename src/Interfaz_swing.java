// Aquí se arma la ventana principal. Desde ella se puede pasar de la vista del estudiante a la
// del encargado. Las dos usan el mismo gestor para trabajar con los datos.

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

final class Interfaz_swing extends JPanel {
    private static final long serialVersionUID = 1L;
    private final PanelEstudiante_swing estudiante;
    private final PanelEncargado_swing encargado;

    // CardLayout permite poner las dos vistas en el mismo espacio y mostrar una a la vez.
    private Interfaz_swing(GestorObjetosPerdidos gestor, Icon logo) {
        super(new BorderLayout());
        estudiante = new PanelEstudiante_swing(gestor, this);
        encargado = new PanelEncargado_swing(gestor, this);

        CardLayout vistas = new CardLayout();
        JPanel contenido = new JPanel(vistas);
        contenido.add(estudiante, "Estudiante");
        contenido.add(encargado, "Encargado");
        add(contenido, BorderLayout.CENTER);

        JLabel titulo = new JLabel("ITM - Objetos Perdidos", logo, SwingConstants.LEADING);
        Estilo_swing.titulo(titulo, 21f);
        titulo.setIconTextGap(12);
        titulo.setOpaque(true);
        titulo.setForeground(Color.WHITE);
        titulo.setBackground(Estilo_swing.CABECERA);
        titulo.setBorder(Estilo_swing.espacio(14, 20));

        JButton reportar = boton("Reportar un extravío", estudiante::reportar);
        Estilo_swing.boton(reportar, true);
        reportar.setIcon(Icono.MAS);
        reportar.setIconTextGap(6);
        // Al cambiar de opción con estos botones, la ventana muestra la vista elegida.
        JToggleButton rolEstudiante = new JToggleButton("Estudiante", true);
        JToggleButton rolEncargado = new JToggleButton("Encargado");
        ButtonGroup roles = new ButtonGroup();
        roles.add(rolEstudiante);
        roles.add(rolEncargado);
        Estilo_swing.pestana(rolEstudiante);
        Estilo_swing.pestana(rolEncargado);
        rolEstudiante.addItemListener(evento -> {
            boolean mostrarEstudiante = rolEstudiante.isSelected();
            vistas.show(contenido, mostrarEstudiante ? "Estudiante" : "Encargado");
            reportar.setVisible(mostrarEstudiante);
        });

        JPanel selector = new JPanel();
        selector.setLayout(new BoxLayout(selector, BoxLayout.X_AXIS));
        selector.setOpaque(false);
        selector.add(rolEstudiante);
        selector.add(Box.createHorizontalStrut(8));
        selector.add(rolEncargado);
        JPanel navegacion = new JPanel(new BorderLayout(12, 0));
        navegacion.setBackground(Estilo_swing.PANEL);
        navegacion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo_swing.BORDE),
                Estilo_swing.espacio(10, 20)));
        navegacion.add(selector, BorderLayout.LINE_START);
        navegacion.add(reportar, BorderLayout.LINE_END);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(navegacion, BorderLayout.CENTER);
        add(encabezado, BorderLayout.NORTH);
    }

    // Con invokeLater, Swing crea la ventana en el hilo que usa para manejar la interfaz.
    static void abrir(GestorObjetosPerdidos gestor, Path archivoLogo) {
        Icon logo = cargarLogo(archivoLogo);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException error) {
                // Si falla el estilo del sistema, se usa el que ya trae Swing.
            }
            JFrame ventana = new JFrame("ITM - Objetos Perdidos");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setContentPane(new Interfaz_swing(gestor, logo));
            ventana.setMinimumSize(new Dimension(820, 640));
            ventana.setSize(ventana.getMinimumSize());
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }

    // Aquí se abre la imagen del logo y se prepara la parte que irá en la cabecera.
    private static Icon cargarLogo(Path archivo) {
        try {
            BufferedImage original = ImageIO.read(archivo.toFile());
            if (original != null) {
                // La imagen se recorta para usar el símbolo del ITM en el espacio del logo.
                int izquierda = original.getWidth() * 22 / 100;
                int derecha = original.getWidth() * 80 / 100;
                int arriba = original.getHeight() * 19 / 100;
                int abajo = original.getHeight() * 48 / 100;
                BufferedImage logo = new BufferedImage(48, 36, BufferedImage.TYPE_INT_ARGB);
                Graphics2D grafico = logo.createGraphics();
                try {
                    grafico.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    grafico.clip(new RoundRectangle2D.Double(0, 6, 48, 24, 10, 10));
                    grafico.drawImage(original, 0, 6, 48, 30, izquierda, arriba, derecha, abajo, null);
                } finally {
                    grafico.dispose();
                }
                return new ImageIcon(logo);
            }
        } catch (IOException error) {
            // Si falla la lectura de la imagen, se puede mostrar el icono de caja.
        }
        return Icono.CAJA;
    }

    // Cuando cambia un registro, la ventana actualiza las dos pantallas con los datos actuales.
    void actualizarTrasCambios() {
        encargado.actualizar();
        estudiante.actualizar();
    }

    // Aquí se define lo que hace cada botón. Si ocurre un error, aparece un aviso.
    JButton boton(String titulo, Runnable accion) {
        JButton boton = new JButton(titulo);
        boton.addActionListener(evento -> {
            try {
                accion.run();
            } catch (IllegalArgumentException | IllegalStateException error) {
                Dialogos_swing.error(this, "No se pudo completar la acción", error.getMessage());
            } catch (UncheckedIOException error) {
                Dialogos_swing.error(this, "Error al guardar",
                        "No se pudo guardar el último cambio. Se cerrará la sesión para conservar "
                                + "el último guardado válido.\n" + error.getCause().getMessage());
                Window ventana = SwingUtilities.getWindowAncestor(this);
                if (ventana != null) {
                    ventana.dispose();
                }
            }
        });
        return boton;
    }

    // Aquí se prepara el texto que aparece al abrir el detalle del reporte.
    static String detalle(ReporteExtravio reporte) {
        String detalle = "Reporte " + reporte.getCodigo() + "\n"
                + "Objeto extraviado: " + reporte.getNombreObjeto() + "\n"
                + "Fecha y lugar: " + reporte.getFecha() + " · " + reporte.getLugar() + "\n"
                + "Descripción del objeto: " + reporte.getDescripcion() + "\n"
                + "Pista de propiedad: " + textoPista(reporte.getPistaPropiedad()) + "\n"
                + "Estado: " + reporte.getEstado();
        if (reporte.getVerificacion() != null) {
            detalle += "\nVerificación registrada: " + reporte.getVerificacion();
        }
        return detalle;
    }

    // El detalle del hallazgo incluye la pista y el lugar donde está guardado.
    static String detalle(ObjetoEncontrado hallazgo) {
        return "Hallazgo " + hallazgo.getCodigo() + "\n"
                + "Objeto hallado: " + hallazgo.getNombreObjeto() + "\n"
                + "Fecha y lugar: " + hallazgo.getFecha() + " · " + hallazgo.getLugar() + "\n"
                + "Descripción del objeto: " + hallazgo.getDescripcionPublica() + "\n"
                + "Pista de propiedad: " + textoPista(hallazgo.getDetalleReservado()) + "\n"
                + "Estado: " + hallazgo.getEstado() + "\n"
                + "Punto de custodia: " + hallazgo.getPuntoCustodia();
    }

    // Si falta la pista, aparece un mensaje que lo indica.
    private static String textoPista(String pista) {
        return pista.isBlank() ? "Sin pista registrada" : pista;
    }

    // Aquí se dibujan los iconos de la caja y del botón para agregar.
    private enum Icono implements Icon {
        CAJA(36), MAS(15);

        private final int tamano;

        Icono(int tamano) {
            this.tamano = tamano;
        }

        @Override public int getIconWidth() { return tamano; }
        @Override public int getIconHeight() { return tamano; }

        @Override
        public void paintIcon(Component componente, Graphics grafico, int x, int y) {
            Graphics2D g = Estilo_swing.suavizado(grafico);
            g.translate(x, y);
            g.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (this == MAS) {
                g.setColor(componente.getForeground());
                g.drawLine(3, 7, 11, 7);
                g.drawLine(7, 3, 7, 11);
            } else {
                g.setColor(new Color(0x2C4975));
                g.fillRoundRect(0, 0, 36, 36, 18, 18);
                g.setColor(Color.WHITE);
                g.drawPolyline(new int[]{23, 23, 17, 11, 11, 17, 20}, new int[]{17, 15, 11, 15, 22, 26, 24}, 7);
                g.drawPolyline(new int[]{11, 17, 23}, new int[]{15, 19, 15}, 3);
                g.drawLine(17, 19, 17, 26);
                g.drawLine(14, 13, 20, 17);
                g.drawOval(19, 19, 5, 5);
                g.drawLine(23, 23, 26, 26);
            }
            g.dispose();
        }
    }
}
