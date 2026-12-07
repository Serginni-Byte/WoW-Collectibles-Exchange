public class Monturas extends Coleccionables{
    private boolean esTCG = false;
    private int velocidad = 0;

    public Monturas(boolean esTCG,int velocidad,String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado){
        super(idObjeto,nombre,rareza,tasaDrop,precioBase,descatalogado);
        this.esTCG = esTCG;
        this.velocidad = velocidad;
    }

    @Override
    public double calcularValorMercado(){
        return 0.0;
    }

    public boolean isTCG(){
        return false;
    }

    public int getVelocidad(){
        return this.velocidad;
    }
}
