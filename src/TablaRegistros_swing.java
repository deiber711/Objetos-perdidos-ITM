// Esta clase arma las tablas que se ven en la aplicación. Usa una ListaSimple para guardar qué
// objeto va en cada fila y le dice a Swing qué dato mostrar en cada columna.

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

final class TablaRegistros_swing<T> extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTable tabla;
    private final Modelo modelo;
    private final JScrollPane desplazamiento;
    // Las filas de la tabla se guardan en una lista enlazada propia.
    private transient ListaSimple<T> filas = new ListaSimple<>();
    private boolean integrarEnTarjeta;

    // Cada casilla se llena con el dato del objeto que corresponde a esa columna. Los encabezados
    // son los nombres que van arriba.
    TablaRegistros_swing(BiFunction<T, Integer, ?> celda, String... columnas) {
        super(new BorderLayout());
        modelo = new Modelo(celda, columnas);
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.setFont(Estilo_swing.fuente(13f, Font.PLAIN));
        tabla.setBackground(Estilo_swing.PANEL);
        tabla.setForeground(Estilo_swing.TEXTO);
        tabla.setSelectionBackground(Estilo_swing.SELECCION);
        tabla.setSelectionForeground(Estilo_swing.TEXTO);
        tabla.setRowHeight(36);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(Estilo_swing.BORDE);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setDefaultRenderer(Object.class, new Celda(false));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(tabla.getFont().deriveFont(Font.BOLD));
        tabla.getTableHeader().setDefaultRenderer(new Celda(false));
        for (int indice = 0; indice < columnas.length; indice++) {
            int ancho = tabla.getTableHeader().getFontMetrics(tabla.getTableHeader().getFont())
                    .stringWidth(columnas[indice]) + 30;
            tabla.getColumnModel().getColumn(indice).setMinWidth(ancho);
        }
        desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(Estilo_swing.BORDE));
        Estilo_swing.desplazamiento(desplazamiento);
        desplazamiento.getViewport().setBackground(Estilo_swing.PANEL);
        add(desplazamiento);
    }

    // Aquí se indica qué ancho debería tener la columna.
    void anchoColumna(int indice, int ancho) {
        tabla.getColumnModel().getColumn(indice).setPreferredWidth(ancho);
    }

    // El texto de una columna se puede resaltar.
    void resaltarColumna(int indice) {
        tabla.getColumnModel().getColumn(indice).setCellRenderer(new Celda(true));
    }

    // El borde y la altura se ajustan para que la tabla quede dentro de la tarjeta.
    void integrarEnTarjeta() {
        integrarEnTarjeta = true;
        desplazamiento.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Estilo_swing.BORDE));
        ajustarAltura();
    }

    // La tabla tiene espacio para entre tres y ocho filas. Si hay más, se pueden ver al bajar.
    private void ajustarAltura() {
        int filasVisibles = Math.min(8, Math.max(3, cantidad()));
        tabla.setPreferredScrollableViewportSize(new Dimension(450, filasVisibles * tabla.getRowHeight()));
        desplazamiento.revalidate();
    }

    // La tabla carga una nueva lista de filas, limpia la selección anterior y se actualiza en
    // pantalla.
    void mostrar(Consumer<Consumer<T>> cargar) {
        ListaSimple<T> nuevasFilas = new ListaSimple<>();
        cargar.accept(nuevasFilas::agregarAlFinal);
        tabla.clearSelection();
        filas = nuevasFilas;
        modelo.fireTableDataChanged();
        if (integrarEnTarjeta) {
            ajustarAltura();
        }
    }

    // La cantidad de filas es la cantidad de objetos en la lista.
    int cantidad() {
        return filas.tamano();
    }

    // Se busca en la lista el objeto que corresponde a la fila seleccionada.
    T seleccionado() {
        int seleccion = tabla.getSelectedRow();
        return seleccion < 0 ? null : filas.obtener(tabla.convertRowIndexToModel(seleccion));
    }

    // Cuando termina de cambiar la selección, el panel recibe el objeto de la fila elegida.
    void alSeleccionar(Consumer<T> accion) {
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                accion.accept(seleccionado());
            }
        });
    }

    // Este bloque define cómo se ve cada casilla. Si el texto no cabe, se puede ver al pasar el
    // mouse.
    private static final class Celda extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private static final Color FILA_ALTERNA = new Color(0x222D41);
        private static final Border MARGEN = Estilo_swing.espacio(0, 14);
        private static final Border BORDE_FOCO = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo_swing.ACENTO), Estilo_swing.espacio(0, 13));
        private static final Border BORDE_CABECERA = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo_swing.BORDE), Estilo_swing.espacio(9, 14));
        private final boolean resaltar;

        private Celda(boolean resaltar) {
            this.resaltar = resaltar;
            putClientProperty("html.disable", true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean conFoco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, conFoco, fila, columna);
            if (fila < 0) {
                setFont(tabla.getTableHeader().getFont());
                setBackground(Estilo_swing.FONDO);
                setForeground(Estilo_swing.SECUNDARIO);
                setBorder(BORDE_CABECERA);
                setToolTipText(null);
            } else {
                if (resaltar) {
                    setFont(tabla.getTableHeader().getFont());
                }
                setBackground(seleccionada ? Estilo_swing.SELECCION : (fila % 2 == 0 ? Estilo_swing.PANEL : FILA_ALTERNA));
                setForeground(Estilo_swing.TEXTO);
                setBorder(conFoco ? BORDE_FOCO : MARGEN);
                String texto = getText();
                int ancho = tabla.getColumnModel().getColumn(columna).getWidth();
                setToolTipText(getFontMetrics(getFont()).stringWidth(texto) + 28 > ancho ? "Valor: " + texto : null);
            }
            return this;
        }
    }

    // Esta parte le dice a Swing cuántas filas hay y qué poner en cada casilla.
    private final class Modelo extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final transient BiFunction<T, Integer, ?> celda;
        // Este arreglo guarda los nombres de las columnas. La lista enlazada guarda los objetos
        // de las filas.
        private final String[] columnas;

        private Modelo(BiFunction<T, Integer, ?> celda, String[] columnas) {
            this.celda = celda;
            this.columnas = columnas;
        }

        @Override
        public int getRowCount() {
            return filas.tamano();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int columna) {
            return columnas[columna];
        }

        // Se toma el objeto de la fila y se elige el dato que corresponde a esa columna.
        @Override
        public Object getValueAt(int fila, int columna) {
            return celda.apply(filas.obtener(fila), columna);
        }
    }
}
