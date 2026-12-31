public abstract class Coleccionables {
    protected String idObjeto;
    protected String nombre;
    protected String rareza;
    protected float tasaDrop = 0;
    protected double precioBase = 0.0;
    protected boolean descatalogado = false;

    public Coleccionables(String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado){
        setIdObjeto(idObjeto);
        setNombre(nombre);
        setRareza(rareza);
        setTasaDrop(tasaDrop);
        setPrecioBase(precioBase);
        this.descatalogado = descatalogado;
    }

    public void setIdObjeto(String idObjeto) {
        if (idObjeto == null || idObjeto.isBlank()){
            throw new IllegalArgumentException("ID inválido");
        }
        this.idObjeto = idObjeto.trim();
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()){
            throw  new IllegalArgumentException("Nombre inválido");
        }
        this.nombre = nombre.trim();
    }

    public void setRareza(String rareza) {
        if (rareza == null || rareza.isBlank()){
            throw new IllegalArgumentException("Rareza inválida");
        }
        this.rareza = rareza.trim();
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
        if (!Double.isFinite(precioBase) || precioBase <= 0) {
            throw new IllegalArgumentException("Precio base inválido");
        }

        this.precioBase = precioBase;
    }

    /*Es mejor que este sea un metodo abstracto ya que si o si sus hijas
    tienen que implementar su propia logica debido a sus atributos exclusivos*/
    public abstract double calcularValorMercado();
}
