import javax.swing.*;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MainGUI {

    private static final String RUTA_MASCOTAS = "mascotas_wow.csv";
    private static final String RUTA_ARMADURAS = "armaduras_armas_wow.csv";
    private static final String RUTA_MONTURAS = "monturas_wow.csv";
    private static final Path RUTA_BOT_MASCOTAS = Paths.get("data", "bot_mascotas.txt");
    private static final Path RUTA_BOT_ARMADURAS = Paths.get("data", "bot_armaduras.txt");
    private static final Path RUTA_BOT_MONTURAS = Paths.get("data", "bot_monturas.txt");
    // Súbelo (ej. 2000000.0) si quieres que el bot pueda ofertar por ítems caros
    private static final double ORO_INICIAL_BOT = 50000000.0;

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Usa el estilo por defecto si Nimbus no está disponible
        }

        Inventario catalogoGlobal = new Inventario();
        CargadorCatalogo cargador = new CargadorCatalogo();
        try {
            cargador.cargarTodo(RUTA_MASCOTAS, RUTA_ARMADURAS, RUTA_MONTURAS, catalogoGlobal);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error al leer los archivos CSV:\n" + e.getMessage(),
                    "Error de carga",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        GestorAutenticacion auth = new GestorAutenticacion();
        GestorPersistencia persistencia = new GestorPersistencia();
        persistencia.cargarUsuarios(auth.getUsuariosPorNombre());
        persistencia.cargarInventarios(auth.getUsuariosPorNombre(), catalogoGlobal);

        if (auth.getUsuariosPorNombre().isEmpty()) {
            GeneradorUsuariosAleatorios generadorDB = new GeneradorUsuariosAleatorios();
            int importados = 0;
            try {
                importados = generadorDB.importarInventariosDesdeBD(
                        Paths.get("data", "seed_inventarios.csv"),
                        catalogoGlobal,
                        auth,
                        persistencia
                );
            } catch (IOException e) {
                System.err.println("No se pudo leer seed_inventarios.csv: " + e.getMessage());
            }
            if (importados == 0 && auth.getUsuariosPorNombre().isEmpty()) {
                generadorDB.generarYGuardarUsuarios(
                        6, 6, 12, 25000.0, 150000.0,
                        catalogoGlobal, auth, persistencia
                );
            }
        }

        MotorEconomía motor = new MotorEconomía(catalogoGlobal);
        BotComerciante bot = new BotComerciante(motor);
        bot.actualizarOro(ORO_INICIAL_BOT, true);
        bot.configurarParametrosProbabilidad(0.0, 1.0, 8, 20261231L);
        bot.cargarCategoriasDesdeTxt(RUTA_BOT_MASCOTAS, RUTA_BOT_ARMADURAS, RUTA_BOT_MONTURAS);

        SwingUtilities.invokeLater(() -> {
            final InterfazPrincipal ventana = new InterfazPrincipal(auth, catalogoGlobal, motor, bot);
            ventana.setVisible(true);
        });
    }
}