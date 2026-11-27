// Aquí se guardan los datos de un objeto encontrado, dónde está guardado y si ya se devolvió.
// También hay una pista que el encargado puede usar para verificar de quién es.

import java.time.LocalDate;

public final class ObjetoEncontrado {
    // Un objeto puede estar en custodia o ya devuelto. Cada estado tiene un nombre para mostrar
    // en pantalla.
    public enum Estado {
        EN_CUSTODIA("En custodia"),
        DEVUELTO("Devuelto");

        private final String etiqueta;

        Estado(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    // Este código identifica al hallazgo. El reporte lo usa cuando queda relacionado con ese
    // objeto.
    private final String codigo;
    private String nombreObjeto;
    private LocalDate fecha;
    private String lugar;
    // La descripción aparece en la tabla del estudiante. La pista se muestra al encargado para
    // que pueda comparar los datos.
    private String descripcionPublica;
    private String detalleReservado;
    private String puntoCustodia;
    private Estado estado = Estado.EN_CUSTODIA;

    // Al crear un hallazgo se le asigna un código y se cargan los datos que se pueden corregir.
    public ObjetoEncontrado(String codigo, String nombreObjeto, LocalDate fecha, String lugar,
            String descripcionPublica, String detalleReservado, String puntoCustodia) {
        this.codigo = codigo;
        corregir(nombreObjeto, fecha, lugar, descripcionPublica, detalleReservado, puntoCustodia);
    }

    // Estos métodos sirven para leer los datos desde otras partes del programa.
    public String getCodigo() {
        return codigo;
    }

    public String getNombreObjeto() {
        return nombreObjeto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getLugar() {
        return lugar;
    }

    public String getDescripcionPublica() {
        return descripcionPublica;
    }

    public String getDetalleReservado() {
        return detalleReservado;
    }

    public String getPuntoCustodia() {
        return puntoCustodia;
    }

    public Estado getEstado() {
        return estado;
    }

    // Aquí se cambia la información del objeto y el lugar donde está guardado.
    void corregir(String nombreObjeto, LocalDate fecha, String lugar, String descripcionPublica,
            String detalleReservado, String puntoCustodia) {
        this.nombreObjeto = nombreObjeto;
        this.fecha = fecha;
        this.lugar = lugar;
        this.descripcionPublica = descripcionPublica;
        this.detalleReservado = detalleReservado;
        this.puntoCustodia = puntoCustodia;
    }

    // Después de la entrega, el objeto pasa a devuelto y el registro sigue guardado.
    void registrarDevolucion() {
        estado = Estado.DEVUELTO;
    }
}
