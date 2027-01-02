import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.net.URL;
import java.util.*;

public class InterfazPrincipal extends JFrame {

    // Índices del vector de ventanas/pestañas
    public static final int VISTA_ACCESO = 0;
    public static final int VISTA_INICIO = 1;
    public static final int VISTA_INVENTARIO = 2;
    public static final int VISTA_CATALOGO = 3;
    public static final int VISTA_SUBASTAS = 4;
    public static final int VISTA_BOT_ECONOMIA = 5;
    public static final int VISTA_TRADES = 6;
    private int rondaTrade = 0;
    private int rondaSubasta = 0;

    private static final String[] NOMBRES_VISTAS = {
            "Acceso", "Inicio", "Inventario", "Catálogo", "Subastas", "Bot y Economía", "Trades"
    };

    private static final String[] IDS_INICIALES = {"MNT-50818", "ARM-001", "PET-2540", "MNT-32458"};
    private static final double ORO_INICIAL_REGISTRO = 5000000.0;

    // Modelo de negocio existente
    private final GestorAutenticacion auth;
    private final GestorPersistencia persistencia = new GestorPersistencia();
    private final Inventario catalogoGlobal;
    private final MotorEconomía motorEconomia;
    private final BotComerciante bot;
    private final Set<String> cuentasInicializadas = new HashSet<>();
    private Coleccionista jugadorActual;
    private CasaSubastas subastaActiva;
    private Timer timerSubasta;

    // Vector donde cada elemento es una ventana/pestaña
    private final JPanel[] vistas = new JPanel[7];
    private final JButton[] botonesNav = new JButton[7];
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelContenedor = new JPanel(cardLayout);
    private JPanel barraNavegacion;

    // Controles - Vista Acceso
    private JTextField txtLoginUsuario;
    private JPasswordField txtLoginContrasena;
    private JLabel lblMensajeAcceso;

    // Controles - Vista Inicio
    private JLabel lblBienvenida;
    private JLabel lblResumenOro;
    private JLabel lblResumenColeccion;

    // Controles - Vista Inventario
    private DefaultTableModel modeloInventario;
    private JTable tablaInventario;
    private JLabel lblInvInfo;
    private JTextField txtInvIdRemover;
    private JTextArea txtInvDetalle;
    private PanelImagen imgInvItem;
    private JButton btnEntrenarMascota;
    private JButton btnEquiparArmadura;

    // Controles - Vista Catálogo
    private DefaultTableModel modeloCatalogo;
    private JTable tablaCatalogo;
    private JTextField txtCatBuscar;
    private JComboBox<String> cmbCatTipo;
    private JTextField txtCatIdAgregar;
    private JLabel lblCatContador;
    private JTextArea txtCatDetalle;
    private PanelImagen imgCatItem;

    // Controles - Vista Subastas
    private JComboBox<ItemCombo> cmbSubastaItem;
    private JLabel lblSubastaBase;
    private JLabel lblSubastaValor;
    private JTextField txtSubastaPrecioInicial;
    private JSpinner spnSubastaTiempo;
    private JButton btnAbrirSubasta;
    private JButton btnBotOfertar;
    private JButton btnCerrarSubasta;
    private PanelImagen imgSubasta;
    private JLabel lblSubEstado;
    private JLabel lblSubPujaActual;
    private JLabel lblSubMejorPostor;
    private JLabel lblSubTiempo;
    private JLabel lblSubSaldos;
    private JTextArea txtSubLog;

    // Controles - Vista Bot y Economía
    private DefaultTableModel modeloBot;
    private JTable tablaBot;
    private JLabel lblBotOro;
    private JLabel lblBotCantidad;
    private JLabel lblInflacionActual;
    private JTextArea txtBotDetalle;
    private PanelImagen imgBotItem;
    private JLabel lblBotAuditoria;

    // Controles - Vista Trades
    private JComboBox<ItemCombo> cmbTradeItemJugador;
    private JComboBox<ItemCombo> cmbTradeItemBot;
    private PanelImagen imgTradeJugador;
    private PanelImagen imgTradeBot;
    private JLabel lblTradeRetratoJugador;
    private JLabel lblTradeRetratoBot;
    private JLabel lblTradeResumenJugador;
    private JLabel lblTradeResumenBot;
    private JLabel lblTradeEstado;
    private JTextArea txtTradeLog;

