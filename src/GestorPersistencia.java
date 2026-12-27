import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Map;

public class GestorPersistencia {

    private static final String SEPARADOR = ";";
    private static final Path CARPETA_DATA = Paths.get("data");
    private static final Path ARCHIVO_USUARIOS = CARPETA_DATA.resolve("usuarios.txt");
    private static final Path ARCHIVO_INVENTARIOS = CARPETA_DATA.resolve("inventarios.txt");
    private static final Path ARCHIVO_HISTORIAL = CARPETA_DATA.resolve("historial_subastas.txt");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public GestorPersistencia() {
        inicializarArchivos();
    }

    private void inicializarArchivos() {
        try {
            Files.createDirectories(CARPETA_DATA);
            if (Files.notExists(ARCHIVO_USUARIOS)) {
                Files.writeString(ARCHIVO_USUARIOS, "usuario;contrasena;oroDisponible" + System.lineSeparator(), StandardCharsets.UTF_8);
            }
            if (Files.notExists(ARCHIVO_INVENTARIOS)) {
                Files.writeString(ARCHIVO_INVENTARIOS, "usuario;idObjeto" + System.lineSeparator(), StandardCharsets.UTF_8);
            }
            if (Files.notExists(ARCHIVO_HISTORIAL)) {
                Files.writeString(ARCHIVO_HISTORIAL, "fecha;idObjeto;vendedor;comprador;precioFinal" + System.lineSeparator(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            System.err.println("Error al inicializar archivos en data/: " + e.getMessage());
        }
    }

    public synchronized void guardarUsuarios(Collection<Coleccionista> usuarios) {
        try (BufferedWriter bw = Files.newBufferedWriter(ARCHIVO_USUARIOS, StandardCharsets.UTF_8)) {
            bw.write("usuario;contrasena;oroDisponible");
            bw.newLine();
            for (Coleccionista u : usuarios) {
                bw.write(u.getUsuario() + SEPARADOR + u.getContrasena() + SEPARADOR + u.getOroDisponible());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar usuarios.txt: " + e.getMessage());
        }
    }

    public synchronized void cargarUsuarios(Map<String, Coleccionista> mapaUsuarios) {
        if (Files.notExists(ARCHIVO_USUARIOS)) {
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(ARCHIVO_USUARIOS, StandardCharsets.UTF_8)) {
            br.readLine(); // Saltar encabezado
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                if (partes.length < 3) {
                    continue;
                }
                String usuario = partes[0].trim();
                String contrasena = partes[1];
                double oro = Double.parseDouble(partes[2].trim());

                Coleccionista c = new Coleccionista();
                c.setUsuario(usuario);
                c.setContrasena(contrasena);
                if (oro > 0) {
                    c.actualizarOro(oro, true);
                }
                mapaUsuarios.put(usuario.toLowerCase(), c);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar usuarios.txt: " + e.getMessage());
        }
    }

    public synchronized void guardarInventarios(Collection<Coleccionista> usuarios) {
        try (BufferedWriter bw = Files.newBufferedWriter(ARCHIVO_INVENTARIOS, StandardCharsets.UTF_8)) {
            bw.write("usuario;idObjeto");
            bw.newLine();
            for (Coleccionista u : usuarios) {
                for (Coleccionables item : u.getInventarioPersonal().getListaObjetos()) {
                    bw.write(u.getUsuario() + SEPARADOR + item.getIdObjeto());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error al guardar inventarios.txt: " + e.getMessage());
        }
    }

    public synchronized void cargarInventarios(Map<String, Coleccionista> mapaUsuarios, Inventario catalogoGlobal) {
        if (Files.notExists(ARCHIVO_INVENTARIOS)) {
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(ARCHIVO_INVENTARIOS, StandardCharsets.UTF_8)) {
            br.readLine(); // Saltar encabezado
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                if (partes.length < 2) {
                    continue;
                }
                String claveUsuario = partes[0].trim().toLowerCase();
                String idObjeto = partes[1].trim();

                Coleccionista c = mapaUsuarios.get(claveUsuario);
                Coleccionables item = catalogoGlobal.obtenerItem(idObjeto);
                if (c != null && item != null && c.getInventarioPersonal().obtenerItem(idObjeto) == null) {
                    c.getInventarioPersonal().agregarItem(item);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar inventarios.txt: " + e.getMessage());
        }
    }

    public synchronized void registrarSubasta(String idObjeto, String vendedor, String comprador, double precioFinal) {
        String linea = String.join(SEPARADOR,
                LocalDateTime.now().format(FORMATO_FECHA),
                idObjeto,
                vendedor,
                comprador,
                String.format(java.util.Locale.US, "%.2f", precioFinal)
        );
        try (BufferedWriter bw = Files.newBufferedWriter(
                ARCHIVO_HISTORIAL,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            bw.write(linea);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error al registrar en historial_subastas.txt: " + e.getMessage());
        }
    }
}