// Aquí empieza el programa. Busca dónde están guardados los datos, los carga y abre la ventana o
// el menú de la consola.

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

public class App {
    private static final String NOMBRE_ARCHIVO = "datos-itm.dat";

    // Con --consola se puede abrir el menú de texto desde la terminal.
    public static void main(String[] args) {
        Path ruta = localizarArchivoRegistros();
        boolean consola = GraphicsEnvironment.isHeadless()
                || (args.length > 0 && "--consola".equals(args[0]));
        try {
            GestorObjetosPerdidos gestor = new GestorObjetosPerdidos(ruta);
            if (consola) {
                new MenuConsola(gestor).iniciar();
            } else {
                Interfaz_swing.abrir(gestor, ruta.resolveSibling("logoitm.jpg"));
            }
        // Si hay un problema al leer los datos, el programa muestra un aviso y detiene el
        // arranque.
        } catch (IOException error) {
            String mensaje = "No se pudieron cargar los registros de " + ruta + ".\n"
                    + "El archivo se conservó. Detalle: " + error;
            if (consola) {
                System.err.println(mensaje);
                System.exit(1);
            } else {
                SwingUtilities.invokeLater(() -> {
                    Dialogos_swing.error(null, "Error al cargar los registros", mensaje);
                    System.exit(1);
                });
            }
        // Si el guardado falla en la consola, se cierra la sesión para conservar el último archivo
        // que se guardó bien.
        } catch (UncheckedIOException error) {
            System.err.println("No se pudo guardar el último cambio en " + ruta + ".");
            System.err.println("La sesión se cerró para conservar el último guardado válido. Detalle: "
                    + error.getCause());
            System.exit(1);
        }
    }

    // Primero se busca la carpeta del proyecto a partir de la ubicación de las clases compiladas.
    private static Path localizarArchivoRegistros() {
        Path inicio = Path.of("").toAbsolutePath().normalize();
        var origen = App.class.getProtectionDomain().getCodeSource();
        if (origen != null && "file".equals(origen.getLocation().getProtocol())) {
            try {
                Path proyecto = buscarProyecto(Path.of(origen.getLocation().toURI()));
                if (proyecto != null) {
                    return proyecto.resolve(NOMBRE_ARCHIVO);
                }
            } catch (URISyntaxException error) {
                // Si esa ruta falla, la búsqueda sigue desde la carpeta de trabajo.
            }
        }
        // Si la ubicación de las clases no lleva al proyecto, se prueba desde la carpeta de
        // trabajo.
        Path proyecto = buscarProyecto(inicio);
        return (proyecto == null ? inicio : proyecto).resolve(NOMBRE_ARCHIVO);
    }

    // El programa va subiendo de carpeta en carpeta hasta encontrar el proyecto.
    private static Path buscarProyecto(Path inicio) {
        for (Path carpeta = inicio; carpeta != null; carpeta = carpeta.getParent()) {
            if (esCarpetaDelProyecto(carpeta)) {
                return carpeta;
            }
            Path subcarpeta = carpeta.resolve("Desarollo_proyectofinal");
            if (esCarpetaDelProyecto(subcarpeta)) {
                return subcarpeta;
            }
        }
        return null;
    }

    // La presencia de estos dos archivos Java sirve para reconocer la carpeta del proyecto.
    private static boolean esCarpetaDelProyecto(Path carpeta) {
        return Files.isRegularFile(carpeta.resolve("src/App.java"))
                && Files.isRegularFile(carpeta.resolve("src/ArchivoRegistros.java"));
    }
}
