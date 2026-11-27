// Esta clase arma las ventanas pequeñas de aviso, error y confirmación. Una de ellas pregunta si
// se quiere borrar un registro.

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

final class Dialogos_swing {
    // El tipo de mensaje define qué botones aparecen y cómo se ve la ventana.
    private enum Tipo { AVISO, ERROR, CONFIRMACION, ELIMINACION }

    private Dialogos_swing() {
    }

    static void aviso(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, mensaje, Tipo.AVISO);
    }

    static void error(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, mensaje, Tipo.ERROR);
    }

    static boolean confirmar(Component padre, String titulo, String mensaje) {
        return mostrar(padre, titulo, mensaje, Tipo.CONFIRMACION);
    }

    static boolean confirmarEliminacion(Component padre, String titulo, String mensaje) {
        return mostrar(padre, titulo, mensaje, Tipo.ELIMINACION);
    }

    // Si la ventana pide confirmación, el método devuelve true cuando se pulsa el botón de
    // aceptar.
    private static boolean mostrar(Component padre, String titulo, String mensaje, Tipo tipo) {
        Ventana dialogo = new Ventana(padre, titulo);
        boolean solicitaConfirmacion = tipo == Tipo.CONFIRMACION || tipo == Tipo.ELIMINACION;
        JButton aceptar = new JButton(solicitaConfirmacion ? titulo : "Aceptar");
        if (tipo == Tipo.ELIMINACION) {
            Estilo_swing.botonEliminar(aceptar);
        } else {
            Estilo_swing.boton(aceptar, true);
        }
        aceptar.addActionListener(evento -> {
            dialogo.aceptado = true;
            dialogo.dispose();
        });

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        acciones.setBackground(Estilo_swing.PANEL);
        acciones.setBorder(Estilo_swing.espacio(10, 8));
        JButton predeterminado = aceptar;
        // En las confirmaciones, Cancelar queda como opción inicial.
        if (solicitaConfirmacion) {
            JButton cancelar = new JButton("Cancelar");
            Estilo_swing.boton(cancelar, false);
            cancelar.addActionListener(evento -> dialogo.dispose());
            acciones.add(cancelar);
            predeterminado = cancelar;
        }
        acciones.add(aceptar);

        dialogo.add(Estilo_swing.encabezadoDialogo(titulo), BorderLayout.NORTH);
        dialogo.add(contenido(mensaje, tipo == Tipo.ERROR || tipo == Tipo.ELIMINACION), BorderLayout.CENTER);
        dialogo.add(acciones, BorderLayout.SOUTH);
        dialogo.getRootPane().setDefaultButton(predeterminado);
        dialogo.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");
        dialogo.getRootPane().getActionMap().put("cerrar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                dialogo.dispose();
            }
        });
        dialogo.setResizable(false);
        dialogo.pack();
        dialogo.setLocationRelativeTo(padre);
        SwingUtilities.invokeLater(predeterminado::requestFocusInWindow);
        dialogo.setVisible(true);
        return dialogo.aceptado;
    }

    // Si el mensaje es largo, se puede bajar para leer el resto.
    private static JPanel contenido(String mensaje, boolean destacar) {
        Color fondo = destacar ? Estilo_swing.FONDO_ERROR : Estilo_swing.PANEL;
        JTextArea texto = new JTextArea(mensaje);
        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        Estilo_swing.texto(texto, fondo, Estilo_swing.TEXTO, 14f);
        texto.setCaretPosition(0);
        texto.getAccessibleContext().setAccessibleName("Mensaje del diálogo");

        int ancho = 426;
        texto.setSize(ancho, Short.MAX_VALUE);
        JScrollPane desplazamiento = new JScrollPane(texto,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.setBorder(null);
        Estilo_swing.desplazamiento(desplazamiento);
        desplazamiento.setPreferredSize(new Dimension(ancho, Math.min(224, texto.getPreferredSize().height)));
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
        JPanel tarjeta = Estilo_swing.tarjeta(14);
        tarjeta.setBackground(fondo);
        tarjeta.add(desplazamiento, BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setBackground(Estilo_swing.FONDO);
        cuerpo.setBorder(Estilo_swing.espacio(14, 16));
        cuerpo.add(tarjeta, BorderLayout.CENTER);
        return cuerpo;
    }

    // La ventana espera hasta que se cierre y guarda si se pulsó el botón para aceptar.
    private static final class Ventana extends JDialog {
        private static final long serialVersionUID = 1L;
        private boolean aceptado;

        private Ventana(Component padre, String titulo) {
            super(padre == null ? null : SwingUtilities.getWindowAncestor(padre), titulo,
                    Dialog.ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        }
    }
}
