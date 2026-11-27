// Este archivo guarda los datos de un objeto perdido. También lleva el estado del reporte y el
// mensaje que ve el estudiante cuando consulta su código.

import java.time.LocalDate;

public final class ReporteExtravio {
    // Aquí están los estados por los que puede pasar el reporte. Cada uno tiene un nombre para
    // mostrar en pantalla.
    public enum Estado {
        ABIERTO("Abierto"),
        EN_REVISION("En revisión"),
        LISTO_PARA_ENTREGA("Listo para entrega"),
        RESUELTO("Resuelto");

        private final String etiqueta;

        Estado(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    // El código identifica al reporte y se mantiene cuando se corrigen sus datos.
    private final String codigo;
    private String nombreObjeto;
    private LocalDate fecha;
    private String lugar;
    private String descripcion;
    private String pistaPropiedad;
    // Un reporte empieza abierto. Si el estudiante pide una revisión, el reporte guarda el código
    // del hallazgo.
    private Estado estado = Estado.ABIERTO;
    private String codigoHallazgo;
    private String respuesta = "Puedes consultar los hallazgos y solicitar una revisión.";
    private String verificacion;

    // Al crear el reporte se guarda su código y se cargan los datos que se podrán corregir.
    public ReporteExtravio(String codigo, String nombreObjeto, LocalDate fecha, String lugar, String descripcion,
            String pistaPropiedad) {
        this.codigo = codigo;
        corregir(nombreObjeto, fecha, lugar, descripcion, pistaPropiedad);
    }

    // Estos métodos permiten leer los datos del reporte desde otras clases.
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

    public String getDescripcion() {
        return descripcion;
    }

    public String getPistaPropiedad() {
        return pistaPropiedad;
    }

    public Estado getEstado() {
        return estado;
    }

    public String getCodigoHallazgo() {
        return codigoHallazgo;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public String getVerificacion() {
        return verificacion;
    }

    // Al cargar el reporte se recuperan el estado, el hallazgo asociado y los mensajes tal como
    // estaban guardados.
    void restaurarSeguimiento(Estado estado, String codigoHallazgo, String respuesta, String verificacion) {
        this.estado = estado;
        this.codigoHallazgo = codigoHallazgo;
        this.respuesta = respuesta;
        this.verificacion = verificacion;
    }

    // Aquí se cambian los datos del objeto perdido, como el nombre, la fecha o el lugar.
    void corregir(String nombreObjeto, LocalDate fecha, String lugar, String descripcion, String pistaPropiedad) {
        this.nombreObjeto = nombreObjeto;
        this.fecha = fecha;
        this.lugar = lugar;
        this.descripcion = descripcion;
        this.pistaPropiedad = pistaPropiedad;
    }

    // El reporte guarda el código del hallazgo y pasa a revisión.
    void solicitarRevision(String codigoHallazgo) {
        this.codigoHallazgo = codigoHallazgo;
        estado = Estado.EN_REVISION;
        respuesta = "El encargado revisará la posible coincidencia.";
    }

    // El reporte queda abierto y sin hallazgo asociado para poder seguir buscando.
    void reabrir(String respuesta) {
        codigoHallazgo = null;
        estado = Estado.ABIERTO;
        this.respuesta = respuesta;
    }

    // El mensaje le indica al estudiante dónde llevar la evidencia. El reporte sigue en revisión.
    void solicitarEvidencia(String puntoCustodia) {
        respuesta = "Para continuar la revisión, preséntate en persona en el punto de custodia: "
                + puntoCustodia + ". Lleva evidencia de que el objeto te pertenece.";
    }

    // El reporte queda listo para la entrega y el mensaje indica dónde recoger el objeto.
    void aprobar(String puntoCustodia) {
        estado = Estado.LISTO_PARA_ENTREGA;
        respuesta = "Acércate al punto de custodia: " + puntoCustodia + ".";
    }

    // Cuando se entrega el objeto, el reporte queda resuelto y se puede consultar después.
    void resolver() {
        estado = Estado.RESUELTO;
        respuesta = "El encargado registró la entrega del objeto.";
    }
}
