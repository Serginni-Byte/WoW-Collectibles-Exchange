import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;

public class PanelImagen extends JPanel {

    private static final String[] CARPETAS_IMAGENES = {"images", "images/items", "imagenes"};
    private static final String[] EXTENSIONES_IMAGEN = {".png", ".jpg", ".jpeg", ".gif"};
    private final JLabel lblContenido;
    private final int ancho;
    private final int alto;

    public PanelImagen(int ancho, int alto, String textoInicial) {
        this.ancho = ancho;
        this.alto = alto;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(ancho, alto));
        setMinimumSize(new Dimension(ancho, alto));
        setBackground(TemaFantasia.CAMPO);
        setBorder(new LineBorder(TemaFantasia.BORDE));

        lblContenido = new JLabel(textoInicial, SwingConstants.CENTER);
        lblContenido.setForeground(TemaFantasia.SUAVE);
        lblContenido.setFont(new Font("SansSerif", Font.PLAIN, 11));
        add(lblContenido, BorderLayout.CENTER);
    }

    public void mostrarPlaceholder(String texto) {
        lblContenido.setIcon(null);
        lblContenido.setText(texto);
    }

    public void mostrarImagen(String rutaArchivo, String textoFallback) {
        if (rutaArchivo == null || rutaArchivo.isBlank()) {
            mostrarPlaceholder(textoFallback);
            return;
        }
        File archivo = new File(rutaArchivo);
        if (!archivo.exists() || !archivo.isFile()) {
            mostrarPlaceholder(textoFallback);
            return;
        }
        ImageIcon original = new ImageIcon(archivo.getPath());
        if (original.getIconWidth() <= 0 || original.getIconHeight() <= 0) {
            mostrarPlaceholder(textoFallback);
            return;
        }

        int maxW = Math.max(16, ancho - 8);
        int maxH = Math.max(16, alto - 8);
        double escala = Math.min(
                (double) maxW / original.getIconWidth(),
                (double) maxH / original.getIconHeight()
        );
        int nuevoW = Math.max(1, (int) Math.round(original.getIconWidth() * escala));
        int nuevoH = Math.max(1, (int) Math.round(original.getIconHeight() * escala));

        Image escalada = original.getImage().getScaledInstance(nuevoW, nuevoH, Image.SCALE_SMOOTH);
        lblContenido.setText("");
        lblContenido.setIcon(new ImageIcon(escalada));
    }

    public void mostrarImagenPorId(String idObjeto) {
        if (idObjeto == null || idObjeto.isBlank()) {
            mostrarPlaceholder("[ Sin imagen ]");
            return;
        }
        String idLimpio = idObjeto.trim();
        for (String carpeta : CARPETAS_IMAGENES) {
            for (String ext : EXTENSIONES_IMAGEN) {
                File f = new File(carpeta, idLimpio + ext);
                if (f.isFile()) {
                    mostrarImagen(f.getPath(), "[ Sin imagen ]");
                    return;
                }
            }
        }
        mostrarPlaceholder("<html><center>[ Espacio imagen ]<br>" + idLimpio + "</center></html>");
    }
}