    public InterfazPrincipal(
            GestorAutenticacion auth,
            Inventario catalogoGlobal,
            MotorEconomía motorEconomia,
            BotComerciante bot
    ) {
        this.auth = auth;
        this.catalogoGlobal = catalogoGlobal;
        this.motorEconomia = motorEconomia;
        this.bot = bot;

        TemaFantasia.instalar();
        UIManager.put("OptionPane.messageForeground", Color.BLACK);
        setTitle("WoW Collectibles Exchange");
        setSize(1280, 760);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardarEstado();
                dispose();
            }
        });

        barraNavegacion = crearBarraNavegacion();
        TemaFantasia.aplicar(barraNavegacion);
        add(barraNavegacion, BorderLayout.NORTH);

        // Poblar el vector con cada ventana/pestaña
        vistas[VISTA_ACCESO] = crearVistaAcceso();
        vistas[VISTA_INICIO] = crearVistaInicio();
        vistas[VISTA_INVENTARIO] = crearVistaInventario();
        vistas[VISTA_CATALOGO] = crearVistaCatalogo();
        vistas[VISTA_SUBASTAS] = crearVistaSubastas();
        vistas[VISTA_BOT_ECONOMIA] = crearVistaBotEconomia();
        vistas[VISTA_TRADES] = crearVistaTrades();

        for (int i = 0; i < vistas.length; i++) {
            TemaFantasia.aplicar(vistas[i]);
            panelContenedor.add(vistas[i], String.valueOf(i));
        }
        add(panelContenedor, BorderLayout.CENTER);

        timerSubasta = new Timer(1000, e -> tickSubasta());

        mostrarVista(VISTA_ACCESO);
    }

    @Override
    public void dispose() {
        detenerTimerSubasta();
        guardarEstado();
        super.dispose();
    }

    private void guardarEstado() {
        if (auth == null) {
            return;
        }
        persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
        persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
    }

    public JPanel[] getVistas() {
        return vistas;
    }

    public void mostrarVista(int indice) {
        if (indice < 0 || indice >= vistas.length) {
            return;
        }
        barraNavegacion.setVisible(indice != VISTA_ACCESO);

        for (int i = 1; i < botonesNav.length; i++) {
            if (botonesNav[i] != null) {
                boolean esActual = (i == indice);
                botonesNav[i].putClientProperty("vistaActiva", esActual);
                botonesNav[i].setEnabled(true);
                botonesNav[i].repaint();
                botonesNav[i].setFont(botonesNav[i].getFont().deriveFont(esActual ? Font.BOLD : Font.PLAIN));
            }
        }

        if (jugadorActual != null) {
            switch (indice) {
                case VISTA_INICIO:
                    refrescarInicio();
                    break;
                case VISTA_INVENTARIO:
                    refrescarInventario(null);
                    break;
                case VISTA_CATALOGO:
                    refrescarCatalogo();
                    break;
                case VISTA_SUBASTAS:
                    refrescarVistaSubastas();
                    break;
                case VISTA_BOT_ECONOMIA:
                    refrescarVistaBot();
                    break;
                case VISTA_TRADES:
                    refrescarVistaTrades(true);
                    break;
                default:
                    break;
            }
        }

        cardLayout.show(panelContenedor, String.valueOf(indice));
        setTitle("WoW Collectibles Exchange - " + NOMBRES_VISTAS[indice]);
    }

    private JPanel crearBarraNavegacion() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TemaFantasia.BORDE));

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 9));
        JLabel marca = new JLabel("COLLECTIBLES  /  EXCHANGE");
        marca.setFont(new Font("Serif", Font.BOLD, 16));
        marca.setForeground(TemaFantasia.ORO);
        marca.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 12));
        izquierda.add(marca);
        for (int i = 1; i < vistas.length; i++) {
            final int destino = i;
            JButton btn = TemaFantasia.boton(NOMBRES_VISTAS[i]);
            btn.addActionListener(e -> {
                if (!Boolean.TRUE.equals(btn.getClientProperty("vistaActiva"))) {
                    mostrarVista(destino);
                }
            });
            botonesNav[i] = btn;
            izquierda.add(btn);
        }

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 9));
        JButton btnSalirSesion = TemaFantasia.boton("Cerrar sesión");
        btnSalirSesion.addActionListener(e -> cerrarSesion());
        derecha.add(btnSalirSesion);

        barra.add(izquierda, BorderLayout.CENTER);
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    // ==================== VISTA 0: ACCESO ====================
    private JPanel crearVistaAcceso() {
        JPanel panel = TemaFantasia.fondo(new GridBagLayout(), "imagenes/fondo-acceso.jpg");

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                TemaFantasia.marco("Acceso de coleccionista"),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel tituloAcceso = new JLabel("COLLECTIBLES EXCHANGE", SwingConstants.CENTER);
        tituloAcceso.setFont(new Font("Serif", Font.BOLD, 29));
        tituloAcceso.setForeground(TemaFantasia.ORO);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        tarjeta.add(tituloAcceso, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        tarjeta.add(new JLabel("Usuario:"), gbc);

        txtLoginUsuario = new JTextField(18);
        gbc.gridx = 1;
        tarjeta.add(txtLoginUsuario, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        tarjeta.add(new JLabel("Contraseña:"), gbc);

        txtLoginContrasena = new JPasswordField(18);
        gbc.gridx = 1;
        tarjeta.add(txtLoginContrasena, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        JButton btnIngresar = TemaFantasia.boton("Ingresar");
        JButton btnRegistrar = TemaFantasia.boton("Registrarse");
        JButton btnSalir = TemaFantasia.boton("Salir");
        panelBotones.add(btnIngresar);
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnSalir);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        tarjeta.add(panelBotones, gbc);

        lblMensajeAcceso = new JLabel("Registra una cuenta nueva o inicia sesión.", SwingConstants.CENTER);
        lblMensajeAcceso.setForeground(TemaFantasia.SUAVE);
        gbc.gridy = 4;
        tarjeta.add(lblMensajeAcceso, gbc);

        btnIngresar.addActionListener(e -> ejecutarLogin());
        btnRegistrar.addActionListener(e -> ejecutarRegistro());
        btnSalir.addActionListener(e -> {
            guardarEstado();
            dispose();
        });
        txtLoginContrasena.addActionListener(e -> ejecutarLogin());

        panel.add(tarjeta);
        return panel;
    }

    private void ejecutarLogin() {
        String usuario = txtLoginUsuario.getText().trim();
        String contrasena = new String(txtLoginContrasena.getPassword());

        Coleccionista sesion = auth.login(usuario, contrasena);
        txtLoginContrasena.setText("");

        if (sesion == null) {
            lblMensajeAcceso.setText("Usuario o contraseña incorrectos.");
            lblMensajeAcceso.setForeground(TemaFantasia.ERROR);
            return;
        }

        jugadorActual = sesion;
        lblMensajeAcceso.setText("Sesión iniciada.");
        lblMensajeAcceso.setForeground(TemaFantasia.EXITO);
        mostrarVista(VISTA_INICIO);
    }

    private void ejecutarRegistro() {
        String usuario = txtLoginUsuario.getText().trim();
        String contrasena = new String(txtLoginContrasena.getPassword());

        boolean creado = auth.registrar(usuario, contrasena, ORO_INICIAL_REGISTRO);
        txtLoginContrasena.setText("");

        if (!creado) {
            lblMensajeAcceso.setText("No se pudo registrar (campos vacíos o usuario existente).");
            lblMensajeAcceso.setForeground(TemaFantasia.ERROR);
            return;
        }

        Coleccionista sesion = auth.login(usuario, contrasena);
        if (sesion == null) {
            lblMensajeAcceso.setText("No se pudo abrir la sesión de la cuenta creada.");
            lblMensajeAcceso.setForeground(TemaFantasia.ERROR);
            return;
        }

        String clave = sesion.getUsuario().trim().toLowerCase(Locale.ROOT);
        if (cuentasInicializadas.add(clave)) {
            for (String id : IDS_INICIALES) {
                Coleccionables item = catalogoGlobal.obtenerItem(id);
                if (item != null && sesion.getInventarioPersonal().obtenerItem(id) == null) {
                    sesion.getInventarioPersonal().agregarItem(item);
                }
            }
        }

        persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
        persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());

        lblMensajeAcceso.setText(String.format(Locale.US,
                "Cuenta creada con %.2f oro. Ahora pulsa Ingresar.", ORO_INICIAL_REGISTRO));
        lblMensajeAcceso.setForeground(TemaFantasia.EXITO);
    }

    private void cerrarSesion() {
        if (subastaActiva != null && subastaActiva.estaActiva()) {
            int resp = JOptionPane.showConfirmDialog(
                    this,
                    "Hay una subasta activa. Si cierras sesión se cancelará la cuenta regresiva.\n¿Deseas continuar?",
                    "Confirmar cierre de sesión",
                    JOptionPane.YES_NO_OPTION
            );
            if (resp != JOptionPane.YES_OPTION) {
                return;
            }
        }
        detenerTimerSubasta();
        guardarEstado();
        subastaActiva = null;
        jugadorActual = null;
        txtLoginContrasena.setText("");
        lblMensajeAcceso.setText("Sesión cerrada.");
        lblMensajeAcceso.setForeground(TemaFantasia.SUAVE);
        mostrarVista(VISTA_ACCESO);
    }

    // ==================== VISTA 1: MENÚ DE INICIO ====================
    private JPanel crearVistaInicio() {
        JPanel panel = TemaFantasia.fondo(new BorderLayout(12, 12), "imagenes/fondo-inicio.jpg");
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel cabecera = new JPanel(new BorderLayout(12, 8));
        cabecera.setBorder(TemaFantasia.marco("Resumen de Cuenta"));

        JPanel datosCuenta = new JPanel();
        datosCuenta.setLayout(new BoxLayout(datosCuenta, BoxLayout.Y_AXIS));
        lblBienvenida = new JLabel("Bienvenido");
        lblBienvenida.setFont(TemaFantasia.TITULO);
        lblBienvenida.setForeground(TemaFantasia.ORO);
        lblResumenOro = new JLabel("Oro disponible: 0.00 oro");
        lblResumenOro.setForeground(TemaFantasia.ORO);
        lblResumenOro.setFont(new Font("Serif", Font.BOLD, 20));
        lblResumenColeccion = new JLabel("Colección: 0 ítems | Valor estimado: 0.00 oro");
        datosCuenta.add(lblBienvenida);
        datosCuenta.add(Box.createVerticalStrut(6));
        datosCuenta.add(lblResumenOro);
        datosCuenta.add(Box.createVerticalStrut(3));
        datosCuenta.add(lblResumenColeccion);

        cabecera.add(datosCuenta, BorderLayout.CENTER);

        JPanel cuadricula = new JPanel(new GridLayout(2, 2, 12, 12));
        cuadricula.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        JButton btnIrInv = TemaFantasia.tarjeta("Mi inventario", "Colección, mascotas y equipamiento", "imagenes/menu-inventario.jpg", new Color(106, 85, 46));
        btnIrInv.addActionListener(e -> mostrarVista(VISTA_INVENTARIO));

        JButton btnIrCat = TemaFantasia.tarjeta("Catálogo global", "Explora y añade coleccionables", "imagenes/menu-catalogo.jpg", new Color(55, 88, 84));
        btnIrCat.addActionListener(e -> mostrarVista(VISTA_CATALOGO));

        JButton btnIrSub = TemaFantasia.tarjeta("Casa de subastas", "Administra tus subastas y pujas", "imagenes/menu-subastas.jpg", new Color(118, 67, 39));
        btnIrSub.addActionListener(e -> mostrarVista(VISTA_SUBASTAS));

        JButton btnIrBot = TemaFantasia.tarjeta("Bot y economía", "Comerciante e inflación del mercado", "imagenes/menu-economia.jpg", new Color(78, 67, 100));
        btnIrBot.addActionListener(e -> mostrarVista(VISTA_BOT_ECONOMIA));

        cuadricula.add(btnIrInv);
        cuadricula.add(btnIrCat);
        cuadricula.add(btnIrSub);
        cuadricula.add(btnIrBot);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnIrTrades = TemaFantasia.boton("Ir a Trades");
        btnIrTrades.addActionListener(e -> mostrarVista(VISTA_TRADES));
        JButton btnCerrar = TemaFantasia.boton("Cerrar sesión");
        btnCerrar.addActionListener(e -> cerrarSesion());
        JButton btnSalir = TemaFantasia.boton("Salir");
        btnSalir.addActionListener(e -> {
            guardarEstado();
            dispose();
        });
        pie.add(btnIrTrades);
        pie.add(btnCerrar);
        pie.add(btnSalir);

        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(cuadricula, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarInicio() {
        lblBienvenida.setText("Bienvenido, " + jugadorActual.getUsuario());
        lblResumenOro.setText(String.format(Locale.US,
                "Oro disponible: %.2f oro", jugadorActual.getOroDisponible()));
        lblResumenColeccion.setText(String.format(Locale.US,
                "Colección: %d ítems | Valor estimado: %.2f oro | Catálogo global: %d ítems",
                jugadorActual.getInventarioPersonal().getCantidadItems(),
                jugadorActual.calcularValorTotalColeccion(),
                catalogoGlobal.getCantidadItems()));
    }

    // ==================== VISTA 2: INVENTARIO ====================
    private JPanel crearVistaInventario() {
        JPanel panel = TemaFantasia.fondo(new BorderLayout(8, 8), null);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel superior = new JPanel(new BorderLayout(8, 4));
        lblInvInfo = new JLabel("Inventario: 0 ítems");
        JPanel barraRemover = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        barraRemover.add(new JLabel("Remover ID:"));
        txtInvIdRemover = new JTextField(10);
        JButton btnRemoverId = TemaFantasia.boton("Remover por ID");
        btnRemoverId.addActionListener(e -> removerItemInventario(txtInvIdRemover.getText().trim()));
        barraRemover.add(txtInvIdRemover);
        barraRemover.add(btnRemoverId);
        superior.add(lblInvInfo, BorderLayout.WEST);
        superior.add(barraRemover, BorderLayout.EAST);

        modeloInventario = crearModeloTabla();
        tablaInventario = new JTable(modeloInventario);
        tablaInventario.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaInventario.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalleInventario();
            }
        });

        JPanel panelDetalle = crearPanelLateralDetalle(
                imgInvItem = new PanelImagen(190, 155, "[ Sin selección ]"),
                txtInvDetalle = crearAreaDetalle()
        );

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnRemoverSel = TemaFantasia.boton("Remover seleccionado");
        btnEntrenarMascota = TemaFantasia.boton("Entrenar mascota (+100 XP)");
        btnEquiparArmadura = TemaFantasia.boton("Equipar visualmente");
        JButton btnSubastarSel = TemaFantasia.boton("Subastar seleccionado");
        JButton btnRefrescar = TemaFantasia.boton("Actualizar");

        btnEntrenarMascota.setEnabled(false);
        btnEquiparArmadura.setEnabled(false);

        btnRemoverSel.addActionListener(e -> {
            String id = obtenerIdSeleccionado(tablaInventario);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Selecciona un ítem de la tabla.");
                return;
            }
            removerItemInventario(id);
        });
        btnEntrenarMascota.addActionListener(e -> entrenarMascotaSeleccionada());
        btnEquiparArmadura.addActionListener(e -> equiparArmaduraSeleccionada());
        btnSubastarSel.addActionListener(e -> enviarSeleccionASubasta());
        btnRefrescar.addActionListener(e -> refrescarInventario(obtenerIdSeleccionado(tablaInventario)));

        acciones.add(btnRemoverSel);
        acciones.add(btnEntrenarMascota);
        acciones.add(btnEquiparArmadura);
        acciones.add(btnSubastarSel);
        acciones.add(btnRefrescar);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaInventario), BorderLayout.CENTER);
        panel.add(panelDetalle, BorderLayout.EAST);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarInventario(String idMantenerSeleccion) {
        cargarFilasInventario(modeloInventario, jugadorActual.getInventarioPersonal(), "", "Todos");
        lblInvInfo.setText(String.format(Locale.US,
                "Ítems: %d | Valor colección: %.2f oro | Oro disponible: %.2f oro",
                jugadorActual.getInventarioPersonal().getCantidadItems(),
                jugadorActual.calcularValorTotalColeccion(),
                jugadorActual.getOroDisponible()));

        if (idMantenerSeleccion != null) {
            seleccionarFilaPorId(tablaInventario, idMantenerSeleccion);
        }
        actualizarDetalleInventario();
    }

    private void actualizarDetalleInventario() {
        String id = obtenerIdSeleccionado(tablaInventario);
        if (id == null) {
            imgInvItem.mostrarPlaceholder("[ Sin selección ]");
            txtInvDetalle.setText("Selecciona un ítem para ver sus datos.");
            btnEntrenarMascota.setEnabled(false);
            btnEquiparArmadura.setEnabled(false);
            return;
        }
        Coleccionables item = jugadorActual.getInventarioPersonal().obtenerItem(id);
        if (item == null) {
            imgInvItem.mostrarPlaceholder("[ Sin selección ]");
            txtInvDetalle.setText("");
            btnEntrenarMascota.setEnabled(false);
            btnEquiparArmadura.setEnabled(false);
            return;
        }
        imgInvItem.mostrarImagenPorId(item.getIdObjeto());
        txtInvDetalle.setText(formatearDetalle(item));

        if (item instanceof Mascotas) {
            Mascotas m = (Mascotas) item;
            btnEntrenarMascota.setEnabled(m.getNivelActual() < 25);
        } else {
            btnEntrenarMascota.setEnabled(false);
        }

        if (item instanceof ArmaduraArmas) {
            ArmaduraArmas a = (ArmaduraArmas) item;
            btnEquiparArmadura.setEnabled(!a.isEquipada());
        } else {
            btnEquiparArmadura.setEnabled(false);
        }
    }

    private void removerItemInventario(String id) {
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa o selecciona un ID válido.");
            return;
        }
        Coleccionables removido = jugadorActual.getInventarioPersonal().removerItem(id);
        if (removido != null) {
            txtInvIdRemover.setText("");
            refrescarInventario(null);
            JOptionPane.showMessageDialog(this, "Removido: " + removido.getNombre());
            persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
        } else {
            JOptionPane.showMessageDialog(this, "No tienes ese ID en tu inventario.");
        }
    }

    private void entrenarMascotaSeleccionada() {
        String id = obtenerIdSeleccionado(tablaInventario);
        if (id == null) {
            return;
        }
        Coleccionables item = jugadorActual.getInventarioPersonal().obtenerItem(id);
        if (item instanceof Mascotas) {
            Mascotas m = (Mascotas) item;
            if (m.getNivelActual() >= 25) {
                JOptionPane.showMessageDialog(this, "Esta mascota ya está en nivel máximo (25).");
                return;
            }
            m.entrenar(100);
            refrescarInventario(id);
        }
    }

    private void equiparArmaduraSeleccionada() {
        String id = obtenerIdSeleccionado(tablaInventario);
        if (id == null) {
            return;
        }
        Coleccionables item = jugadorActual.getInventarioPersonal().obtenerItem(id);
        if (item instanceof ArmaduraArmas) {
            ArmaduraArmas a = (ArmaduraArmas) item;
            a.equiparVisualmente();
            refrescarInventario(id);
        }
    }

    private void enviarSeleccionASubasta() {
        String id = obtenerIdSeleccionado(tablaInventario);
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un ítem para subastar.");
            return;
        }
        if (subastaActiva != null && subastaActiva.estaActiva()) {
            JOptionPane.showMessageDialog(this, "Ya hay una subasta activa. Ciérrala antes de iniciar otra.");
            return;
        }
        mostrarVista(VISTA_SUBASTAS);
        for (int i = 0; i < cmbSubastaItem.getItemCount(); i++) {
            ItemCombo ic = cmbSubastaItem.getItemAt(i);
            if (ic.item.getIdObjeto().equalsIgnoreCase(id)) {
                cmbSubastaItem.setSelectedIndex(i);
                break;
            }
        }
    }

    // ==================== VISTA 3: CATÁLOGO GLOBAL ====================
    private JPanel crearVistaCatalogo() {
        JPanel panel = TemaFantasia.fondo(new BorderLayout(8, 8), null);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel superior = new JPanel(new BorderLayout(8, 4));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filtros.add(new JLabel("Buscar:"));
        txtCatBuscar = new JTextField(14);
        cmbCatTipo = new JComboBox<>(new String[]{"Todos", "Mascota", "Montura", "Equipo"});
        JButton btnFiltrar = TemaFantasia.boton("Filtrar");
        lblCatContador = new JLabel("0 ítems");

        btnFiltrar.addActionListener(e -> refrescarCatalogo());
        txtCatBuscar.addActionListener(e -> refrescarCatalogo());
        cmbCatTipo.addActionListener(e -> refrescarCatalogo());

        filtros.add(txtCatBuscar);
        filtros.add(cmbCatTipo);
        filtros.add(btnFiltrar);
        filtros.add(lblCatContador);

        JPanel agregarId = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        agregarId.add(new JLabel("Agregar ID:"));
        txtCatIdAgregar = new JTextField(9);
        JButton btnAgregarId = TemaFantasia.boton("Agregar");
        btnAgregarId.addActionListener(e -> agregarDesdeCatalogo(txtCatIdAgregar.getText().trim()));
        agregarId.add(txtCatIdAgregar);
        agregarId.add(btnAgregarId);

        superior.add(filtros, BorderLayout.WEST);
        superior.add(agregarId, BorderLayout.EAST);

        modeloCatalogo = crearModeloTabla();
        tablaCatalogo = new JTable(modeloCatalogo);
        tablaCatalogo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCatalogo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalleCatalogo();
            }
        });

        JPanel panelDetalle = crearPanelLateralDetalle(
                imgCatItem = new PanelImagen(190, 155, "[ Sin selección ]"),
                txtCatDetalle = crearAreaDetalle()
        );

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnAgregarSel = TemaFantasia.boton("Agregar seleccionado a mi inventario");
        JButton btnRefrescar = TemaFantasia.boton("Actualizar catálogo");

        btnAgregarSel.addActionListener(e -> {
            String id = obtenerIdSeleccionado(tablaCatalogo);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Selecciona un ítem del catálogo.");
                return;
            }
            agregarDesdeCatalogo(id);
        });
        btnRefrescar.addActionListener(e -> refrescarCatalogo());

        acciones.add(btnAgregarSel);
        acciones.add(btnRefrescar);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaCatalogo), BorderLayout.CENTER);
        panel.add(panelDetalle, BorderLayout.EAST);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarCatalogo() {
        String texto = txtCatBuscar.getText().trim();
        String tipo = (String) cmbCatTipo.getSelectedItem();
        cargarFilasInventario(modeloCatalogo, catalogoGlobal, texto, tipo == null ? "Todos" : tipo);
        lblCatContador.setText(modeloCatalogo.getRowCount() + " de " + catalogoGlobal.getCantidadItems() + " ítems");
        actualizarDetalleCatalogo();
    }

    private void actualizarDetalleCatalogo() {
        String id = obtenerIdSeleccionado(tablaCatalogo);
        if (id == null) {
            imgCatItem.mostrarPlaceholder("[ Sin selección ]");
            txtCatDetalle.setText("Selecciona un ítem del catálogo.");
            return;
        }
        Coleccionables item = catalogoGlobal.obtenerItem(id);
        if (item == null) {
            return;
        }
        imgCatItem.mostrarImagenPorId(item.getIdObjeto());
        txtCatDetalle.setText(formatearDetalle(item));
    }

    private void agregarDesdeCatalogo(String id) {
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa un ID (ej. ARM-002, PET-1646).");
            return;
        }
        Coleccionables encontrado = catalogoGlobal.obtenerItem(id);
        if (encontrado == null) {
            JOptionPane.showMessageDialog(this, "No existe ese ID en el catálogo.");
        } else if (jugadorActual.getInventarioPersonal().obtenerItem(id) != null) {
            JOptionPane.showMessageDialog(this, "Ese ítem ya está en tu inventario.");
        } else {
            jugadorActual.getInventarioPersonal().agregarItem(encontrado);
            txtCatIdAgregar.setText("");
            JOptionPane.showMessageDialog(this, "Agregado a tu inventario: " + encontrado.getNombre());
            persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
        }
    }

    // ==================== VISTA 4: CASA DE SUBASTAS ====================
    private JPanel crearVistaSubastas() {
        JPanel panel = TemaFantasia.fondo(new BorderLayout(8, 8), null);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel config = new JPanel(new GridBagLayout());
        config.setBorder(TemaFantasia.marco("Configurar Subasta"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        cmbSubastaItem = new JComboBox<>();
        cmbSubastaItem.setPreferredSize(new Dimension(280, 26));
        cmbSubastaItem.addActionListener(e -> actualizarPreviaSubasta());

        lblSubastaBase = new JLabel("Precio base: -");
        lblSubastaValor = new JLabel("Valor estimado: -");
        txtSubastaPrecioInicial = new JTextField(10);
        spnSubastaTiempo = new JSpinner(new SpinnerNumberModel(60, 5, 600, 5));

        btnAbrirSubasta = TemaFantasia.boton("Abrir subasta");
        btnBotOfertar = TemaFantasia.boton("Oferta de BotComerciante");
        btnCerrarSubasta = TemaFantasia.boton("Cerrar subasta");
        btnBotOfertar.setEnabled(false);
        btnCerrarSubasta.setEnabled(false);

        btnAbrirSubasta.addActionListener(e -> abrirSubasta());
        btnBotOfertar.addActionListener(e -> ejecutarOfertaBot());
        btnCerrarSubasta.addActionListener(e -> cerrarSubastaManual());

        gbc.gridx = 0; gbc.gridy = 0;
        config.add(new JLabel("Ítem:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        config.add(cmbSubastaItem, gbc);

        gbc.gridwidth = 2; gbc.gridy = 1; gbc.gridx = 0;
        config.add(lblSubastaBase, gbc);
        gbc.gridx = 2;
        config.add(lblSubastaValor, gbc);

        gbc.gridwidth = 1; gbc.gridy = 2; gbc.gridx = 0;
        config.add(new JLabel("Precio inicial:"), gbc);
        gbc.gridx = 1;
        config.add(txtSubastaPrecioInicial, gbc);
        gbc.gridx = 2;
        config.add(new JLabel("Tiempo (seg):"), gbc);
        gbc.gridx = 3;
        config.add(spnSubastaTiempo, gbc);

        JPanel botonesSub = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botonesSub.add(btnAbrirSubasta);
        botonesSub.add(btnBotOfertar);
        botonesSub.add(btnCerrarSubasta);
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 4;
        config.add(botonesSub, gbc);

        JPanel centro = new JPanel(new BorderLayout(10, 8));
        JPanel panelImg = new JPanel(new BorderLayout());
        panelImg.setBorder(TemaFantasia.marco("Vista previa"));
        imgSubasta = new PanelImagen(200, 180, "[ Sin ítem ]");
        panelImg.add(imgSubasta, BorderLayout.NORTH);

        JPanel panelEstado = new JPanel(new BorderLayout(6, 6));
        panelEstado.setBorder(TemaFantasia.marco("Estado de la Subasta"));

        JPanel etiquetasEstado = new JPanel(new GridLayout(5, 1, 2, 7));
        lblSubEstado = new JLabel("Estado: Sin subasta activa");
        lblSubPujaActual = new JLabel("Puja actual: 0.00 oro");
        lblSubPujaActual.setFont(new Font("Serif", Font.BOLD, 20));
        lblSubPujaActual.setForeground(TemaFantasia.ORO);
        lblSubMejorPostor = new JLabel("Mejor postor: Ninguno");
        lblSubTiempo = new JLabel("Tiempo restante: 0 s");
        lblSubTiempo.setFont(new Font("Serif", Font.BOLD, 20));
        lblSubTiempo.setForeground(TemaFantasia.ORO);
        lblSubSaldos = new JLabel("Saldos -> Jugador: 0.00 | Bot: 0.00");
        etiquetasEstado.add(lblSubEstado);
        etiquetasEstado.add(lblSubPujaActual);
        etiquetasEstado.add(lblSubMejorPostor);
        etiquetasEstado.add(lblSubTiempo);
        etiquetasEstado.add(lblSubSaldos);

        txtSubLog = new JTextArea();
        txtSubLog.setEditable(false);
        txtSubLog.setLineWrap(true);
        txtSubLog.setWrapStyleWord(true);
        txtSubLog.setFont(new Font("Monospaced", Font.PLAIN, 12));

        panelEstado.add(etiquetasEstado, BorderLayout.NORTH);
        panelEstado.add(new JScrollPane(txtSubLog), BorderLayout.CENTER);

        centro.add(panelImg, BorderLayout.WEST);
        centro.add(panelEstado, BorderLayout.CENTER);

        panel.add(config, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private void refrescarVistaSubastas() {
        actualizarEtiquetaSaldos();
        if (subastaActiva != null && subastaActiva.estaActiva()) {
            return;
        }
        recargarComboSubasta();
    }

    private void recargarComboSubasta() {
        cmbSubastaItem.removeAllItems();
        if (jugadorActual != null) {
            for (Coleccionables item : jugadorActual.getInventarioPersonal().getListaObjetos()) {
                cmbSubastaItem.addItem(new ItemCombo(item));
            }
        }
        boolean hayItems = cmbSubastaItem.getItemCount() > 0;
        btnAbrirSubasta.setEnabled(hayItems);
        actualizarPreviaSubasta();
    }

    private void actualizarPreviaSubasta() {
        ItemCombo sel = (ItemCombo) cmbSubastaItem.getSelectedItem();
        if (sel == null) {
            lblSubastaBase.setText("Precio base: -");
            lblSubastaValor.setText("Valor estimado: -");
            imgSubasta.mostrarPlaceholder("[ Sin ítem ]");
            return;
        }
        lblSubastaBase.setText(String.format(Locale.US, "Precio base: %.2f oro", sel.item.getPrecioBase()));
        lblSubastaValor.setText(String.format(Locale.US, "Valor estimado: %.2f oro", sel.item.calcularValorMercado()));
        imgSubasta.mostrarImagenPorId(sel.item.getIdObjeto());
    }

    private void abrirSubasta() {
        ItemCombo sel = (ItemCombo) cmbSubastaItem.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "No tienes ítems disponibles para subastar.");
            return;
        }
        String raw = txtSubastaPrecioInicial.getText().trim().replace(',', '.');
        double precioInicial;
        try {
            precioInicial = Double.parseDouble(raw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa un precio inicial numérico válido.");
            return;
        }
        if (!Double.isFinite(precioInicial) || precioInicial <= 0) {
            JOptionPane.showMessageDialog(this, "El precio inicial debe ser mayor que 0.");
            return;
        }

        int segundos = (Integer) spnSubastaTiempo.getValue();
        subastaActiva = new CasaSubastas(sel.item, jugadorActual, precioInicial, segundos);

        cmbSubastaItem.setEnabled(false);
        txtSubastaPrecioInicial.setEnabled(false);
        spnSubastaTiempo.setEnabled(false);
        btnAbrirSubasta.setEnabled(false);
        btnBotOfertar.setEnabled(true);
        btnCerrarSubasta.setEnabled(true);

        lblSubEstado.setText("Estado: Subasta activa (" + sel.item.getNombre() + ")");
        lblSubPujaActual.setText("Puja actual: 0.00 oro");
        lblSubMejorPostor.setText("Mejor postor: Ninguno");
        lblSubTiempo.setText("Tiempo restante: " + segundos + " s");
        lblSubTiempo.setForeground(segundos <= 10 ? TemaFantasia.ERROR : TemaFantasia.ORO);
        actualizarEtiquetaSaldos();

        rondaSubasta++;
        bot.actualizarInventarioParaSubasta(catalogoGlobal, sel.item.getIdObjeto(), rondaSubasta);
        agregarLogSubasta(String.format(Locale.US,
                "Subasta abierta: [%s] %s | Precio inicial: %.2f oro | Duración: %d s.",
                sel.item.getIdObjeto(), sel.item.getNombre(), precioInicial, segundos));
        timerSubasta.start();
    }

    private void ejecutarOfertaBot() {
        if (subastaActiva == null || !subastaActiva.estaActiva()) {
            return;
        }
        Coleccionables item = subastaActiva.getItemSubastado();
        double ofertaMaximaBot = Math.max(subastaActiva.getPrecioInicial(), item.calcularValorMercado()) * 1.15;
        boolean aceptada = bot.ofertarPorItem(subastaActiva, ofertaMaximaBot);

        if (aceptada) {
            lblSubPujaActual.setText(String.format(Locale.US, "Puja actual: %.2f oro", subastaActiva.getPujaActual()));
            lblSubMejorPostor.setText("Mejor postor: BotComerciante");
            agregarLogSubasta(String.format(Locale.US,
                    "BotComerciante ofertó %.2f oro y lidera la subasta.", subastaActiva.getPujaActual()));
        } else {
            agregarLogSubasta("BotComerciante no realizó oferta (sin fondos suficientes o puja no válida).");
        }
    }

    private void tickSubasta() {
        if (subastaActiva == null || !subastaActiva.estaActiva()) {
            detenerTimerSubasta();
            return;
        }
        try {
            subastaActiva.reducirTiempo(1);
            lblSubTiempo.setText("Tiempo restante: " + subastaActiva.getTiempoRestante() + " s");
            lblSubTiempo.setForeground(subastaActiva.getTiempoRestante() <= 10 ? TemaFantasia.ERROR : TemaFantasia.ORO);
            if (!subastaActiva.estaActiva()) {
                detenerTimerSubasta();
                finalizarVisualSubasta();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            detenerTimerSubasta();
            manejarErrorCierreSubasta(ex);
        }
    }

    private void cerrarSubastaManual() {
        if (subastaActiva == null) {
            return;
        }
        detenerTimerSubasta();
        try {
            subastaActiva.cerrarSubasta();
            finalizarVisualSubasta();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            manejarErrorCierreSubasta(ex);
        }
    }

    private void finalizarVisualSubasta() {
        if (subastaActiva.getMejorPostor() != null) {
            lblSubEstado.setText("Estado: Cerrada con venta");
            agregarLogSubasta(String.format(Locale.US,
                    "VENTA: %s vendido por %.2f oro.",
                    subastaActiva.getItemSubastado().getNombre(), subastaActiva.getPujaActual()));
            String comprador = (subastaActiva.getMejorPostor() instanceof Coleccionista c)
                    ? c.getUsuario()
                    : "BotComerciante";
            persistencia.registrarSubasta(
                    subastaActiva.getItemSubastado().getIdObjeto(),
                    jugadorActual.getUsuario(),
                    comprador,
                    subastaActiva.getPujaActual()
            );
            persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
            persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
        } else {
            lblSubEstado.setText("Estado: Cerrada sin ofertas");
            agregarLogSubasta("Subasta cerrada sin ofertas. El ítem sigue en tu inventario.");
        }
        liberarControlesSubasta();
        actualizarEtiquetaSaldos();
        recargarComboSubasta();
    }

    private void manejarErrorCierreSubasta(RuntimeException ex) {
        lblSubEstado.setText("Estado: Error al cerrar");
        agregarLogSubasta("Error al procesar el intercambio: " + ex.getMessage());
        JOptionPane.showMessageDialog(this, "Error al procesar el intercambio:\n" + ex.getMessage());
        liberarControlesSubasta();
        actualizarEtiquetaSaldos();
        recargarComboSubasta();
    }

    private void liberarControlesSubasta() {
        cmbSubastaItem.setEnabled(true);
        txtSubastaPrecioInicial.setEnabled(true);
        spnSubastaTiempo.setEnabled(true);
        btnBotOfertar.setEnabled(false);
        btnCerrarSubasta.setEnabled(false);
        btnAbrirSubasta.setEnabled(cmbSubastaItem.getItemCount() > 0);
    }

    private void actualizarEtiquetaSaldos() {
        double oroJugador = (jugadorActual == null) ? 0.0 : jugadorActual.getOroDisponible();
        lblSubSaldos.setText(String.format(Locale.US,
                "Saldos -> %s: %.2f oro | BotComerciante: %.2f oro",
                jugadorActual == null ? "-" : jugadorActual.getUsuario(),
                oroJugador,
                bot.getOroDisponible()));
    }

    private void agregarLogSubasta(String linea) {
        txtSubLog.append(linea + "\n");
        txtSubLog.setCaretPosition(txtSubLog.getDocument().getLength());
    }

    private void detenerTimerSubasta() {
        if (timerSubasta != null && timerSubasta.isRunning()) {
            timerSubasta.stop();
        }
    }

    // ==================== VISTA 5: BOT Y ECONOMÍA ====================
    private JPanel crearVistaBotEconomia() {
        JPanel panel = TemaFantasia.fondo(new BorderLayout(8, 8), null);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel gridSuperior = new JPanel(new GridLayout(2, 2, 10, 6));
        lblBotOro = new JLabel("Oro del Bot: 0.00 oro");
        lblBotCantidad = new JLabel("Ítems en inventario del Bot: 0");
        lblInflacionActual = new JLabel("Inflación calculada: 0.00%");
        JButton btnActualizarPrecios = TemaFantasia.boton("Aplicar inflación (bot.generarOferta())");
        btnActualizarPrecios.addActionListener(e -> aplicarInflacionMercado());

        gridSuperior.add(lblBotOro);
        gridSuperior.add(lblBotCantidad);
        gridSuperior.add(lblInflacionActual);
        gridSuperior.add(btnActualizarPrecios);

        lblBotAuditoria = new JLabel("Última rotación: Sin actualizaciones aún.");
        lblBotAuditoria.setForeground(TemaFantasia.SUAVE);
        lblBotAuditoria.setFont(new Font("Monospaced", Font.PLAIN, 11));

        JPanel superior = new JPanel(new BorderLayout(6, 6));
        superior.setBorder(TemaFantasia.marco("Estado del Bot y del Mercado"));
        superior.add(gridSuperior, BorderLayout.CENTER);
        superior.add(lblBotAuditoria, BorderLayout.SOUTH);

        modeloBot = crearModeloTabla();
        tablaBot = new JTable(modeloBot);
        tablaBot.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaBot.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalleBot();
            }
        });

        JPanel panelDetalle = crearPanelLateralDetalle(
                imgBotItem = new PanelImagen(190, 155, "[ Sin selección ]"),
                txtBotDetalle = crearAreaDetalle()
        );

        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnRefrescar = TemaFantasia.boton("Actualizar");
        btnRefrescar.addActionListener(e -> refrescarVistaBot());
        inferior.add(btnRefrescar);

        JButton btnTradeBot = TemaFantasia.boton("Trade con bot");
        btnTradeBot.addActionListener(e -> intercambiarConBot());
        inferior.add(btnTradeBot);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaBot), BorderLayout.CENTER);
        panel.add(panelDetalle, BorderLayout.EAST);
        panel.add(inferior, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== VISTA 6: TRADES  ====================
    private JPanel crearVistaTrades() {
        JPanel panel = TemaFantasia.fondo(new BorderLayout(10, 10), "imagenes/fondo-inicio.jpg");
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel titulo = new JLabel("MESA DE INTERCAMBIO CON BOTCOMERCIANTE", SwingConstants.CENTER);
        titulo.setFont(TemaFantasia.TITULO);
        titulo.setForeground(TemaFantasia.ORO);

        // Lado izquierdo: Jugador
        JPanel colJugador = new JPanel(new BorderLayout(6, 6));
        colJugador.setBorder(TemaFantasia.marco("Tu Oferta"));
        lblTradeRetratoJugador = crearRetratoActor("retrato-jugador", "JUGADOR");
        cmbTradeItemJugador = new JComboBox<>();
        cmbTradeItemJugador.addActionListener(e -> actualizarPreviaTrade());
        imgTradeJugador = new PanelImagen(190, 145, "[ Sin ítem ]");
        lblTradeResumenJugador = new JLabel("Valor: 0.00 oro", SwingConstants.CENTER);
        lblTradeResumenJugador.setForeground(TemaFantasia.ORO);

        JPanel topJugador = new JPanel(new BorderLayout(4, 4));
        topJugador.add(lblTradeRetratoJugador, BorderLayout.NORTH);
        topJugador.add(cmbTradeItemJugador, BorderLayout.SOUTH);
        colJugador.add(topJugador, BorderLayout.NORTH);
        colJugador.add(imgTradeJugador, BorderLayout.CENTER);
        colJugador.add(lblTradeResumenJugador, BorderLayout.SOUTH);

        // Centro: Estado y acción
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBorder(TemaFantasia.marco("⇄"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTradeEstado = new JLabel("Selecciona ambos ítems", SwingConstants.CENTER);
        lblTradeEstado.setFont(new Font("Serif", Font.BOLD, 16));
        lblTradeEstado.setForeground(TemaFantasia.ORO);

        JButton btnConfirmarTrade = TemaFantasia.boton("Confirmar trade");
        btnConfirmarTrade.addActionListener(e -> ejecutarTradeVisual());

        gbc.gridy = 0;
        centro.add(lblTradeEstado, gbc);
        gbc.gridy = 1;
        centro.add(btnConfirmarTrade, gbc);

        // Lado derecho: BotComerciante
        JPanel colBot = new JPanel(new BorderLayout(6, 6));
        colBot.setBorder(TemaFantasia.marco("Oferta del Bot"));
        lblTradeRetratoBot = crearRetratoActor("bot-comerciante", "BOT");
        cmbTradeItemBot = new JComboBox<>();
        cmbTradeItemBot.addActionListener(e -> actualizarPreviaTrade());
        imgTradeBot = new PanelImagen(190, 145, "[ Sin ítem ]");
        lblTradeResumenBot = new JLabel("Valor: 0.00 oro", SwingConstants.CENTER);
        lblTradeResumenBot.setForeground(TemaFantasia.ORO);

        JPanel topBot = new JPanel(new BorderLayout(4, 4));
        topBot.add(lblTradeRetratoBot, BorderLayout.NORTH);
        topBot.add(cmbTradeItemBot, BorderLayout.SOUTH);
        colBot.add(topBot, BorderLayout.NORTH);
        colBot.add(imgTradeBot, BorderLayout.CENTER);
        colBot.add(lblTradeResumenBot, BorderLayout.SOUTH);

        JPanel mesa = new JPanel(new GridLayout(1, 3, 12, 0));
        mesa.add(colJugador);
        mesa.add(centro);
        mesa.add(colBot);

        txtTradeLog = new JTextArea(5, 40);
        txtTradeLog.setEditable(false);
        txtTradeLog.setFont(new Font("Monospaced", Font.PLAIN, 12));

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(mesa, BorderLayout.CENTER);
        panel.add(new JScrollPane(txtTradeLog), BorderLayout.SOUTH);
        return panel;
    }

    private JLabel crearRetratoActor(String nombreBase, String etiquetaFallback) {
        JLabel lbl = new JLabel(etiquetaFallback, SwingConstants.CENTER);
        lbl.setPreferredSize(new Dimension(190, 76));
        lbl.setForeground(TemaFantasia.ORO);

        String[] carpetas = {"images", "imagenes"};
        String[] extensiones = {".gif", ".png", ".jpg", ".jpeg"};
        for (String carpeta : carpetas) {
            for (String ext : extensiones) {
                ImageIcon icon = cargarIconoRetrato(carpeta + "/" + nombreBase + ext, ext.equals(".gif"), 190, 76);
                if (icon != null) {
                    lbl.setText(null);
                    lbl.setIcon(icon);
                    return lbl;
                }
            }
        }
        return lbl;
    }

    private ImageIcon cargarIconoRetrato(String ruta, boolean esGif, int maxW, int maxH) {
        URL recurso = InterfazPrincipal.class.getResource("/" + ruta);
        ImageIcon base = null;
        if (recurso != null) {
            base = new ImageIcon(recurso);
        } else {
            File f = new File(ruta);
            if (f.isFile()) {
                base = new ImageIcon(f.getAbsolutePath());
            }
        }
        if (base == null || base.getIconWidth() <= 0 || base.getIconHeight() <= 0) {
            return null;
        }
        if (esGif) {
            return base;
        }
        double escala = Math.min((double) maxW / base.getIconWidth(), (double) maxH / base.getIconHeight());
        int w = Math.max(1, (int) Math.round(base.getIconWidth() * escala));
        int h = Math.max(1, (int) Math.round(base.getIconHeight() * escala));
        return new ImageIcon(base.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    private void refrescarVistaTrades(boolean generarSiVacio) {
        if (jugadorActual == null) {
            return;
        }
        if (generarSiVacio && bot.getInventarioPersonal().getCantidadItems() < BotComerciante.TAMANO_MINIMO_INVENTARIO) {
            rondaTrade++;
            bot.actualizarInventarioParaSubasta(catalogoGlobal, "TRADE-INIT", rondaTrade);
        }

        cmbTradeItemJugador.removeAllItems();
        for (Coleccionables item : jugadorActual.getInventarioPersonal().getListaObjetos()) {
            cmbTradeItemJugador.addItem(new ItemCombo(item));
        }

        cmbTradeItemBot.removeAllItems();
        for (Coleccionables item : bot.getInventarioPersonal().getListaObjetos()) {
            cmbTradeItemBot.addItem(new ItemCombo(item));
        }
        actualizarPreviaTrade();
    }

    private void actualizarPreviaTrade() {
        ItemCombo selJ = (ItemCombo) cmbTradeItemJugador.getSelectedItem();
        ItemCombo selB = (ItemCombo) cmbTradeItemBot.getSelectedItem();

        if (selJ != null) {
            imgTradeJugador.mostrarImagenPorId(selJ.item.getIdObjeto());
            lblTradeResumenJugador.setText(String.format(Locale.US, "%s | %.2f oro", selJ.item.getRareza(), selJ.item.calcularValorMercado()));
        } else {
            imgTradeJugador.mostrarPlaceholder("[ Sin ítem ]");
            lblTradeResumenJugador.setText("Sin ítems");
        }

        if (selB != null) {
            imgTradeBot.mostrarImagenPorId(selB.item.getIdObjeto());
            lblTradeResumenBot.setText(String.format(Locale.US, "%s | %.2f oro", selB.item.getRareza(), selB.item.calcularValorMercado()));
        } else {
            imgTradeBot.mostrarPlaceholder("[ Sin ítem ]");
            lblTradeResumenBot.setText("Sin ítems");
        }

        if (selJ != null && selB != null) {
            if (selJ.item.getIdObjeto().equalsIgnoreCase(selB.item.getIdObjeto())) {
                lblTradeEstado.setText("✕ Mismo ítem");
                lblTradeEstado.setForeground(TemaFantasia.ERROR);
            } else if (jugadorActual.getInventarioPersonal().obtenerItem(selB.item.getIdObjeto()) != null) {
                lblTradeEstado.setText("✕ Ya posees ese ítem");
                lblTradeEstado.setForeground(TemaFantasia.ERROR);
            } else if (bot.getInventarioPersonal().obtenerItem(selJ.item.getIdObjeto()) != null) {
                lblTradeEstado.setText("✕ El bot ya tiene tu ítem");
                lblTradeEstado.setForeground(TemaFantasia.ERROR);
            } else if (bot.aceptarIntercambio(selJ.item, selB.item)) {
                lblTradeEstado.setText("✓ Aceptable (≥ 85%)");
                lblTradeEstado.setForeground(TemaFantasia.EXITO);
            } else {
                lblTradeEstado.setText("✕ Valor insuficiente (< 85%)");
                lblTradeEstado.setForeground(TemaFantasia.ERROR);
            }
        } else {
            lblTradeEstado.setText("Falta selección");
            lblTradeEstado.setForeground(TemaFantasia.SUAVE);
        }
    }

    private void ejecutarTradeVisual() {
        ItemCombo selJ = (ItemCombo) cmbTradeItemJugador.getSelectedItem();
        ItemCombo selB = (ItemCombo) cmbTradeItemBot.getSelectedItem();
        if (jugadorActual == null || selJ == null || selB == null) {
            return;
        }
        Coleccionables itemJugador = selJ.item;
        Coleccionables itemBot = selB.item;

        try {
            bot.realizarTrueque(jugadorActual, itemJugador, itemBot);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            agregarLogTrade("Trade rechazado: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }

        if (bot.getInventarioPersonal().getCantidadItems() < BotComerciante.TAMANO_MINIMO_INVENTARIO) {
            rondaTrade++;
            bot.actualizarInventarioParaSubasta(catalogoGlobal, "TRADE-SWAP", rondaTrade);
        }

        persistencia.registrarSubasta(
                itemBot.getIdObjeto() + "<->" + itemJugador.getIdObjeto(),
                "BotComerciante",
                jugadorActual.getUsuario(),
                0.0
        );
        persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
        persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());

        agregarLogTrade("TRADE OK: recibiste [" + itemBot.getIdObjeto() + "] a cambio de [" + itemJugador.getIdObjeto() + "].");
        refrescarVistaTrades(false);
    }

    private void agregarLogTrade(String linea) {
        txtTradeLog.append(linea + "\n");
        txtTradeLog.setCaretPosition(txtTradeLog.getDocument().getLength());
    }

    private void intercambiarConBot() {
        if (jugadorActual == null) {
            return;
        }
        String idBot = obtenerIdSeleccionado(tablaBot);
        if (idBot == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un ítem del bot para intercambiar.");
            return;
        }
        Coleccionables itemBot = bot.getInventarioPersonal().obtenerItem(idBot);
        if (itemBot == null) {
            return;
        }

        java.util.List<ItemCombo> opciones = new java.util.ArrayList<>();
        for (Coleccionables item : jugadorActual.getInventarioPersonal().getListaObjetos()) {
            if (!item.getIdObjeto().equalsIgnoreCase(idBot)) {
                opciones.add(new ItemCombo(item));
            }
        }
        if (opciones.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tienes ítems disponibles para ofrecer en trueque.");
            return;
        }

        ItemCombo elegido = (ItemCombo) JOptionPane.showInputDialog(
                this,
                "Elige el ítem de tu inventario para ofrecer a cambio de " + itemBot.getNombre() + ":",
                "Trueque con BotComerciante",
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones.toArray(),
                opciones.get(0)
        );
        if (elegido == null) {
            return;
        }

        Coleccionables itemJugador = elegido.item;
        try {
            bot.realizarTrueque(jugadorActual, itemJugador, itemBot);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }

        // Garantizar mínimo de 5 ítems en el bot si el trueque lo dejó corto
        if (bot.getInventarioPersonal().getCantidadItems() < BotComerciante.TAMANO_MINIMO_INVENTARIO) {
            rondaSubasta++;
            bot.actualizarInventarioParaSubasta(catalogoGlobal, "TRUEQUE-" + idBot, rondaSubasta);
        }

        persistencia.registrarSubasta(
                itemBot.getIdObjeto() + "<->" + itemJugador.getIdObjeto(),
                "BotComerciante",
                jugadorActual.getUsuario(),
                0.0
        );
        persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
        persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());

        refrescarVistaBot();
        JOptionPane.showMessageDialog(
                this,
                "Trueque completado: recibiste " + itemBot.getNombre() + " a cambio de " + itemJugador.getNombre() + "."
        );
    }

    private void refrescarVistaBot() {
        cargarFilasInventario(modeloBot, bot.getInventarioPersonal(), "", "Todos");
        lblBotOro.setText(String.format(Locale.US, "Oro del Bot: %.2f oro", bot.getOroDisponible()));
        lblBotCantidad.setText("Ítems en inventario del Bot: " + bot.getInventarioPersonal().getCantidadItems());
        lblBotAuditoria.setText("Última rotación: " + bot.getUltimaAuditoriaActualizacion());
        lblInflacionActual.setText(String.format(Locale.US,
                "Inflación calculada: %.2f%%", motorEconomia.calcularInflacion() * 100.0));
        actualizarDetalleBot();
    }

    private void actualizarDetalleBot() {
        String id = obtenerIdSeleccionado(tablaBot);
        if (id == null) {
            imgBotItem.mostrarPlaceholder("[ Sin selección ]");
            txtBotDetalle.setText("Ítems comprados por el BotComerciante.");
            return;
        }
        Coleccionables item = bot.getInventarioPersonal().obtenerItem(id);
        if (item == null) {
            return;
        }
        imgBotItem.mostrarImagenPorId(item.getIdObjeto());
        txtBotDetalle.setText(formatearDetalle(item));
    }

    private void aplicarInflacionMercado() {
        double tasa = motorEconomia.calcularInflacion() * 100.0;
        int resp = JOptionPane.showConfirmDialog(
                this,
                String.format(Locale.US,
                        "Esto multiplicará todos los precios base del catálogo según la tasa actual (%.2f%%).\n¿Deseas continuar?",
                        tasa),
                "Actualizar precios",
                JOptionPane.YES_NO_OPTION
        );
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        bot.generarOferta();
        refrescarVistaBot();
        JOptionPane.showMessageDialog(this, "Precios base actualizados mediante MotorEconomía.");
    }

    // ==================== UTILIDADES COMPARTIDAS ====================
    private DefaultTableModel crearModeloTabla() {
        String[] columnas = {"ID", "Nombre", "Tipo", "Rareza", "Precio Base", "Valor Mercado", "Detalle"};
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel crearPanelLateralDetalle(PanelImagen panelImg, JTextArea areaTexto) {
        JPanel lateral = new JPanel(new BorderLayout(4, 6));
        lateral.setBorder(TemaFantasia.marco("Detalle / Imagen"));
        lateral.setPreferredSize(new Dimension(250, 0));
        lateral.add(panelImg, BorderLayout.NORTH);
        lateral.add(new JScrollPane(areaTexto), BorderLayout.CENTER);
        return lateral;
    }

    private JTextArea crearAreaDetalle() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return area;
    }

    private void cargarFilasInventario(
            DefaultTableModel modelo, Inventario inv, String filtroTexto, String filtroTipo
    ) {
        modelo.setRowCount(0);
        String q = (filtroTexto == null) ? "" : filtroTexto.toLowerCase(Locale.ROOT);
        ArrayList<Coleccionables> lista = inv.getListaObjetos();

        for (Coleccionables item : lista) {
            String tipo;
            String detalle;
            if (item instanceof Mascotas) {
                Mascotas m = (Mascotas) item;
                tipo = "Mascota";
                detalle = "Nv. " + m.getNivelActual() + " | " + m.getFamiliaAtaque();
            } else if (item instanceof Monturas) {
                Monturas mt = (Monturas) item;
                tipo = "Montura";
                detalle = "Vel. " + mt.getVelocidad() + (mt.isTCG() ? " | TCG" : "");
            } else if (item instanceof ArmaduraArmas) {
                ArmaduraArmas a = (ArmaduraArmas) item;
                tipo = "Equipo";
                detalle = a.getTipoArmadura() + (a.isEquipada() ? " (Equipada)" : "");
            } else {
                tipo = "Otro";
                detalle = "";
            }

            if (!"Todos".equals(filtroTipo) && !filtroTipo.equals(tipo)) {
                continue;
            }
            if (!q.isEmpty()) {
                boolean coincide = item.getIdObjeto().toLowerCase(Locale.ROOT).contains(q)
                        || item.getNombre().toLowerCase(Locale.ROOT).contains(q);
                if (!coincide) {
                    continue;
                }
            }

            modelo.addRow(new Object[]{
                    item.getIdObjeto(),
                    item.getNombre(),
                    tipo,
                    item.getRareza(),
                    String.format(Locale.US, "%.2f", item.getPrecioBase()),
                    String.format(Locale.US, "%.2f", item.calcularValorMercado()),
                    detalle
            });
        }
    }

    private String obtenerIdSeleccionado(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return String.valueOf(tabla.getValueAt(fila, 0));
    }

    private void seleccionarFilaPorId(JTable tabla, String id) {
        for (int i = 0; i < tabla.getRowCount(); i++) {
            if (id.equalsIgnoreCase(String.valueOf(tabla.getValueAt(i, 0)))) {
                tabla.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private String formatearDetalle(Coleccionables item) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(item.getIdObjeto()).append("\n");
        sb.append("Nombre: ").append(item.getNombre()).append("\n");
        sb.append("Rareza: ").append(item.getRareza()).append("\n");
        sb.append(String.format(Locale.US, "Precio base: %.2f oro\n", item.getPrecioBase()));
        sb.append(String.format(Locale.US, "Valor mercado: %.2f oro\n", item.calcularValorMercado()));
        sb.append(String.format(Locale.US, "Tasa drop: %.2f%%\n", item.getTasaDrop()));
        sb.append("Descatalogado: ").append(item.isDescatalogado() ? "Sí" : "No").append("\n");

        if (item instanceof Mascotas) {
            Mascotas m = (Mascotas) item;
            sb.append("Nivel actual: ").append(m.getNivelActual()).append("\n");
            sb.append("Familia: ").append(m.getFamiliaAtaque()).append("\n");
        } else if (item instanceof Monturas) {
            Monturas mt = (Monturas) item;
            sb.append("Velocidad: ").append(mt.getVelocidad()).append("\n");
            sb.append("Es TCG: ").append(mt.isTCG() ? "Sí" : "No").append("\n");
        } else if (item instanceof ArmaduraArmas) {
            ArmaduraArmas a = (ArmaduraArmas) item;
            sb.append("Tipo: ").append(a.getTipoArmadura()).append("\n");
            sb.append("Equipada: ").append(a.isEquipada() ? "Sí" : "No").append("\n");
        }
        return sb.toString();
    }

    private static class ItemCombo {
        final Coleccionables item;

        ItemCombo(Coleccionables item) {
            this.item = item;
        }

        @Override
        public String toString() {
            return "[" + item.getIdObjeto() + "] " + item.getNombre();
        }
    }
}