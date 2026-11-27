// Aquí se define cómo se ve la aplicación. Tiene los colores, el estilo de los botones y la forma
// de los cuadros, campos y ventanas.

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;

final class Estilo_swing {
    // Estos colores se usan en varias partes, como el fondo, los textos y los avisos.
    static final Color FONDO = new Color(0x171F2E);
    static final Color PANEL = new Color(0x202A3D);
    static final Color CABECERA = new Color(0x142B51);
    static final Color TEXTO = new Color(0xEEF3FC);
    static final Color SECUNDARIO = new Color(0xB6C4DB);
    static final Color BORDE = new Color(0x495975);
    static final Color AZUL = new Color(0x194FBD);
    static final Color ACENTO = new Color(0xA9C6FF);
    static final Color SELECCION = new Color(0x2E4571);
    static final Color ERROR = new Color(0xFFB3BD);
    static final Color FONDO_ERROR = new Color(0x402733);
    private static final Color AZUL_ACTIVO = new Color(0x2560D1);
    private static final Color ROJO = new Color(0x9C2634);
    private static final Color ROJO_ACTIVO = new Color(0xB13345);
    private static final Color INACTIVO = new Color(0x91A2BF);

    private enum TipoBoton { SECUNDARIO, PRINCIPAL, ELIMINAR, PESTANA }

    private Estilo_swing() {
    }

    // Se usa la misma letra con el tamaño y el estilo que necesita cada parte.
    static Font fuente(float tamano, int estilo) {
        return new Font("Segoe UI", estilo, 1).deriveFont(tamano);
    }

    // Aquí se arma un cuadro con fondo y espacio alrededor del contenido.
    static JPanel tarjeta(int margen) {
        JPanel panel = new JPanel(new BorderLayout(0, margen == 0 ? 0 : 8)) {
            @Override
            protected void paintComponent(Graphics grafico) {
                super.paintComponent(grafico);
                superficie(grafico, this, 20, null);
            }
        };
        panel.setOpaque(false);
        panel.setBackground(PANEL);
        panel.setBorder(contorno(BORDE, 20, margen, margen));
        return panel;
    }

    // Se dibuja el fondo redondeado de la etiqueta de estado.
    static JLabel etiquetaRedondeada() {
        return new JLabel() {
            @Override
            protected void paintComponent(Graphics grafico) {
                superficie(grafico, this, getHeight(), null);
                super.paintComponent(grafico);
            }
        };
    }

    // Aquí se prepara el estilo del campo donde el usuario puede escribir.
    static JTextField campoTexto(int columnas) {
        JTextField campo = new JTextField(columnas) {
            @Override
            protected void paintComponent(Graphics grafico) {
                superficie(grafico, this, 12, null);
                super.paintComponent(grafico);
            }
        };
        campo.setOpaque(false);
        texto(campo, FONDO, TEXTO, 14f);
        return campo;
    }

    // Se ajusta el color del fondo, el del texto y la letra.
    static void texto(JTextComponent campo, Color fondo, Color frente, float tamano) {
        campo.setBackground(fondo);
        campo.setForeground(frente);
        campo.setCaretColor(TEXTO);
        campo.setSelectionColor(SELECCION);
        campo.setSelectedTextColor(TEXTO);
        campo.setFont(fuente(tamano, Font.PLAIN));
    }

    // Aquí se cambia el aspecto de las barras que sirven para bajar o subir.
    static void desplazamiento(JScrollPane panel) {
        panel.setBackground(PANEL);
        barra(panel.getVerticalScrollBar());
        barra(panel.getHorizontalScrollBar());
    }

    // Aquí se dibujan las partes visibles de la barra.
    private static void barra(JScrollBar barra) {
        barra.setUI(new BasicScrollBarUI() {
            @Override protected JButton createDecreaseButton(int direccion) { return flecha(direccion); }
            @Override protected JButton createIncreaseButton(int direccion) { return flecha(direccion); }

            private JButton flecha(int direccion) {
                JButton boton = new BasicArrowButton(direccion, FONDO, FONDO, SECUNDARIO, FONDO);
                boton.setBorder(espacio(0, 0));
                return boton;
            }

            @Override
            protected void paintTrack(Graphics grafico, JComponent componente, Rectangle pista) {
                grafico.setColor(FONDO);
                grafico.fillRect(pista.x, pista.y, pista.width, pista.height);
            }

            @Override
            protected void paintThumb(Graphics grafico, JComponent componente, Rectangle control) {
                if (control.isEmpty() || !componente.isEnabled()) {
                    return;
                }
                Graphics2D g = suavizado(grafico);
                g.setColor(isThumbRollover() || isDragging ? SECUNDARIO : BORDE);
                g.fillRoundRect(control.x + 2, control.y + 2, control.width - 4, control.height - 4, 8, 8);
                g.dispose();
            }
        });
        barra.setPreferredSize(new Dimension(14, 14));
    }

