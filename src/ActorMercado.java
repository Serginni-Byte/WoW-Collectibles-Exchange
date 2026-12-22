public abstract class ActorMercado {
    private double oroDisponible = 0.0;
    private Inventario inventarioPersonal;

    public ActorMercado() {
        this.inventarioPersonal = new Inventario();
    }

    public double getOroDisponible() {
        return oroDisponible;
    }

    public void actualizarOro(Double cantidad, boolean esIngreso){
        if (cantidad == null || !Double.isFinite(cantidad) || cantidad < 0){
            throw new IllegalArgumentException("Cantidad inválida");
        }

        if (esIngreso){
            if(!Double.isFinite(this.oroDisponible + cantidad)){
                throw new IllegalArgumentException("Saldo inválido");
            }
            this.oroDisponible += cantidad;
        } else{
            if (this.oroDisponible >= cantidad){
                this.oroDisponible -= cantidad;
            } else {
                throw new IllegalArgumentException("Oro insuficiente");
            }
        }
    }
    public void comprarObjeto(Coleccionables item, double  precioFinal){

    }
    public Coleccionables venderObjeto(String idObjeto){
        return null;//aqui retorna un objeto Coleccionable
    }

    public double calcularValorTotalColeccion(){
        /*La clase Inventario ya calcula el valor total de la coleccion
        Lo que hacemos aqui es simplemente llamar al metodo de la clase Inventario
        con el objeto tipo Inventario que hemos creado en la clase ActorMercado
        así actua como otra capa de seguridad donde el usuario utiliza este metodo
        y no el que está en Inventario*/
        return this.inventarioPersonal.calcularValorTotal();
    }

    public boolean ofertarPorItem(INegociable item, double ofertaMaxima){
        return false;//Valor false de prueba
    }

    public Inventario getInventarioPersonal() {
        return inventarioPersonal;
    }

    public void setInventarioPersonal(Inventario inventarioPersonal) {
        this.inventarioPersonal = inventarioPersonal;
    }
}
