import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.Locale;
import javax.imageio.ImageIO;

/**
 * Tema visual de fantasía medieval original para Java Swing.
 * No necesita bibliotecas externas. Las ilustraciones son opcionales.
 */
public final class TemaFantasia {
    public static final Color FONDO = new Color(18, 16, 15);
    public static final Color PANEL = new Color(35, 30, 25);
    public static final Color CAMPO = new Color(23, 20, 18);
    public static final Color ORO = new Color(224, 183, 102);
    public static final Color BORDE = new Color(117, 87, 47);
    public static final Color TEXTO = new Color(242, 227, 199);
    public static final Color SUAVE = new Color(185, 169, 143);
    public static final Color ERROR = new Color(255, 122, 115);
    public static final Color EXITO = new Color(145, 222, 158);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font TITULO = new Font("Serif", Font.BOLD, 25);


    private TemaFantasia() {}

    /** Antes de crear los controles de la ventana. */
    public static void instalar() {
        UIManager.put("Panel.background", PANEL);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Label.font", NORMAL);
        UIManager.put("Button.font", NORMAL.deriveFont(Font.BOLD));
        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("ComboBox.background", CAMPO);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", new Color(82, 59, 32));
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("TextField.background", CAMPO);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.caretForeground", ORO);
        UIManager.put("PasswordField.background", CAMPO);
        UIManager.put("PasswordField.foreground", TEXTO);
        UIManager.put("PasswordField.caretForeground", ORO);
        UIManager.put("TextArea.background", CAMPO);
        UIManager.put("TextArea.foreground", TEXTO);
        UIManager.put("TextArea.caretForeground", ORO);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Button.background", PANEL);
        UIManager.put("Button.foreground", TEXTO);
        UIManager.put("Button.disabledText", SUAVE);
        UIManager.put("ComboBox.disabledForeground", SUAVE);
        UIManager.put("ComboBox.disabledBackground", PANEL);
        UIManager.put("ScrollPane.background", CAMPO);
        UIManager.put("ScrollBar.background", PANEL);
        UIManager.put("ScrollBar.thumb", BORDE);
        UIManager.put("Table.background", CAMPO);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.selectionBackground", new Color(82, 59, 32));
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("TableHeader.background", PANEL);
        UIManager.put("TableHeader.foreground", ORO);
    }


