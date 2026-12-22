public class ArmaduraArmas extends Coleccionables{
    private String tipoArmadura;
    /*Se quitó el boolean removidoDelJuego ya que es lo mismo que el boolean descatalogado del padre*/

    public ArmaduraArmas(String tipoArmadura,String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado){
        super(idObjeto,nombre,rareza,tasaDrop,precioBase,descatalogado);
        this.tipoArmadura = tipoArmadura;
    }

    @Override
    public double calcularValorMercado(){
        //Valor 0.0 solo para pruebas, pendiente para el paso 2
        return 0.0;
    }

    public String getTipoArmadura() {
        return tipoArmadura;
    }

    public boolean isRemovidoDelJuego() {
        return this.descatalogado;
    }

    public void equiparVisualmente() {
    }
}
