// Aquí están los formularios para registrar y corregir reportes o hallazgos. El formulario reúne
// los datos, se los pasa al gestor y muestra un aviso si hay algo que corregir.

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class FormularioRegistros_swing {
    private final Campo objeto;
    private final Campo fecha;
    private final Campo lugar;
    private final Campo descripcion;
    private final Campo pista;
    private final Campo custodia;
    private final JLabel errorGeneral = new JLabel();
    private Runnable despuesDeCerrar = () -> { };

    // El formulario cambia sus campos según lo que se va a registrar. Solo el hallazgo pide el
    // lugar de custodia.
    private FormularioRegistros_swing(boolean hallazgo) {
        objeto = new Campo(hallazgo ? "Objeto hallado" : "Objeto extraviado", "");
        fecha = new Campo(hallazgo ? "Fecha del hallazgo" : "Fecha aproximada", "Formato AAAA-MM-DD.");
        lugar = new Campo(hallazgo ? "Lugar del hallazgo" : "Lugar aproximado", "");
        descripcion = new Campo("Descripción del objeto",
                hallazgo ? "Se muestra en la consulta de objetos en custodia." : "Ejemplo: termo azul de metal.");
        pista = new Campo("Pista de propiedad (opcional)",
                hallazgo ? "Dato reservado para el encargado. Ejemplo: iniciales grabadas bajo la tapa."
                        : "Se usa para verificar la propiedad. Ejemplo: iniciales grabadas bajo la tapa.");
        custodia = hallazgo ? new Campo("Punto de custodia", "") : null;
    }

    // Si ya hay un reporte, el formulario carga sus datos para corregirlos. Si anterior vale
    // null, se crea uno nuevo.
    static void reporte(Component padre, GestorObjetosPerdidos gestor, ReporteExtravio anterior,
            Consumer<ReporteExtravio> alGuardar) {
        FormularioRegistros_swing formulario = new FormularioRegistros_swing(false);
        if (anterior != null) {
            formulario.cargar(anterior.getNombreObjeto(), anterior.getFecha(), anterior.getLugar(),
                    anterior.getDescripcion(), anterior.getPistaPropiedad());
        }

        formulario.mostrar(padre, anterior == null ? "Reportar un extravío" : "Corregir reporte " + anterior.getCodigo(),
                dia -> {
                    if (anterior == null) {
                        ReporteExtravio nuevo = gestor.crearReporte(formulario.objeto.valor(), dia,
                                formulario.lugar.valor(), formulario.descripcion.valor(), formulario.pista.valor());
                        return () -> alGuardar.accept(nuevo);
                    }
                    gestor.corregirReporte(anterior.getCodigo(), formulario.objeto.valor(), dia,
                            formulario.lugar.valor(), formulario.descripcion.valor(), formulario.pista.valor());
                    return () -> alGuardar.accept(anterior);
                });
    }

    // El mismo formulario sirve para crear y corregir hallazgos. Incluye el lugar donde está
    // guardado el objeto.
    static void hallazgo(Component padre, GestorObjetosPerdidos gestor, ObjetoEncontrado anterior, Runnable alGuardar) {
        FormularioRegistros_swing formulario = new FormularioRegistros_swing(true);
        if (anterior != null) {
            formulario.cargar(anterior.getNombreObjeto(), anterior.getFecha(), anterior.getLugar(),
                    anterior.getDescripcionPublica(), anterior.getDetalleReservado());
            formulario.custodia.entrada.setText(anterior.getPuntoCustodia());
        }

        formulario.mostrar(padre, anterior == null ? "Registrar un hallazgo" : "Corregir hallazgo " + anterior.getCodigo(),
                dia -> {
                    if (anterior == null) {
                        gestor.registrarHallazgo(formulario.objeto.valor(), dia, formulario.lugar.valor(),
                                formulario.descripcion.valor(), formulario.pista.valor(), formulario.custodia.valor());
                    } else {
                        gestor.corregirHallazgo(anterior.getCodigo(), formulario.objeto.valor(), dia,
                                formulario.lugar.valor(), formulario.descripcion.valor(), formulario.pista.valor(),
                                formulario.custodia.valor());
                    }
                    return alGuardar;
                });
    }

    // Al editar, el formulario muestra los datos del registro para que se puedan cambiar.
    private void cargar(String nombre, LocalDate dia, String sitio, String detalle, String propiedad) {
        objeto.entrada.setText(nombre);
        fecha.entrada.setText(dia.toString());
        lugar.entrada.setText(sitio);
        descripcion.entrada.setText(detalle);
        pista.entrada.setText(propiedad);
    }

    // Mientras el formulario está abierto, se trabaja en él hasta guardarlo o cerrarlo.
    private void mostrar(Component padre, String titulo, Function<LocalDate, Runnable> guardar) {
        JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(padre), titulo,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel campos = new JPanel();
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        campos.setOpaque(false);
        campos.add(fila(objeto, fecha));
        campos.add(Box.createVerticalStrut(12));
        campos.add(custodia == null ? fila(lugar) : fila(lugar, custodia));
        campos.add(Box.createVerticalStrut(12));
        campos.add(fila(descripcion));
        campos.add(Box.createVerticalStrut(12));
        campos.add(fila(pista));

        JPanel tarjeta = Estilo_swing.tarjeta(14);
        tarjeta.add(campos, BorderLayout.NORTH);
        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setBackground(Estilo_swing.FONDO);
        cuerpo.setBorder(Estilo_swing.espacio(14, 16));
        cuerpo.add(tarjeta, BorderLayout.NORTH);
        JScrollPane desplazamiento = new JScrollPane(cuerpo,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.setBorder(null);
        Estilo_swing.desplazamiento(desplazamiento);
        desplazamiento.setPreferredSize(new Dimension(620, cuerpo.getPreferredSize().height));
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);

        // Guardar revisa e intenta aplicar el cambio. Cancelar cierra el formulario.
        JButton aceptar = new JButton("Guardar");
        JButton cancelar = new JButton("Cancelar");
        Estilo_swing.boton(aceptar, true);
        Estilo_swing.boton(cancelar, false);
        aceptar.addActionListener(evento -> intentarGuardar(dialogo, guardar));
        cancelar.addActionListener(evento -> dialogo.dispose());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        acciones.setOpaque(false);
        acciones.add(cancelar);
        acciones.add(aceptar);
        Estilo_swing.textoSecundario(errorGeneral);
        errorGeneral.setForeground(Estilo_swing.ERROR);
        errorGeneral.setBackground(Estilo_swing.FONDO_ERROR);
        errorGeneral.setOpaque(true);
        errorGeneral.setBorder(Estilo_swing.espacio(8, 10));
        errorGeneral.setVisible(false);
        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setBackground(Estilo_swing.PANEL);
        pie.setBorder(Estilo_swing.espacio(10, 8));
        pie.add(errorGeneral, BorderLayout.CENTER);
        pie.add(acciones, BorderLayout.LINE_END);

        dialogo.add(Estilo_swing.encabezadoDialogo(titulo), BorderLayout.NORTH);
        dialogo.add(desplazamiento, BorderLayout.CENTER);
        dialogo.add(pie, BorderLayout.SOUTH);
        dialogo.getRootPane().setDefaultButton(aceptar);
        dialogo.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
        dialogo.getRootPane().getActionMap().put("cancelar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                dialogo.dispose();
            }
        });
        dialogo.setResizable(false);
        dialogo.pack();
        dialogo.setLocationRelativeTo(padre);
        SwingUtilities.invokeLater(objeto.entrada::requestFocusInWindow);
        // Al cerrarse el formulario, se ejecuta la acción que quedó lista, como actualizar la
        // tabla.
        dialogo.setVisible(true);
        despuesDeCerrar.run();
    }

    // El formulario lee la fecha y pasa los datos al gestor. Si hay algo por corregir, sigue
    // abierto.
    private void intentarGuardar(JDialog dialogo, Function<LocalDate, Runnable> guardar) {
        errorGeneral.setVisible(false);
        LocalDate dia;
        try {
            dia = LocalDate.parse(fecha.valor().strip());
        } catch (DateTimeParseException error) {
            fecha.error("Usa una fecha válida (AAAA-MM-DD).");
            return;
        }

        try {
            despuesDeCerrar = guardar.apply(dia);
        } catch (IllegalArgumentException error) {
            mostrarErrorDeCampo(dia, error);
            return;
        } catch (IllegalStateException error) {
            mostrarErrorGeneral(error.getMessage());
            return;
        } catch (RuntimeException error) {
            // Si falla el guardado, el error pasa a la ventana principal para que muestre el
            // aviso.
            despuesDeCerrar = () -> { throw error; };
        }
        dialogo.dispose();
    }

    // Se busca el campo que causó el error para mostrar el aviso justo al lado.
    private void mostrarErrorDeCampo(LocalDate dia, IllegalArgumentException error) {
        // El gestor ya rechazó estos datos. Este bloque decide dónde se muestra el mensaje.
        if (objeto.valor().isBlank()) {
            objeto.error("Escribe el nombre del objeto.");
        } else if (dia.isAfter(LocalDate.now())) {
            fecha.error("La fecha no puede estar en el futuro.");
        } else if (lugar.valor().isBlank()) {
            lugar.error("Indica el lugar.");
        } else if (descripcion.valor().isBlank()) {
            descripcion.error("Describe el objeto.");
        } else if (custodia != null && custodia.valor().isBlank()) {
            custodia.error("Indica el punto de custodia.");
        } else {
            mostrarErrorGeneral(error.getMessage());
        }
    }

    // Si el error es general, el aviso queda en la parte de abajo.
    private void mostrarErrorGeneral(String mensaje) {
        errorGeneral.setText(mensaje);
        errorGeneral.setVisible(true);
    }

    // Aquí se agrupan los campos que van en la misma fila.
    private static JPanel fila(Campo... campos) {
        JPanel fila = new JPanel(new GridLayout(1, campos.length, 12, 0));
        fila.setOpaque(false);
        for (Campo campo : campos) {
            fila.add(campo);
        }
        return fila;
    }

    // Cada campo tiene un lugar para escribir, un nombre y una ayuda. Al volver a escribir,
    // desaparece el aviso de error.
    private static final class Campo extends JPanel {
        private static final long serialVersionUID = 1L;
        private final JTextField entrada = Estilo_swing.campoTexto(15);
        private final JLabel nota = new JLabel();
        private final String ayuda;
        private boolean invalido;

        private Campo(String nombre, String ayuda) {
            super(new BorderLayout(0, 5));
            this.ayuda = ayuda;
            setOpaque(false);

            JLabel etiqueta = new JLabel(nombre);
            Estilo_swing.titulo(etiqueta, 13f);
            etiqueta.setLabelFor(entrada);
            JPanel control = new JPanel(new BorderLayout(0, 4));
            control.setOpaque(false);
            control.add(entrada, BorderLayout.NORTH);
            control.add(nota, BorderLayout.CENTER);
            add(etiqueta, BorderLayout.NORTH);
            add(control, BorderLayout.CENTER);
            mostrarAyuda();

            entrada.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent evento) { actualizarBorde(); }
                @Override public void focusLost(FocusEvent evento) { actualizarBorde(); }
            });
            entrada.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent evento) { limpiarError(); }
                @Override public void removeUpdate(DocumentEvent evento) { limpiarError(); }
                @Override public void changedUpdate(DocumentEvent evento) { limpiarError(); }
            });
        }

        private String valor() {
            return entrada.getText();
        }

        // El campo que toca corregir queda marcado y se mueve a la parte visible de la ventana.
        private void error(String mensaje) {
            invalido = true;
            nota.setText(mensaje);
            nota.setForeground(Estilo_swing.ERROR);
            nota.setVisible(true);
            entrada.getAccessibleContext().setAccessibleDescription(mensaje);
            actualizarBorde();
            SwingUtilities.invokeLater(() -> {
                if (invalido && isShowing()) {
                    scrollRectToVisible(new Rectangle(getSize()));
                    entrada.requestFocusInWindow();
                }
            });
        }

        private void limpiarError() {
            if (invalido) {
                invalido = false;
                mostrarAyuda();
            }
        }

        // La ayuda normal del campo vuelve a aparecer después de quitar el aviso.
        private void mostrarAyuda() {
            nota.setText(ayuda);
            Estilo_swing.textoSecundario(nota);
            nota.setVisible(!ayuda.isEmpty());
            entrada.getAccessibleContext().setAccessibleDescription(ayuda);
            actualizarBorde();
        }

        private void actualizarBorde() {
            Color color = invalido ? Estilo_swing.ERROR : entrada.hasFocus() ? Estilo_swing.ACENTO : Estilo_swing.BORDE;
            entrada.setBorder(Estilo_swing.contorno(color, 12, 6, 9));
        }
    }
}

