// Aquí está la versión del programa que se usa por la terminal. Lee lo que escriben el estudiante
// y el encargado, muestra los resultados y le pide al gestor que haga las operaciones.

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class MenuConsola {
    private final Scanner entrada = new Scanner(System.in);
    private final GestorObjetosPerdidos gestor;

    public MenuConsola(GestorObjetosPerdidos gestor) {
        this.gestor = gestor;
    }

    // El menú vuelve a aparecer hasta que el usuario elige salir. Cada número lleva a una opción
    // distinta.
    public void iniciar() {
        System.out.println("Objetos perdidos ITM | Prototipo académico para un campus");
        try {
            while (true) {
                System.out.println("""

                        1. Estudiante
                        2. Encargado
                        0. Salir""");
                switch (leer("Opción")) {
                    case "1" -> menuEstudiante();
                    case "2" -> menuEncargado();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opción inválida.");
                }
            }
        } catch (NoSuchElementException finDeEntrada) {
            // Si la consola se queda sin datos que leer, también se cierra la sesión.
        } finally {
            entrada.close();
            System.out.println("Sesión finalizada.");
        }
    }

    // Desde este menú el estudiante puede reportar un objeto, consultar datos o pedir una
    // revisión.
    private void menuEstudiante() {
        while (true) {
            System.out.println("""

                    Estudiante
                    1. Reportar un extravío
                    2. Consultar objetos en custodia
                    3. Solicitar revisión de un hallazgo
                    4. Consultar seguimiento
                    0. Volver""");
            try {
                switch (leer("Opción")) {
                    case "1" -> formularioReporte(null);
                    case "2" -> consultarHallazgosEnCustodia();
                    case "3" -> {
                        gestor.solicitarRevision(leer("Código de reporte"), leer("Código de hallazgo"));
                        System.out.println("Revisión solicitada.");
                    }
                    case "4" -> mostrarSeguimiento(gestor.consultarReporte(leer("Código de reporte")));
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException error) {
                System.out.println(error.getMessage());
            }
        }
    }

    // El encargado puede ver los listados, corregir registros, borrarlos y confirmar entregas.
    private void menuEncargado() {
        while (true) {
            System.out.println("""

                    Encargado
                    1. Registrar un hallazgo
                    2. Listar reportes
                    3. Listar hallazgos
                    4. Listar solicitudes
                    5. Revisar una solicitud
                    6. Registrar una entrega
                    7. Corregir un reporte
                    8. Corregir un hallazgo
                    9. Eliminar un reporte duplicado o erróneo
                    10. Eliminar un hallazgo duplicado o erróneo
                    0. Volver""");
            try {
                switch (leer("Opción")) {
                    case "1" -> formularioHallazgo(null);
                    case "2" -> {
                        System.out.println("\nReportes registrados");
                        int cantidad = gestor.listarReportes(this::mostrarReporteCompleto);
                        if (cantidad == 0) {
                            System.out.println("No hay reportes registrados.");
                        } else {
                            System.out.println("Total de reportes: " + cantidad);
                        }
                        esperarParaVolver();
                    }
                    case "3" -> {
                        System.out.println("\nHallazgos registrados");
                        int cantidad = gestor.listarHallazgos(this::mostrarHallazgoCompleto);
                        if (cantidad == 0) {
                            System.out.println("No hay hallazgos registrados.");
                        } else {
                            System.out.println("Total de hallazgos: " + cantidad);
                        }
                        esperarParaVolver();
                    }
                    case "4" -> listarSolicitudes();
                    case "5" -> revisarSolicitud(leer("Código de reporte"));
                    case "6" -> registrarEntrega();
                    case "7" -> formularioReporte(gestor.consultarReporte(leer("Código de reporte")));
                    case "8" -> formularioHallazgo(gestor.consultarHallazgo(leer("Código de hallazgo")));
                    case "9" -> eliminarRegistro(true);
                    case "10" -> eliminarRegistro(false);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException error) {
                System.out.println(error.getMessage());
            }
        }
    }

    // Al corregir un reporte se muestran sus datos actuales. Si es nuevo, el menú pide todos los
    // datos.
    private void formularioReporte(ReporteExtravio anterior) {
        String nombreObjeto = leerCampo("Objeto extraviado", anterior == null ? null : anterior.getNombreObjeto());
        LocalDate fecha = leerFecha("Fecha aproximada del extravío",
                anterior == null ? null : anterior.getFecha());
        String lugar = leerCampo("Lugar aproximado", anterior == null ? null : anterior.getLugar());
        String descripcion = leerCampo("Descripción del objeto", anterior == null ? null : anterior.getDescripcion());
        String pista = leerPista(anterior == null ? null : anterior.getPistaPropiedad());
        if (anterior == null) {
            ReporteExtravio nuevo = gestor.crearReporte(nombreObjeto, fecha, lugar, descripcion, pista);
            System.out.println("Reporte creado. Guarda tu código de seguimiento: " + nuevo.getCodigo());
        } else {
            gestor.corregirReporte(anterior.getCodigo(), nombreObjeto, fecha, lugar, descripcion, pista);
            System.out.println("Reporte actualizado.");
        }
    }

    // Para un hallazgo, el menú también pide una pista y el lugar donde se guarda el objeto.
    private void formularioHallazgo(ObjetoEncontrado anterior) {
        String nombreObjeto = leerCampo("Objeto hallado", anterior == null ? null : anterior.getNombreObjeto());
        LocalDate fecha = leerFecha("Fecha del hallazgo", anterior == null ? null : anterior.getFecha());
        String lugar = leerCampo("Lugar del hallazgo", anterior == null ? null : anterior.getLugar());
        String descripcion = leerCampo("Descripción del objeto",
                anterior == null ? null : anterior.getDescripcionPublica());
        String detalle = leerPista(anterior == null ? null : anterior.getDetalleReservado());
        String custodia = leerCampo("Punto de custodia", anterior == null ? null : anterior.getPuntoCustodia());
        if (anterior == null) {
            ObjetoEncontrado nuevo = gestor.registrarHallazgo(nombreObjeto, fecha, lugar, descripcion, detalle, custodia);
            System.out.println("Hallazgo registrado con código " + nuevo.getCodigo() + ".");
        } else {
            gestor.corregirHallazgo(anterior.getCodigo(), nombreObjeto, fecha, lugar, descripcion, detalle, custodia);
            System.out.println("Hallazgo actualizado.");
        }
    }

    // El menú consulta al gestor qué objetos siguen en custodia y muestra sus datos públicos.
    private void consultarHallazgosEnCustodia() {
        String codigoReporte = leer("Código de reporte activo");
        if (gestor.consultarHallazgosEnCustodia(codigoReporte, this::mostrarHallazgoPublico) == 0) {
            System.out.println("No hay objetos en custodia.");
        }
    }

    // Aparecen las solicitudes pendientes y el menú pide el código de la que se va a revisar.
    private void listarSolicitudes() {
        System.out.println("\nSolicitudes pendientes de revisión");
        int cantidad = gestor.listarSolicitudesPendientes(reporte -> System.out.printf(
                "%s | %s | Hallazgo %s | %s%n", reporte.getCodigo(), reporte.getNombreObjeto(),
                reporte.getCodigoHallazgo(), reporte.getRespuesta()));
        if (cantidad == 0) {
            System.out.println("No hay solicitudes pendientes.");
            System.out.println("Aquí aparecen los reportes cuando un estudiante solicita revisar un hallazgo.");
            esperarParaVolver();
            return;
        }
        System.out.println("Total de solicitudes pendientes: " + cantidad);
        String codigo = leer("Código de reporte para revisar (Enter para volver)");
        if (!codigo.isEmpty()) {
            revisarSolicitud(codigo);
            esperarParaVolver();
        }
    }

    // El menú muestra juntos el reporte y el hallazgo para decidir si coinciden o hace falta más
    // información.
    private void revisarSolicitud(String codigoReporte) {
        ReporteExtravio reporte = gestor.consultarReporte(codigoReporte);
        if (reporte.getEstado() != ReporteExtravio.Estado.EN_REVISION) {
            System.out.println("Este reporte no tiene una revisión pendiente.");
            return;
        }
        mostrarReporteCompleto(reporte);
        mostrarHallazgoCompleto(gestor.consultarHallazgo(reporte.getCodigoHallazgo()));
        System.out.println("La descripción pública permite identificar un posible hallazgo, pero no acredita propiedad.");
        switch (leer("Resultado (1. Aprobar / 2. Descartar / 3. Solicitar evidencia / 0. Volver)")) {
            case "1" -> {
                gestor.aprobarRevision(reporte.getCodigo());
                System.out.println("Revisión aprobada. El objeto está listo para entrega.");
            }
            case "2" -> {
                gestor.descartarRevision(reporte.getCodigo());
                System.out.println("Coincidencia descartada. El reporte vuelve a quedar abierto.");
            }
            case "3" -> {
                gestor.solicitarEvidencia(reporte.getCodigo());
                System.out.println("Evidencia solicitada. El reporte sigue en revisión.");
            }
            case "0" -> { }
            default -> System.out.println("Opción inválida.");
        }
    }

    // El menú comprueba que el reporte esté listo para la entrega y pregunta si el objeto ya se
    // entregó.
    private void registrarEntrega() {
        ReporteExtravio reporte = gestor.consultarReporte(leer("Código de reporte"));
        if (reporte.getEstado() != ReporteExtravio.Estado.LISTO_PARA_ENTREGA) {
            System.out.println("Solo se puede entregar un objeto con una revisión aprobada.");
            return;
        }
        if (confirmar("¿Se realizó la entrega del hallazgo " + reporte.getCodigoHallazgo() + "?")) {
            gestor.registrarEntrega(reporte.getCodigo());
            System.out.println("Entrega registrada y reporte resuelto.");
        }
    }

    // El menú muestra el registro y pide confirmación. El gestor revisa si se puede borrar.
    private void eliminarRegistro(boolean esReporte) {
        String codigo = leer(esReporte ? "Código de reporte" : "Código de hallazgo");
        if (esReporte) {
            mostrarReporteCompleto(gestor.consultarReporte(codigo));
        } else {
            mostrarHallazgoCompleto(gestor.consultarHallazgo(codigo));
        }
        if (confirmar("¿Confirmas que el registro es duplicado o erróneo y deseas eliminarlo?")) {
            if (esReporte) {
                gestor.eliminarReporte(codigo);
            } else {
                gestor.eliminarHallazgo(codigo);
            }
            System.out.println("Registro eliminado.");
        }
    }

    // El seguimiento muestra el código, el estado y el mensaje para el estudiante.
    private void mostrarSeguimiento(ReporteExtravio reporte) {
        System.out.printf("%s | %s | %s%n", reporte.getCodigo(), reporte.getEstado(), reporte.getRespuesta());
    }

    // El detalle para el encargado también muestra la pista y el hallazgo asociado si lo hay.
    private void mostrarReporteCompleto(ReporteExtravio reporte) {
        mostrarSeguimiento(reporte);
        System.out.printf("  %s | %s | %s | Descripción del objeto: %s%n", reporte.getNombreObjeto(), reporte.getFecha(),
                reporte.getLugar(), reporte.getDescripcion());
        String pista = reporte.getPistaPropiedad();
        System.out.println("  Pista de propiedad: " + (pista.isEmpty() ? "(sin pista)" : pista));
        if (reporte.getCodigoHallazgo() != null) {
            System.out.println("  Hallazgo vinculado: " + reporte.getCodigoHallazgo());
        }
        if (reporte.getVerificacion() != null) {
            System.out.println("  Verificación de propiedad: " + reporte.getVerificacion());
        }
    }

    // Un estudiante con un reporte activo puede ver estos datos del hallazgo.
    private void mostrarHallazgoPublico(ObjetoEncontrado hallazgo) {
        System.out.printf("%s | %s | %s | %s | %s%n", hallazgo.getCodigo(), hallazgo.getNombreObjeto(),
                hallazgo.getFecha(), hallazgo.getLugar(), hallazgo.getDescripcionPublica());
    }

    // El encargado también puede ver la pista, el estado y dónde se guarda el objeto.
    private void mostrarHallazgoCompleto(ObjetoEncontrado hallazgo) {
        mostrarHallazgoPublico(hallazgo);
        String pista = hallazgo.getDetalleReservado();
        System.out.printf("  %s | Custodia: %s | Pista de propiedad: %s%n", hallazgo.getEstado(),
                hallazgo.getPuntoCustodia(), pista.isEmpty() ? "(sin pista)" : pista);
    }

    // Se lee toda la línea para que se puedan escribir datos con varias palabras.
    private String leer(String etiqueta) {
        System.out.print(etiqueta + ": ");
        System.out.flush();
        return entrada.nextLine().strip();
    }

    private void esperarParaVolver() {
        System.out.println();
        leer("Pulsa Enter para volver al menú");
    }

    // Al corregir, Enter conserva el dato anterior. Para un registro nuevo, el menú vuelve a
    // pedir el dato si es obligatorio.
    private String leerCampo(String etiqueta, String valorAnterior) {
        while (true) {
            String valor = leer(valorAnterior == null ? etiqueta : etiqueta + " [" + valorAnterior + "]");
            if (!valor.isEmpty()) {
                return valor;
            }
            if (valorAnterior != null) {
                return valorAnterior;
            }
            System.out.println("Este campo es obligatorio.");
        }
    }

    // Para dejar la misma pista basta con oprimir Enter. Para quitarla se escribe un guion.
    private String leerPista(String pistaActual) {
        if (pistaActual == null) {
            return leer("Pista de propiedad (opcional, Enter si no hay)");
        }
        String pista = leer("Pista de propiedad [" + (pistaActual.isEmpty() ? "sin pista" : pistaActual)
                + "] (Enter para conservar, - para borrar)");
        if (pista.isEmpty()) {
            return pistaActual;
        }
        return pista.equals("-") ? "" : pista;
    }

    // Si la fecha está mal escrita o es futura, el menú la pide otra vez.
    private LocalDate leerFecha(String etiqueta, LocalDate valorAnterior) {
        String ayuda = valorAnterior == null ? " (AAAA-MM-DD)" : " (AAAA-MM-DD) [" + valorAnterior + "]";
        while (true) {
            String valor = leer(etiqueta + ayuda);
            if (valor.isEmpty() && valorAnterior != null) {
                return valorAnterior;
            }
            try {
                LocalDate fecha = LocalDate.parse(valor);
                if (!fecha.isAfter(LocalDate.now())) {
                    return fecha;
                }
                System.out.println("La fecha no puede estar en el futuro.");
            } catch (DateTimeParseException error) {
                System.out.println("Ingresa una fecha válida con formato AAAA-MM-DD.");
            }
        }
    }

    // Para confirmar se puede escribir s o S.
    private boolean confirmar(String pregunta) {
        return leer(pregunta + " (s/N)").equalsIgnoreCase("s");
    }
}
