public class CasaSubastas implements INegociable {

    private Coleccionables itemSubastado;
    private ActorMercado vendedor;
    private double precioInicial = 0.0;
    private double pujaActual = 0.0;
    private ActorMercado mejorPostor;
    private int tiempoRestante = 0;
    private boolean activa = false;

    public CasaSubastas(Coleccionables itemSubastado, ActorMercado vendedor, double precioInicial, int tiempoRestante) {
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
        if (!activa) {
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
        if (evaluarOferta(montoOferta)) {
            this.pujaActual = montoOferta;
            this.mejorPostor = postor;
            return true; // La GUI sabrá que debe actualizar el precio y el postor en pantalla
        }
        return false; // La GUI sabrá que la oferta fue rechazada
    }

    @Override
    public void procesarIntercambio() {
        if (mejorPostor != null) {
            // 1. El vendedor entrega el ítem y recibe el oro
            Coleccionables itemTransferido = vendedor.venderObjeto(itemSubastado.getIdObjeto());
            vendedor.actualizarOro(pujaActual, true);

            // 2. El mejor postor paga el oro y recibe el ítem en su inventario
            mejorPostor.comprarObjeto(itemTransferido, pujaActual);
            vendedor.removerItemColeccion(itemSubastado.getIdObjeto());
        }
        this.activa = false;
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