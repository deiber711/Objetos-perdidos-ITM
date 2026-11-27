// Aquí se hacen las operaciones del proyecto. El gestor crea, busca, corrige y borra registros.
// También revisa qué se puede hacer con cada solicitud y guarda los cambios. Lo usan tanto la
// ventana como la consola.

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.function.Consumer;

public class GestorObjetosPerdidos {
    private static final int CANTIDAD_CODIGOS = 90_000;
    // Una lista guarda los reportes y la otra guarda los objetos encontrados.
    private final ListaSimple<ReporteExtravio> reportes = new ListaSimple<>();
    private final ListaSimple<ObjetoEncontrado> hallazgos = new ListaSimple<>();
    private final SecureRandom azar = new SecureRandom();
    private final ArchivoRegistros archivo;
    private int siguienteHallazgo;

    // Al arrancar, el gestor carga las listas con lo que había guardado y recupera el número del
    // próximo hallazgo.
    public GestorObjetosPerdidos(Path rutaArchivo) throws IOException {
        archivo = new ArchivoRegistros(rutaArchivo);
        siguienteHallazgo = archivo.cargar(reportes, hallazgos);
    }

    // El gestor comprueba los datos, crea el reporte, lo agrega al final de la lista y guarda el
    // cambio.
    public ReporteExtravio crearReporte(String nombreObjeto, LocalDate fecha, String lugar, String descripcion,
            String pistaPropiedad) {
        ReporteExtravio reporte = new ReporteExtravio(generarCodigoReporte(), obligatorio(nombreObjeto),
                validarFecha(fecha), obligatorio(lugar), obligatorio(descripcion), normalizarPista(pistaPropiedad));
        reportes.agregarAlFinal(reporte);
        guardarCambios();
        return reporte;
    }

    // El gestor prueba un código con R y cinco números. Si ya está en uso, genera otro.
    private String generarCodigoReporte() {
        if (reportes.tamano() >= CANTIDAD_CODIGOS) {
            throw new IllegalStateException("No quedan códigos disponibles para nuevos reportes.");
        }
        while (true) {
            String codigo = "R" + (10_000 + azar.nextInt(CANTIDAD_CODIGOS));
            if (reportes.buscar(r -> r.getCodigo().equals(codigo)) == null) {
                return codigo;
            }
        }
    }

    // Cada hallazgo recibe un código como H1 o H2. También se guarda el número que le tocará al
    // siguiente.
    public ObjetoEncontrado registrarHallazgo(String nombreObjeto, LocalDate fecha, String lugar,
            String descripcion, String detalle, String puntoCustodia) {
        ObjetoEncontrado hallazgo = new ObjetoEncontrado("H" + siguienteHallazgo, obligatorio(nombreObjeto),
                validarFecha(fecha), obligatorio(lugar), obligatorio(descripcion),
                normalizarPista(detalle), obligatorio(puntoCustodia));
        hallazgos.agregarAlFinal(hallazgo);
        siguienteHallazgo++;
        guardarCambios();
        return hallazgo;
    }

    // Se busca el reporte por su código con mayúsculas o minúsculas. Si no aparece, el programa
    // avisa.
    public ReporteExtravio consultarReporte(String codigo) {
        String codigoBuscado = obligatorio(codigo);
        ReporteExtravio reporte = reportes.buscar(r -> r.getCodigo().equalsIgnoreCase(codigoBuscado));
        if (reporte == null) {
            throw new IllegalArgumentException("No se encontró el reporte " + codigoBuscado + ".");
        }
        return reporte;
    }

    // Se hace la misma búsqueda en la lista de objetos encontrados.
    public ObjetoEncontrado consultarHallazgo(String codigo) {
        String codigoBuscado = obligatorio(codigo);
        ObjetoEncontrado hallazgo = hallazgos.buscar(h -> h.getCodigo().equalsIgnoreCase(codigoBuscado));
        if (hallazgo == null) {
            throw new IllegalArgumentException("No se encontró el hallazgo " + codigoBuscado + ".");
        }
        return hallazgo;
    }

    // El gestor recorre los reportes y aplica a cada uno la acción que le indicaron, como
    // imprimirlo o ponerlo en una tabla.
    public int listarReportes(Consumer<ReporteExtravio> mostrar) {
        reportes.recorrer(mostrar);
        return reportes.tamano();
    }

