public class ObjetosJuguetes extends Coleccionables{
    private String efectoVisual;
    private int tiempoReutilizacion = 0;

    public ObjetosJuguetes(String efectoVisual,int tiempoReutilizacion,String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado){
        super(idObjeto,nombre,rareza,tasaDrop,precioBase,descatalogado);
        this.efectoVisual = efectoVisual;
        this.tiempoReutilizacion = tiempoReutilizacion;
    }

    @Override
    public double calcularValorMercado(){
        return
    }

    public void usarJuguete(){

    }

    public int getTiempoReutilizacion() {
        return tiempoReutilizacion;
    }
}
