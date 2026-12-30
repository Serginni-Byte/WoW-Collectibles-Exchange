public class ContextoApp {
    public final GestorAutenticacion auth;
    public final GestorPersistencia persistencia;
    public final Inventario catalogoGlobal;
    public final MotorEconomía motorEconomia;
    public final BotComerciante bot;
    public Coleccionista jugador;

    public ContextoApp(
            GestorAutenticacion auth,
            GestorPersistencia persistencia,
            Inventario catalogoGlobal,
            MotorEconomía motorEconomia,
            BotComerciante bot,
            Coleccionista jugador
    ) {
        this.auth = auth;
        this.persistencia = persistencia;
        this.catalogoGlobal = catalogoGlobal;
        this.motorEconomia = motorEconomia;
        this.bot = bot;
        this.jugador = jugador;
    }
}

