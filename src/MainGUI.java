import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Paths;

public class MainGUI {

    private static final String RUTA_MASCOTAS = "mascotas_wow.csv";
    private static final String RUTA_ARMADURAS = "armaduras_armas_wow.csv";
    private static final String RUTA_MONTURAS = "monturas_wow.csv";
    // Súbelo (ej. 2000000.0) si quieres que el bot pueda ofertar por los 4 ítems iniciales caros
    private static final double ORO_INICIAL_BOT = 50000000.0;

    public static void main(String[] args) throws IOException {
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


        GeneradorUsuariosAleatorios generadorDB = new GeneradorUsuariosAleatorios();
        int importados = generadorDB.importarInventariosDesdeBD(
                Paths.get("data", "seed_inventarios.csv"),
                catalogoGlobal,
                auth,
                persistencia
        );
        if (importados == 0 && auth.getUsuariosPorNombre().size() < 5) {
            generadorDB.generarYGuardarUsuarios(
                    6, 6, 12, 25000.0, 150000.0,
                    catalogoGlobal, auth, persistencia
            );
        }

        MotorEconomía motor = new MotorEconomía(catalogoGlobal);
        BotComerciante bot = new BotComerciante(motor);
        bot.actualizarOro(ORO_INICIAL_BOT, true);

        SwingUtilities.invokeLater(() -> {
            final InterfazPrincipal ventana = new InterfazPrincipal(auth, catalogoGlobal, motor, bot);
            ventana.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            ventana.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
                    persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
                    ventana.dispose();
                }
            });
            ventana.setVisible(true);
        });
    }
}