    // El campo tiene un borde redondeado y un espacio entre el texto y ese borde.
    static Border contorno(Color color, int arco, int vertical, int horizontal) {
        Border linea = new AbstractBorder() {
            @Override
            public void paintBorder(Component componente, Graphics grafico, int x, int y, int ancho, int alto) {
                Graphics2D g = suavizado(grafico);
                g.setColor(color);
                g.drawRoundRect(x, y, ancho - 1, alto - 1, arco, arco);
                g.dispose();
            }

            @Override
            public Insets getBorderInsets(Component componente, Insets insets) {
                insets.set(1, 1, 1, 1);
                return insets;
            }
        };
        return BorderFactory.createCompoundBorder(linea, espacio(vertical, horizontal));
    }

    // Se deja espacio alrededor del elemento.
    static Border espacio(int vertical, int horizontal) {
        return BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal);
    }

    static void titulo(JLabel etiqueta, float tamano) {
        etiqueta.setForeground(TEXTO);
        etiqueta.setFont(fuente(tamano, Font.BOLD));
    }

    static void textoSecundario(JLabel etiqueta) {
        etiqueta.setForeground(SECUNDARIO);
        etiqueta.setFont(fuente(13f, Font.PLAIN));
    }

    // Aquí se arma el título que usan las ventanas pequeñas.
    static JLabel encabezadoDialogo(String titulo) {
        JLabel encabezado = new JLabel(titulo);
        titulo(encabezado, 19f);
        encabezado.setOpaque(true);
        encabezado.setForeground(Color.WHITE);
        encabezado.setBackground(CABECERA);
        encabezado.setBorder(espacio(14, 18));
        return encabezado;
    }

    // Se elige si el botón se verá como principal o secundario.
    static void boton(AbstractButton boton, boolean principal) {
        boton(boton, principal ? TipoBoton.PRINCIPAL : TipoBoton.SECUNDARIO);
    }

    // Un color distinto ayuda a reconocer el botón de borrar.
    static void botonEliminar(AbstractButton boton) {
        boton(boton, TipoBoton.ELIMINAR);
    }

    // El estilo de pestaña sirve para escoger entre Estudiante y Encargado.
    static void pestana(AbstractButton boton) {
        boton(boton, TipoBoton.PESTANA);
    }

    // El botón se vuelve a dibujar según su estado.
    private static void boton(AbstractButton boton, TipoBoton tipo) {
        boton.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics grafico, JComponent componente) {
                superficie(grafico, componente, 14, tipo == TipoBoton.SECUNDARIO ? BORDE : null);
                super.paint(grafico, componente);
            }

            @Override
            protected void paintFocus(Graphics grafico, AbstractButton componente, Rectangle vista,
                    Rectangle texto, Rectangle icono) {
                Graphics2D g = suavizado(grafico);
                g.setColor(ACENTO);
                g.drawRoundRect(2, 2, componente.getWidth() - 5, componente.getHeight() - 5, 10, 10);
                g.dispose();
            }

            @Override
            protected void paintText(Graphics grafico, AbstractButton componente, Rectangle area, String texto) {
                if (componente.isEnabled()) {
                    super.paintText(grafico, componente, area, texto);
                    return;
                }
                grafico.setColor(INACTIVO);
                BasicGraphicsUtils.drawStringUnderlineCharAt(grafico, texto, componente.getDisplayedMnemonicIndex(),
                        area.x, area.y + grafico.getFontMetrics().getAscent());
            }
        });
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setRolloverEnabled(true);
        boton.setFont(fuente(13f, Font.BOLD));
        boton.setBorder(espacio(9, 12));
        boton.getModel().addChangeListener(evento -> aplicarColores(boton, tipo));
        aplicarColores(boton, tipo);
    }

    // El color depende del tipo de botón y de si está seleccionado, presionado o desactivado.
    private static void aplicarColores(AbstractButton boton, TipoBoton tipo) {
        var modelo = boton.getModel();
        boolean activo = modelo.isPressed() || modelo.isRollover();
        if (!modelo.isEnabled()) {
            boton.setBackground(FONDO);
            boton.setForeground(INACTIVO);
            return;
        }
        switch (tipo) {
            case PRINCIPAL -> {
                boton.setBackground(activo ? AZUL_ACTIVO : AZUL);
                boton.setForeground(Color.WHITE);
            }
            case ELIMINAR -> {
                boton.setBackground(activo ? ROJO_ACTIVO : ROJO);
                boton.setForeground(Color.WHITE);
            }
            case SECUNDARIO, PESTANA -> {
                boolean resaltado = modelo.isSelected() || activo;
                boton.setBackground(resaltado ? SELECCION : PANEL);
                boton.setForeground(tipo == TipoBoton.PESTANA ? (resaltado ? ACENTO : SECUNDARIO) : TEXTO);
            }
        }
    }

    // Se dibuja el fondo y el borde redondeado del elemento.
    private static void superficie(Graphics grafico, JComponent componente, int arco, Color linea) {
        Graphics2D g = suavizado(grafico);
        g.setColor(componente.getBackground());
        g.fillRoundRect(0, 0, componente.getWidth(), componente.getHeight(), arco, arco);
        if (linea != null) {
            g.setColor(linea);
            g.drawRoundRect(0, 0, componente.getWidth() - 1, componente.getHeight() - 1, arco, arco);
        }
        g.dispose();
    }

    // Este ajuste hace que las curvas del dibujo se vean más suaves.
    static Graphics2D suavizado(Graphics grafico) {
        Graphics2D g = (Graphics2D) grafico.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }
}

