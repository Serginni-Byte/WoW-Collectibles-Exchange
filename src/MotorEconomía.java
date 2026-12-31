public class MotorEconomía {
    //MotorEconomía usa Inventario
    /*LOGICA DE MOTORECONOMIA IMPLEMENTADA
    * QUEDA POR HACER:
    * - Realizar validaciones
    * - Realizar pruebas*/

    private Inventario catalogoGlobal;
    public static final double AMORTIGUADOR_INFLACION = 0.1;

    public MotorEconomía(Inventario catalogoGlobal){
        if (catalogoGlobal == null) {
            throw new IllegalArgumentException("Catálogo inválido");
        }
        this.catalogoGlobal = catalogoGlobal;
    }

    public double calcularInflacion(){
        /*Aqui se aplicó una formulita matematica que es inflacion por brecha
        de mercado, es decir que se compara el precio del inventario con el precio
         del mercado y pues suelen haber brechas, entonces hay inflacion*/
        if (catalogoGlobal.getCantidadItems() == 0) {
            return 0.0;
        }

        double valorMercado = catalogoGlobal.calcularValorTotal();
        double sumaBase = 0.0;
        for(Coleccionables item: catalogoGlobal.getListaObjetos()){
            sumaBase+=item.getPrecioBase();
        }
        if (!Double.isFinite(sumaBase) || sumaBase <= 0 || !Double.isFinite(valorMercado) || valorMercado < 0) {
            return 0.0;
        }
        return ((valorMercado-sumaBase)/sumaBase)*AMORTIGUADOR_INFLACION;

    }

    public void actualizarPrecios(){
        double tasInflacion = calcularInflacion();
        //Aquí sumamos 1 a la tasa de inflacion para que sea el 100% más la inflación
        double factor = 1 + tasInflacion;

        if (!Double.isFinite(factor) || factor <= 0) {
            throw new IllegalStateException("Factor de inflación inválido");
        }
        // Verificar los nuevos precios
        for(Coleccionables item: catalogoGlobal.getListaObjetos()){
            double nuevoPrecio = item.getPrecioBase() * factor;

            if (!Double.isFinite(nuevoPrecio) || nuevoPrecio <= 0) {
                throw new IllegalStateException("Precio actualizado inválido");
            }
        }
        // Actualizar los precios
        for (Coleccionables item : catalogoGlobal.getListaObjetos()) {

            item.setPrecioBase(item.getPrecioBase() * factor);
        }

    }
}