    // La lista de solicitudes muestra solo los reportes que están en revisión.
    public int listarSolicitudesPendientes(Consumer<ReporteExtravio> mostrar) {
        return reportes.recorrerSi(reporte -> reporte.getEstado() == ReporteExtravio.Estado.EN_REVISION,
                mostrar);
    }

    // El encargado puede ver los objetos que están guardados y los que ya se devolvieron.
    public int listarHallazgos(Consumer<ObjetoEncontrado> mostrar) {
        hallazgos.recorrer(mostrar);
        return hallazgos.tamano();
    }

    // Con un reporte activo, el estudiante puede ver los objetos que todavía están bajo custodia.
    public int consultarHallazgosEnCustodia(String codigoReporte, Consumer<ObjetoEncontrado> mostrar) {
        ReporteExtravio reporte = consultarReporte(codigoReporte);
        if (reporte.getEstado() == ReporteExtravio.Estado.RESUELTO) {
            throw new IllegalStateException("Necesitas un reporte activo para consultar objetos en custodia.");
        }
        return hallazgos.recorrerSi(hallazgo -> hallazgo.getEstado() == ObjetoEncontrado.Estado.EN_CUSTODIA,
                mostrar);
    }

    // El gestor busca el reporte y cambia sus datos en el mismo nodo. El reporte conserva el
    // código y su lugar en la lista.
    public void corregirReporte(String codigo, String nombreObjeto, LocalDate fecha, String lugar, String descripcion,
            String pistaPropiedad) {
        ReporteExtravio reporte = consultarReporte(codigo);
        exigirReporteAbierto(reporte);
        reporte.corregir(obligatorio(nombreObjeto), validarFecha(fecha), obligatorio(lugar), obligatorio(descripcion),
                normalizarPista(pistaPropiedad));
        guardarCambios();
    }

    // El gestor verifica que el hallazgo siga en custodia y que ningún reporte lo tenga asociado
    // antes de corregirlo.
    public void corregirHallazgo(String codigo, String nombreObjeto, LocalDate fecha, String lugar,
            String descripcion, String detalle, String puntoCustodia) {
        ObjetoEncontrado hallazgo = consultarHallazgo(codigo);
        exigirHallazgoEditable(hallazgo);
        hallazgo.corregir(obligatorio(nombreObjeto), validarFecha(fecha), obligatorio(lugar),
                obligatorio(descripcion), normalizarPista(detalle), obligatorio(puntoCustodia));
        guardarCambios();
    }

    // Si el reporte sigue abierto, se quita de la lista el nodo que lo guarda. Aquí == comprueba
    // que se trate del mismo objeto.
    public void eliminarReporte(String codigo) {
        ReporteExtravio reporte = consultarReporte(codigo);
        exigirReporteAbierto(reporte);
        reportes.eliminar(elemento -> elemento == reporte);
        guardarCambios();
    }

    // Primero se revisa si se puede borrar el hallazgo y después se quita su nodo.
    public void eliminarHallazgo(String codigo) {
        ObjetoEncontrado hallazgo = consultarHallazgo(codigo);
        exigirHallazgoEditable(hallazgo);
        hallazgos.eliminar(elemento -> elemento == hallazgo);
        guardarCambios();
    }

    // El reporte guarda el código del hallazgo y pasa a revisión.
    public void solicitarRevision(String codigoReporte, String codigoHallazgo) {
        ReporteExtravio reporte = consultarReporte(codigoReporte);
        exigirReporteAbierto(reporte);
        ObjetoEncontrado hallazgo = consultarHallazgo(codigoHallazgo);
        exigirEnCustodia(hallazgo);
        reporte.solicitarRevision(hallazgo.getCodigo());
        guardarCambios();
    }

    // Si los datos no coinciden, el reporte se desvincula de ese hallazgo y queda abierto para
    // seguir buscando.
    public void descartarRevision(String codigoReporte) {
        ReporteExtravio reporte = consultarRevisionPendiente(codigoReporte);
        reporte.reabrir("El hallazgo no coincide. El reporte sigue abierto.");
        guardarCambios();
    }

    // Se le pide al estudiante que lleve evidencia. El reporte sigue en revisión.
    public void solicitarEvidencia(String codigoReporte) {
        ReporteExtravio reporte = consultarRevisionPendiente(codigoReporte);
        ObjetoEncontrado hallazgo = consultarHallazgo(reporte.getCodigoHallazgo());
        reporte.solicitarEvidencia(hallazgo.getPuntoCustodia());
        guardarCambios();
    }

