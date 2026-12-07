public class Mascotas extends Coleccionables{
    private int nivelActual = 0;
    private String familiaAtaque;

    public Mascotas(int nivelActual,String familiaAtaque, String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado) {
        super(idObjeto, nombre, rareza, tasaDrop, precioBase, descatalogado);
        this.familiaAtaque = familiaAtaque;
        this.nivelActual = nivelActual;
    }

    @Override
    public double calcularValorMercado(){
        /*Hacer un random con nivelActual, donde el precio varie
        * cierto rango con el nivelActual*/
        return 0.0;
    }

    public int getNivelActual() {
        return nivelActual;
    }

    public String getFamiliaAtaque() {
        return familiaAtaque;
    }

    public void entrenar(int experiencia){

    }

    public boolean simularDuelo(Mascotas rival){
        //Valor de prueba false
        return false;
    }
}
