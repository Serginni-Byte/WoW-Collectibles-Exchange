import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class CargadorCatalogo {

    private static final String SEPARADOR = ";";

    public void cargarMascotas(String rutaArchivo, Inventario destino) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(rutaArchivo), StandardCharsets.UTF_8))) {
            br.readLine(); // Saltar encabezado
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] c = linea.split(SEPARADOR, -1);
                Mascotas mascota = new Mascotas(
                        Integer.parseInt(c[0].trim()),     // nivelActual
                        c[1].trim(),                       // familiaAtaque
                        c[2].trim(),                       // idObjeto
                        c[3].trim(),                       // nombre
                        c[4].trim(),                       // rareza
                        Float.parseFloat(c[5].trim()),     // tasaDrop
                        Double.parseDouble(c[6].trim()),   // precioBase
                        Boolean.parseBoolean(c[7].trim())  // descatalogado
                );
                destino.agregarItem(mascota);
            }
        }
    }

    public void cargarArmadurasArmas(String rutaArchivo, Inventario destino) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(rutaArchivo), StandardCharsets.UTF_8))) {
            br.readLine(); // Saltar encabezado
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] c = linea.split(SEPARADOR, -1);
                ArmaduraArmas armadura = new ArmaduraArmas(
                        c[0].trim(),                       // tipoArmadura
                        c[1].trim(),                       // idObjeto
                        c[2].trim(),                       // nombre
                        c[3].trim(),                       // rareza
                        Float.parseFloat(c[4].trim()),     // tasaDrop
                        Double.parseDouble(c[5].trim()),   // precioBase
                        Boolean.parseBoolean(c[6].trim())  // descatalogado
                );
                destino.agregarItem(armadura);
            }
        }
    }

    public void cargarMonturas(String rutaArchivo, Inventario destino) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(rutaArchivo), StandardCharsets.UTF_8))) {
            br.readLine(); // Saltar encabezado
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] c = linea.split(SEPARADOR, -1);
                Monturas montura = new Monturas(
                        Boolean.parseBoolean(c[0].trim()), // esTCG
                        Integer.parseInt(c[1].trim()),     // velocidad
                        c[2].trim(),                       // idObjeto
                        c[3].trim(),                       // nombre
                        c[4].trim(),                       // rareza
                        Float.parseFloat(c[5].trim()),     // tasaDrop
                        Double.parseDouble(c[6].trim()),   // precioBase
                        Boolean.parseBoolean(c[7].trim())  // descatalogado
                );
                destino.agregarItem(montura);
            }
        }
    }

    public void cargarTodo(String rutaMascotas, String rutaArmaduras, String rutaMonturas, Inventario destino)
            throws IOException {
        cargarMascotas(rutaMascotas, destino);
        cargarArmadurasArmas(rutaArmaduras, destino);
        cargarMonturas(rutaMonturas, destino);
    }
}