    // Para tomar una decisión sobre la solicitud, el reporte tiene que estar en revisión.
    private ReporteExtravio consultarRevisionPendiente(String codigoReporte) {
        ReporteExtravio reporte = consultarReporte(codigoReporte);
        if (reporte.getEstado() != ReporteExtravio.Estado.EN_REVISION) {
            throw new IllegalStateException("Este reporte no tiene una revisión pendiente.");
        }
        return reporte;
    }

    // El gestor comprueba que el objeto siga en custodia y que no haya otro reporte aprobado para
    // recogerlo.
    public void aprobarRevision(String codigoReporte) {
        ReporteExtravio reporte = consultarRevisionPendiente(codigoReporte);
        ObjetoEncontrado hallazgo = consultarHallazgo(reporte.getCodigoHallazgo());
        exigirEnCustodia(hallazgo);
        ReporteExtravio aprobado = reportes.buscar(r -> hallazgo.getCodigo().equals(r.getCodigoHallazgo())
                && r.getEstado() == ReporteExtravio.Estado.LISTO_PARA_ENTREGA);
        if (aprobado != null) {
            throw new IllegalStateException("Ya hay otro reporte aprobado para este objeto.");
        }
        reporte.aprobar(hallazgo.getPuntoCustodia());
        guardarCambios();
    }

    // Para registrar la entrega, el reporte tiene que estar listo para entregar.
    public void registrarEntrega(String codigoReporte) {
        ReporteExtravio reporte = consultarReporte(codigoReporte);
        if (reporte.getEstado() != ReporteExtravio.Estado.LISTO_PARA_ENTREGA) {
            throw new IllegalStateException("Solo se puede entregar un objeto con una revisión aprobada.");
        }
        ObjetoEncontrado hallazgo = consultarHallazgo(reporte.getCodigoHallazgo());
        exigirEnCustodia(hallazgo);
        // El objeto queda marcado como devuelto y el reporte como resuelto. Los dos cambios se
        // guardan al final.
        hallazgo.registrarDevolucion();
        reporte.resolver();

        // Si alguien más pidió revisar el mismo objeto, su reporte vuelve a quedar abierto para
        // que pueda seguir buscando.
        reportes.recorrer(otro -> {
            if (otro.getEstado() == ReporteExtravio.Estado.EN_REVISION
                    && hallazgo.getCodigo().equals(otro.getCodigoHallazgo())) {
                otro.reabrir("El hallazgo fue devuelto en otro caso. El reporte sigue abierto.");
            }
        });
        guardarCambios();
    }

    // Se pide que se guarden las listas. Si algo falla, el error llega a la ventana o a la
    // consola.
    private void guardarCambios() {
        try {
            archivo.guardar(reportes, hallazgos, siguienteHallazgo);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    // Para cambiar o borrar un hallazgo, debe seguir en custodia y no estar asociado a ningún
    // reporte.
    private void exigirHallazgoEditable(ObjetoEncontrado hallazgo) {
        exigirEnCustodia(hallazgo);
        if (reportes.buscar(r -> hallazgo.getCodigo().equals(r.getCodigoHallazgo())) != null) {
            throw new IllegalStateException("El hallazgo está vinculado a un reporte.");
        }
    }

    // Si el objeto ya se devolvió, el gestor avisa y detiene la operación.
    private static void exigirEnCustodia(ObjetoEncontrado hallazgo) {
        if (hallazgo.getEstado() != ObjetoEncontrado.Estado.EN_CUSTODIA) {
            throw new IllegalStateException("El objeto ya fue devuelto.");
        }
    }

    // Si el reporte está abierto, se puede corregir, borrar o asociar a un hallazgo.
    private static void exigirReporteAbierto(ReporteExtravio reporte) {
        if (reporte.getEstado() != ReporteExtravio.Estado.ABIERTO) {
            throw new IllegalStateException("El reporte debe estar abierto y sin un hallazgo vinculado.");
        }
    }

    // Si falta un dato obligatorio, el gestor avisa. Si hay texto, le quita los espacios de los
    // extremos.
    private static String obligatorio(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Los datos obligatorios no pueden estar vacíos.");
        }
        return texto.strip();
    }

    // Si no se escribió una pista, se guarda un texto vacío.
    private static String normalizarPista(String pista) {
        return pista == null ? "" : pista.strip();
    }

    // El gestor comprueba que haya una fecha y que no sea de un día futuro.
    private static LocalDate validarFecha(LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha debe ser válida y no puede estar en el futuro.");
        }
        return fecha;
    }
}
