import javax.swing.*;
import java.io.IOException;

public class MainGUI {

    private static final String RUTA_MASCOTAS = "mascotas_wow.csv";
    private static final String RUTA_ARMADURAS = "armaduras_armas_wow.csv";
    private static final String RUTA_MONTURAS = "monturas_wow.csv";
    // Súbelo (ej. 2000000.0) si quieres que el bot pueda ofertar por los 4 ítems iniciales caros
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
        MotorEconomía motor = new MotorEconomía(catalogoGlobal);
        BotComerciante bot = new BotComerciante(motor);
        bot.actualizarOro(ORO_INICIAL_BOT, true);

        SwingUtilities.invokeLater(() -> {
            InterfazPrincipal ventana = new InterfazPrincipal(auth, catalogoGlobal, motor, bot);
            ventana.setVisible(true);
        });
    }
}
