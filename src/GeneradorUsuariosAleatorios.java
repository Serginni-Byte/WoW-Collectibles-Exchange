import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GeneradorUsuariosAleatorios {

    private static final String SEPARADOR = ";";
    private static final Path ARCHIVO_SEED = Paths.get("data", "seed_inventarios.csv");

    private static final String[] PREFIJOS = {
            "Arthas", "Sylvan", "Thrall", "Jaina", "Varian",
            "Illidan", "Kael", "Tyrande", "Rexxar", "Voljin",
            "Malfu", "Anduin", "Baine", "Liadrin", "KhAdgar"
    };

    private final Random random;

    public GeneradorUsuariosAleatorios() {
        this.random = new Random();
    }

    public GeneradorUsuariosAleatorios(long semilla) {
        this.random = new Random(semilla);
    }

    public int generarYGuardarUsuarios(
            int cantidadUsuarios,
            int minItems,
            int maxItems,
            double oroMin,
            double oroMax,
            Inventario catalogoGlobal,
            GestorAutenticacion auth,
            GestorPersistencia persistencia
    ) {
        if (catalogoGlobal == null || catalogoGlobal.getListaObjetos().isEmpty()) {
            return 0;
        }

        List<Coleccionables> pool = new ArrayList<>(catalogoGlobal.getListaObjetos());
        int creados = 0;

        for (int i = 0; i < cantidadUsuarios; i++) {
            String usuario = generarNombreUnico(auth, i);
            String pass = "wow" + (1000 + random.nextInt(9000));
            double oroInicial = Math.round((oroMin + random.nextDouble() * (oroMax - oroMin)) * 100.0) / 100.0;

            if (!auth.registrar(usuario, pass, oroInicial)) {
                continue;
            }

            Coleccionista cuenta = auth.login(usuario, pass);
            if (cuenta == null) {
                continue;
            }

            int objetivoItems = minItems + random.nextInt(Math.max(1, maxItems - minItems + 1));
            poblarInventarioAleatorio(cuenta.getInventarioPersonal(), pool, objetivoItems);
            creados++;
        }

        if (persistencia != null && creados > 0) {
            persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
            persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
            exportarSeedCSV(auth, ARCHIVO_SEED);
        }

        return creados;
    }

    public int importarInventariosDesdeBD(
            Path rutaArchivo,
            Inventario catalogoGlobal,
            GestorAutenticacion auth,
            GestorPersistencia persistencia
    ) throws IOException {
        Path objetivo = (rutaArchivo != null) ? rutaArchivo : ARCHIVO_SEED;
        if (Files.notExists(objetivo)) {
            return 0;
        }

        int usuariosCreados = 0;
        int asignaciones = 0;
        try (BufferedReader br = Files.newBufferedReader(objetivo, StandardCharsets.UTF_8)) {
            br.readLine(); // Encabezado: usuario;contrasena;oro;ids_separados_por_coma
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(SEPARADOR, -1);
                if (partes.length < 4) {
                    continue;
                }

                String usuario = partes[0].trim();
                String pass = partes[1].trim();
                double oro = Double.parseDouble(partes[2].trim().replace(',', '.'));
                String idsRaw = partes[3].trim();

                if (auth.existeUsuario(usuario)) {
                    // No repoblar cuentas existentes para evitar resucitar ítems vendidos/borrados
                    continue;
                }
                if (!auth.registrar(usuario, pass, oro)) {
                    continue;
                }
                usuariosCreados++;

                Coleccionista cuenta = auth.getUsuariosPorNombre().get(usuario.toLowerCase());
                if (cuenta == null || idsRaw.isEmpty()) {
                    continue;
                }

                for (String id : idsRaw.split(",")) {
                    String idLimpio = id.trim();
                    Coleccionables item = catalogoGlobal.obtenerItem(idLimpio);
                    if (item != null && cuenta.getInventarioPersonal().obtenerItem(idLimpio) == null) {
                        cuenta.getInventarioPersonal().agregarItem(item);
                        asignaciones++;
                    }
                }
            }
        }

        if (persistencia != null && (usuariosCreados > 0 || asignaciones > 0)) {
            persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
            persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
        }
        return asignaciones;
    }

    private void poblarInventarioAleatorio(Inventario destino, List<Coleccionables> pool, int cantidad) {
        List<Coleccionables> copia = new ArrayList<>(pool);
        Collections.shuffle(copia, random);

        int agregados = 0;
        for (Coleccionables item : copia) {
            if (agregados >= cantidad) {
                break;
            }
            if (item != null && destino.obtenerItem(item.getIdObjeto()) == null) {
                destino.agregarItem(item);
                agregados++;
            }
        }
    }

    private String generarNombreUnico(GestorAutenticacion auth, int indice) {
        String base = PREFIJOS[random.nextInt(PREFIJOS.length)].toLowerCase();
        String candidato = base + "_" + (100 + random.nextInt(899)) + "_" + indice;
        while (auth.existeUsuario(candidato)) {
            candidato = base + "_" + random.nextInt(99999);
        }
        return candidato;
    }

    private void exportarSeedCSV(GestorAutenticacion auth, Path destino) {
        try {
            Files.createDirectories(destino.getParent());
            List<String> lineas = new ArrayList<>();
            lineas.add("usuario;contrasena;oro;ids_items");

            for (Coleccionista c : auth.getUsuariosPorNombre().values()) {
                List<String> ids = new ArrayList<>();
                for (Coleccionables item : c.getInventarioPersonal().getListaObjetos()) {
                    ids.add(item.getIdObjeto());
                }
                lineas.add(String.join(SEPARADOR,
                        c.getUsuario(),
                        c.getContrasena(),
                        String.valueOf(c.getOroDisponible()),
                        String.join(",", ids)
                ));
            }
            Files.write(destino, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("No se pudo exportar seed_inventarios.csv: " + e.getMessage());
        }
    }
}