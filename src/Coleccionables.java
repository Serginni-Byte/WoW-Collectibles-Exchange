public abstract class Coleccionables {
    protected String idObjeto;
    protected String nombre;
    protected String rareza;
    protected float tasaDrop = 0;
    protected double precioBase = 0.0;
    protected boolean descatalogado = false;

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    /*Es mejor que este sea un metodo abstracto ya que si o si sus hijas
    tienen que implementar su propia logica debido a sus atributos exclusivos*/
    public abstract double calcularValorMercado();
}
