public class CasaSubastas implements INegociable {

    private Coleccionables itemSubastado;
    private ActorMercado vendedor;
    private double precioInicial = 0.0;
    private double pujaActual = 0.0;
    private ActorMercado mejorPostor;
    private int tiempoRestante = 0;
    private boolean activa = false;

    public CasaSubastas(Coleccionables itemSubastado, ActorMercado vendedor, double precioInicial, int tiempoRestante) {

        if (itemSubastado == null || vendedor == null){
            throw new IllegalArgumentException("Objeto o vendedor inválido");
        }
        if (!Double.isFinite(precioInicial) || precioInicial <= 0){
            throw new IllegalArgumentException("Precio inicial inválido");
        }
        if (tiempoRestante <= 0){
            throw new IllegalArgumentException("Tiempo inválido");
        }
        if (vendedor.getInventarioPersonal().obtenerItem(itemSubastado.getIdObjeto()) != itemSubastado){
            throw new IllegalArgumentException("El vendedor no posee el objeto");
        }

        this.itemSubastado = itemSubastado;
        this.vendedor = vendedor;
        this.precioInicial = precioInicial;
        this.pujaActual = 0.0;
        this.mejorPostor = null;
        this.tiempoRestante = tiempoRestante;
        this.activa = true;
    }

    @Override
    public boolean evaluarOferta(double oferta) {
        if (!activa || !Double.isFinite(oferta) || oferta <= 0) {
            return false;
        }
        // Si nadie ha pujado, basta con igualar o superar el precio inicial.
        // Si ya hay un postor, la nueva oferta debe superar la puja actual.
        if (mejorPostor == null) {
            return oferta >= precioInicial;
        }
        return oferta > pujaActual;
    }

    public boolean recibirPuja(ActorMercado postor, double montoOferta) {
        if (postor == null || postor == this.vendedor) {
            return false;
        }
        if (!Double.isFinite(montoOferta) || postor.getOroDisponible() < montoOferta) {
            return false;
        }
        if (!evaluarOferta(montoOferta)) {
            return false;
        }
        if (postor.getInventarioPersonal().obtenerItem(itemSubastado.getIdObjeto()) != null){
            return false;
        }

        this.pujaActual = montoOferta;
        this.mejorPostor = postor;
        return true;
    }

    @Override
    public void procesarIntercambio() {
        if (!activa || mejorPostor == null || vendedor == null || itemSubastado == null) {
            activa = false;
            return;
        }

        Coleccionables itemTransferido = vendedor.removerItemColeccion(itemSubastado.getIdObjeto());
        if (itemTransferido == null) {
            activa = false;
            throw new IllegalStateException("El vendedor ya no posee el ítem subastado.");
        }

        vendedor.actualizarOro(pujaActual, true);
        try {
            mejorPostor.comprarObjeto(itemTransferido, pujaActual);
            activa = false;
        } catch (RuntimeException ex) {
            vendedor.actualizarOro(pujaActual, false);
            vendedor.getInventarioPersonal().agregarItem(itemTransferido);
            throw ex;
        }
    }

    public void cerrarSubasta() {
        if (activa) {
            procesarIntercambio();
        }
    }

    // Método útil para conectar con un Timer en la GUI
    public void reducirTiempo(int segundos) {
        this.tiempoRestante -= segundos;
        if (this.tiempoRestante <= 0) {
            this.tiempoRestante = 0;
            cerrarSubasta();
        }
    }

    // Getters necesarios para que la GUI pinte el estado de la subasta
    public double getPujaActual() {
        return this.pujaActual;
    }

    public double getPrecioInicial() {
        return this.precioInicial;
    }

    public Coleccionables getItemSubastado() {
        return this.itemSubastado;
    }

    public ActorMercado getVendedor() {
        return this.vendedor;
    }

    public ActorMercado getMejorPostor() {
        return this.mejorPostor;
    }

    public int getTiempoRestante() {
        return this.tiempoRestante;
    }

    public boolean estaActiva() {
        return this.activa;
    }
}