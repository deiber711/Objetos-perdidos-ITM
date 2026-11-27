// Esta clase guarda los reportes y los hallazgos en un archivo para conservarlos al cerrar el
// programa. Al abrirlo de nuevo, lee esos datos y vuelve a llenar las listas.

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;

final class ArchivoRegistros {
    // El primer dato indica qué versión del archivo se está usando. La versión nueva incluye la
    // pista del reporte.
    private static final String FORMATO_ANTERIOR = "OBJETOS-ITM-1";
    private static final String FORMATO = "OBJETOS-ITM-2";
    private final Path ruta;

    ArchivoRegistros(Path ruta) {
        this.ruta = ruta.toAbsolutePath();
    }

    // Se lee el número del próximo hallazgo. Después se leen los registros en el orden en que se
    // guardaron.
    int cargar(ListaSimple<ReporteExtravio> reportes, ListaSimple<ObjetoEncontrado> hallazgos)
            throws IOException {
        DataInputStream archivo;
        try {
            archivo = new DataInputStream(new BufferedInputStream(Files.newInputStream(ruta)));
        // Si aún no hay archivo, el programa arranca con las listas vacías y el primer hallazgo
        // será H1.
        } catch (NoSuchFileException faltaArchivo) {
            return 1;
        }
        try (DataInputStream entrada = archivo) {
            String formatoGuardado = entrada.readUTF();
            boolean incluyePista = FORMATO.equals(formatoGuardado);
            if (!incluyePista && !FORMATO_ANTERIOR.equals(formatoGuardado)) {
                throw new IOException("El formato del archivo de registros no es válido.");
            }
            int siguienteHallazgo = entrada.readInt();
            if (siguienteHallazgo < 1) {
                throw new IOException("La numeración guardada no es válida.");
            }
            // Primero se lee cuántos reportes hay. Luego se agrega cada uno al final de su lista.
            int cantidadReportes = leerCantidad(entrada);
            for (int i = 0; i < cantidadReportes; i++) {
                reportes.agregarAlFinal(leerReporte(entrada, incluyePista));
            }
            int cantidadHallazgos = leerCantidad(entrada);
            for (int i = 0; i < cantidadHallazgos; i++) {
                hallazgos.agregarAlFinal(leerHallazgo(entrada));
            }
            if (entrada.read() != -1) {
                throw new IOException("El archivo de registros contiene datos adicionales.");
            }
            return siguienteHallazgo;
        } catch (IllegalArgumentException | DateTimeException datosInvalidos) {
            throw new IOException("El archivo contiene un registro inválido.", datosInvalidos);
        }
    }

    // El método guarda los cambios en un archivo temporal y reemplaza el anterior cuando termina
    // de escribir.
    void guardar(ListaSimple<ReporteExtravio> reportes, ListaSimple<ObjetoEncontrado> hallazgos,
            int siguienteHallazgo) throws IOException {
        Path temporal = Files.createTempFile(ruta.getParent(), "datos-itm-", ".tmp");
        try {
            // El archivo anterior queda disponible mientras se escribe el nuevo.
            try (DataOutputStream salida = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporal)))) {
                // El archivo lleva la versión, el número del próximo hallazgo y los datos de las
                // dos listas.
                salida.writeUTF(FORMATO);
                salida.writeInt(siguienteHallazgo);
                salida.writeInt(reportes.tamano());
                reportes.recorrer(reporte -> escribirReporte(salida, reporte));
                salida.writeInt(hallazgos.tamano());
                hallazgos.recorrer(hallazgo -> escribirHallazgo(salida, hallazgo));
            }
            // El método pide que el archivo se reemplace de una sola vez, con el nuevo ya
            // completo.
            Files.move(temporal, ruta, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (UncheckedIOException error) {
            throw error.getCause();
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    // Una cantidad negativa indica que hay un error en los datos guardados.
    private static int leerCantidad(DataInputStream entrada) throws IOException {
        int cantidad = entrada.readInt();
        if (cantidad < 0) {
            throw new IOException("La cantidad guardada de registros no es válida.");
        }
        return cantidad;
    }

    // Se vuelve a armar el reporte con su estado. Si el archivo es de la versión anterior, la
    // pista queda vacía.
    private static ReporteExtravio leerReporte(DataInputStream entrada, boolean incluyePista) throws IOException {
        ReporteExtravio reporte = new ReporteExtravio(entrada.readUTF(), entrada.readUTF(),
                LocalDate.ofEpochDay(entrada.readLong()), entrada.readUTF(), entrada.readUTF(),
                incluyePista ? entrada.readUTF() : "");
        ReporteExtravio.Estado estado = ReporteExtravio.Estado.valueOf(entrada.readUTF());
        String vinculo = leerOpcional(entrada);
        String respuesta = entrada.readUTF();
        String verificacion = leerOpcional(entrada);
        reporte.restaurarSeguimiento(estado, vinculo, respuesta, verificacion);
        return reporte;
    }

    // Se vuelve a armar el hallazgo. Si ya se había devuelto, se recupera ese estado.
    private static ObjetoEncontrado leerHallazgo(DataInputStream entrada) throws IOException {
        ObjetoEncontrado hallazgo = new ObjetoEncontrado(entrada.readUTF(), entrada.readUTF(),
                LocalDate.ofEpochDay(entrada.readLong()), entrada.readUTF(), entrada.readUTF(),
                entrada.readUTF(), entrada.readUTF());
        if (ObjetoEncontrado.Estado.valueOf(entrada.readUTF()) == ObjetoEncontrado.Estado.DEVUELTO) {
            hallazgo.registrarDevolucion();
        }
        return hallazgo;
    }

    // Se escribe cada dato del reporte en el orden en que se va a leer después.
    private static void escribirReporte(DataOutputStream salida, ReporteExtravio reporte) {
        try {
            salida.writeUTF(reporte.getCodigo());
            salida.writeUTF(reporte.getNombreObjeto());
            salida.writeLong(reporte.getFecha().toEpochDay());
            salida.writeUTF(reporte.getLugar());
            salida.writeUTF(reporte.getDescripcion());
            salida.writeUTF(reporte.getPistaPropiedad());
            salida.writeUTF(reporte.getEstado().name());
            escribirOpcional(salida, reporte.getCodigoHallazgo());
            salida.writeUTF(reporte.getRespuesta());
            escribirOpcional(salida, reporte.getVerificacion());
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    // El método guarda los datos del hallazgo y su estado, en custodia o devuelto.
    private static void escribirHallazgo(DataOutputStream salida, ObjetoEncontrado hallazgo) {
        try {
            salida.writeUTF(hallazgo.getCodigo());
            salida.writeUTF(hallazgo.getNombreObjeto());
            salida.writeLong(hallazgo.getFecha().toEpochDay());
            salida.writeUTF(hallazgo.getLugar());
            salida.writeUTF(hallazgo.getDescripcionPublica());
            salida.writeUTF(hallazgo.getDetalleReservado());
            salida.writeUTF(hallazgo.getPuntoCustodia());
            salida.writeUTF(hallazgo.getEstado().name());
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    // Se guarda un sí o no para indicar si hay un dato opcional. Si lo hay, también se guarda el
    // texto.
    private static void escribirOpcional(DataOutputStream salida, String valor) throws IOException {
        salida.writeBoolean(valor != null);
        if (valor != null) {
            salida.writeUTF(valor);
        }
    }

    // Ese sí o no indica si toca leer un texto o dejar el valor en null.
    private static String leerOpcional(DataInputStream entrada) throws IOException {
        return entrada.readBoolean() ? entrada.readUTF() : null;
    }
}
