public abstract class Coleccionables {
    protected String idObjeto;
    protected String nombre;
    protected String rareza;
    protected float tasaDrop = 0;
    protected double precioBase = 0.0;
    protected boolean descatalogado = false;

    public Coleccionables(String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado){
        this.idObjeto = idObjeto;
        this.nombre = nombre;
        this.rareza = rareza;
        this.tasaDrop = tasaDrop;
        this.precioBase = precioBase;
        this.descatalogado = descatalogado;
    }

    public void setIdObjeto(String idObjeto) {
        this.idObjeto = idObjeto;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setRareza(String rareza) {
        this.rareza = rareza;
    }

    public void setTasaDrop(float tasaDrop) {
        this.tasaDrop = tasaDrop;
    }

    public void setDescatalogado(boolean descatalogado) {
        this.descatalogado = descatalogado;
    }

    public String getIdObjeto() {
        return idObjeto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRareza() {
        return rareza;
    }

    public float getTasaDrop() {
        return tasaDrop;
    }

    public boolean isDescatalogado() {
        return descatalogado;
    }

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
