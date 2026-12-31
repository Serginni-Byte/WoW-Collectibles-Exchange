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
        if(item == null){
            throw new IllegalArgumentException("El objeto no existe");
        }
        if (!Double.isFinite(precioFinal) || precioFinal <= 0){
            throw new IllegalArgumentException("Precio inválido");
        }
        if (oroDisponible < precioFinal){
            throw new IllegalArgumentException("Fondo insuficiente");
        }
        if (inventarioPersonal.obtenerItem(item.getIdObjeto()) != null){
            throw new IllegalArgumentException("El objeto ya está en el inventario");
        }

        actualizarOro(precioFinal, false);
        inventarioPersonal.agregarItem(item);
    }
    public Coleccionables venderObjeto(String idObjeto){
        //aquí retorna un objeto Coleccionable
        Coleccionables item = inventarioPersonal.obtenerItem(idObjeto);
        if (item != null){
            return inventarioPersonal.obtenerItem(idObjeto);
            //remover Item en Casa Subastas
        } else{
            System.out.println("El objeto no existe");
            return null;
        }
    }

    public double calcularValorTotalColeccion(){
        /*La clase Inventario ya calcula el valor total de la coleccion
        Lo que hacemos aqui es simplemente llamar al metodo de la clase Inventario
        con el objeto tipo Inventario que hemos creado en la clase ActorMercado
        así actua como otra capa de seguridad donde el usuario utiliza este metodo
        y no el que está en Inventario*/
        return this.inventarioPersonal.calcularValorTotal();
    }

    public Coleccionables removerItemColeccion(String id){
        return this.inventarioPersonal.removerItem(id);
    }

    public abstract boolean ofertarPorItem(INegociable item, double ofertaMaxima);

    public Inventario getInventarioPersonal() {
        return inventarioPersonal;
    }

    public void setInventarioPersonal(Inventario inventarioPersonal) {
        if (inventarioPersonal == null){
            throw new IllegalArgumentException("Inventario inválido");
        }
        this.inventarioPersonal = inventarioPersonal;
    }
}