    public static Border marco(String titulo) {
        TitledBorder b = BorderFactory.createTitledBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)),
            titulo, TitledBorder.LEADING, TitledBorder.TOP,
            new Font("Serif", Font.BOLD, 17), ORO);
        return BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(3, 2, 3, 2), b);
    }

    public static JButton boton(String texto) {
        return new BotonFantasia(texto, null, null, false);
    }

    public static JButton tarjeta(String titulo, String subtitulo, String imagen, Color acento) {
        String html = "<html><div style='color:#f6dfaa;font-family:serif;font-size:20pt;'>"
            + titulo + "</div><div style='color:#e2d3b9;font-size:10pt;'>"
            + subtitulo + "</div></html>";
        return new BotonFantasia(html, cargarImagen(imagen), acento, true);
    }

    public static JPanel fondo(LayoutManager layout, String imagen) {
        return new FondoFantasia(layout, cargarImagen(imagen));
    }

    private static BufferedImage cargarImagen(String ruta) {
        if (ruta == null || ruta.isEmpty()) return null;

        BufferedImage directa = leerImagenSiExiste(ruta);
        if (directa != null) return directa;

        String normalizada = ruta.replace('\\', '/');
        int ultimaBarra = normalizada.lastIndexOf('/');
        String archivo = ultimaBarra >= 0 ? normalizada.substring(ultimaBarra + 1) : normalizada;
        int ultimoPunto = archivo.lastIndexOf('.');
        String nombreBase = ultimoPunto > 0 ? archivo.substring(0, ultimoPunto) : archivo;

        String[] carpetas = {"images", "imagenes"};
        String[] extensiones = {".png", ".jpg", ".jpeg"};
        for (String carpeta : carpetas) {
            for (String ext : extensiones) {
                BufferedImage encontrada = leerImagenSiExiste(carpeta + "/" + nombreBase + ext);
                if (encontrada != null) return encontrada;
            }
        }
        return null;
    }

    private static BufferedImage leerImagenSiExiste(String ruta) {
        try (InputStream in = TemaFantasia.class.getResourceAsStream("/" + ruta)) {
            if (in != null) {
                BufferedImage img = ImageIO.read(in);
                if (img != null) return img;
            }
        } catch (IOException | SecurityException ex) {
            // Probar en disco
        }
        try {
            File f = new File(ruta);
            if (f.isFile()) {
                return ImageIO.read(f);
            }
        } catch (IOException | SecurityException ex) {
            // Sin archivo o formato no soportado por ImageIO (ej. .webp / .avif)
        }
        return null;
    }
    private static void cubrir(Graphics2D g, BufferedImage imagen, int w, int h) {
        double escala = Math.max(w / (double) imagen.getWidth(), h / (double) imagen.getHeight());
        int iw = (int) Math.ceil(imagen.getWidth() * escala);
        int ih = (int) Math.ceil(imagen.getHeight() * escala);
        g.drawImage(imagen, (w-iw)/2, (h-ih)/2, iw, ih, null);
    }

    /** Aplicar una sola vez a cada vista, después de crear sus controles. */
    public static void aplicar(Component c) {
        if (c instanceof JLabel) {
            JLabel l = (JLabel)c;
            Color anterior = l.getForeground();
            if (!ORO.equals(anterior) && !ERROR.equals(anterior)
                    && !EXITO.equals(anterior) && !SUAVE.equals(anterior)) l.setForeground(TEXTO);
        } else if (c instanceof JTable) {
            estilizarTabla((JTable)c);
            return;
        } else if (c instanceof JScrollPane) {
            JScrollPane s = (JScrollPane)c;
            s.setBorder(BorderFactory.createLineBorder(BORDE));
            s.getViewport().setBackground(CAMPO);
        } else if (c instanceof JTextField) {
            JTextField t = (JTextField)c;
            t.setBackground(CAMPO);
            t.setForeground(TEXTO);
            t.setCaretColor(ORO);
            t.setSelectionColor(new Color(93, 67, 38));
            t.setSelectedTextColor(Color.WHITE);
            t.setDisabledTextColor(SUAVE);
            t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(5, 7, 5, 7)));
        } else if (c instanceof JTextArea) {
            JTextArea t = (JTextArea)c;
            t.setBackground(CAMPO);
            t.setForeground(TEXTO);
            t.setCaretColor(ORO);
            t.setSelectionColor(new Color(93, 67, 38));
            t.setSelectedTextColor(Color.WHITE);
            t.setMargin(new Insets(9, 9, 9, 9));
        } else if (c instanceof JComboBox) {
            c.setBackground(CAMPO);
            c.setForeground(TEXTO);
        } else if (c instanceof JPanel && c.getClass() == JPanel.class) {
            JPanel p = (JPanel)c;
            // Los paneles con marco son sólidos; los contenedores dejan ver el fondo.
            p.setBackground(PANEL);
            p.setOpaque(p.getBorder() != null && !(p.getBorder() instanceof EmptyBorder));
        }
        if (c instanceof Container) {
            for (Component hijo : ((Container)c).getComponents()) aplicar(hijo);
        }
    }

    private static void estilizarTabla(JTable t) {
        t.setRowHeight(32);
        t.setFont(NORMAL);
        t.setBackground(CAMPO);
        t.setForeground(TEXTO);
        t.setGridColor(new Color(66, 51, 36));
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(79, 56, 31));
        t.setSelectionForeground(TEXTO);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionado, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
                setOpaque(true);
                setBackground(new Color(54, 42, 28));
                setForeground(ORO);
                setFont(NORMAL.deriveFont(Font.BOLD));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                    BorderFactory.createEmptyBorder(7, 6, 7, 6)));
                return this;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionado, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);
                int colModelo = tabla.convertColumnIndexToModel(columna);
                Color rareza = colorRareza(String.valueOf(tabla.getValueAt(fila,
                    tabla.convertColumnIndexToView(3))));
                setOpaque(true);
                setBackground(seleccionado ? tabla.getSelectionBackground()
                    : fila % 2 == 0 ? CAMPO : PANEL);
                setForeground(colModelo == 1 || colModelo == 3 ? rareza
                    : colModelo == 4 || colModelo == 5 ? ORO : TEXTO);
                setFont(NORMAL.deriveFont(colModelo == 1 || colModelo == 3 ? Font.BOLD : Font.PLAIN));
                setHorizontalAlignment(colModelo == 4 || colModelo == 5 ? RIGHT : LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                    foco ? BorderFactory.createLineBorder(ORO) : BorderFactory.createEmptyBorder(1,1,1,1),
                    BorderFactory.createEmptyBorder(2, 5, 2, 5)));
                return this;
            }
        });
        int[] anchos = {92, 200, 75, 90, 90, 100, 150};
        for (int i=0; i<t.getColumnCount() && i<anchos.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
    }

    public static Color colorRareza(String valor) {
        String s = Normalizer.normalize(valor, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replace('_', ' ').trim();
        if (s.contains("legend")) return new Color(255, 161, 64);
        if (s.contains("artefact") || s.contains("artifact")) return new Color(230, 204, 128);
        if (s.contains("epic")) return new Color(204, 145, 255);
        if (s.equals("raro") || s.equals("rara") || s.equals("rare")) return new Color(108, 170, 255);
        if (s.contains("poco comun") || s.contains("incomun") || s.contains("uncommon")) return new Color(114, 223, 112);
        if (s.contains("pobre") || s.contains("poor")) return new Color(168, 168, 168);
        return TEXTO;
    }

    private static void esquinas(Graphics2D g, int w, int h, Color color) {
        if (w < 26 || h < 26) return;
        g.setColor(color);
        g.setStroke(new BasicStroke(2));
        int a=4, b=12, r=w-5, d=h-5;
        g.drawLine(a,a,b,a); g.drawLine(a,a,a,b);
        g.drawLine(r,a,r-b+a,a); g.drawLine(r,a,r,b);
        g.drawLine(a,d,b,d); g.drawLine(a,d,a,d-b+a);
        g.drawLine(r,d,r-b+a,d); g.drawLine(r,d,r,d-b+a);
    }

    private static class FondoFantasia extends JPanel {
        private final BufferedImage imagen;
        FondoFantasia(LayoutManager layout, BufferedImage imagen) {
            super(layout);
            this.imagen=imagen;
            setOpaque(true);
        }

        @Override protected void paintComponent(Graphics original) {
            super.paintComponent(original);
            int w=getWidth(), h=getHeight();
            if (w<=0 || h<=0) return;
            Graphics2D g=(Graphics2D)original.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setPaint(new GradientPaint(0,0,new Color(53,42,29),w,h,FONDO));
            g.fillRect(0,0,w,h);
            if (imagen != null) {
                cubrir(g, imagen, w, h);
                g.setColor(new Color(10,8,6,125));
                g.fillRect(0,0,w,h);
            }
            // Marco original pintado; no depende de texturas externas.
            g.setColor(new Color(145,110,60,100));
            if(w>20 && h>20) g.drawRect(8,8,w-17,h-17);
            esquinas(g,w,h,BORDE);
            g.dispose();
        }
    }

    private static class BotonFantasia extends JButton {
        private final BufferedImage imagen;
        private final Color acento;
        private final boolean grande;

        BotonFantasia(String texto, BufferedImage imagen, Color acento, boolean grande) {
            super(texto);
            this.imagen=imagen;
            this.acento=acento != null ? acento : BORDE;
            this.grande=grande;
            setUI(new BasicButtonUI());
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false); // Se dibuja el foco de teclado en paintComponent.
            setRolloverEnabled(true);
            setForeground(TEXTO);
            setFont(NORMAL.deriveFont(Font.BOLD));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(grande?13:7, grande?22:12, grande?20:7, grande?18:12));
            if(grande) {
                setHorizontalAlignment(SwingConstants.LEFT);
                setVerticalAlignment(SwingConstants.BOTTOM);
            }
            getModel().addChangeListener(e -> repaint());
        }

        @Override protected void paintComponent(Graphics original) {
            int w=getWidth(), h=getHeight();
            if(w<=2 || h<=2) return;
            Graphics2D g=(Graphics2D)original.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            boolean activo=Boolean.TRUE.equals(getClientProperty("vistaActiva"));
            boolean hover=getModel().isRollover() && isEnabled();
            boolean presionado=getModel().isPressed() && isEnabled();
            Color arriba=activo?new Color(100,66,27):hover?new Color(89,63,35):new Color(55,42,28);
            Color abajo=presionado?new Color(67,43,21):new Color(24,21,18);
            if(!isEnabled()&&!activo) arriba=new Color(43,39,34);
            g.setPaint(new GradientPaint(0,0,arriba,0,h,abajo));
            g.fillRect(1,1,w-2,h-2);
            if(grande) {
                if(imagen!=null) cubrir(g,imagen,w,h);
                else {
                    g.setPaint(new GradientPaint(0,h,arriba,w,0,acento.darker()));
                    g.fillRect(1,1,w-2,h-2);
                    g.setColor(new Color(230,201,150,47));
                    int radio=Math.min(w/3,h+20);
                    g.drawOval(w-radio-18,-radio/3,radio,radio);
                    g.drawOval(w-radio-10,-radio/3+8,radio-16,radio-16);
                }
                g.setPaint(new GradientPaint(0,0,new Color(0,0,0,15),0,h,new Color(10,8,6,238)));
                g.fillRect(1,1,w-2,h-2);
                if(hover){g.setColor(new Color(240,193,115,32));g.fillRect(1,1,w-2,h-2);}
            }
            g.setColor(activo||hover||hasFocus()?ORO:BORDE);
            g.drawRect(0,0,w-1,h-1);
            esquinas(g,w,h,activo||hover||hasFocus()?ORO:BORDE);
            if(hasFocus()) {
                g.setColor(ORO);
                g.drawRect(3,3,w-7,h-7);
            }
            g.dispose();
            super.paintComponent(original);
        }
    }
}
