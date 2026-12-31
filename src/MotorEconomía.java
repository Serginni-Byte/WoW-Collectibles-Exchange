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
        for(Coleccionables item: catalogoGlobal.getListaObjetos()){
            //Aqui sumamos 1 a la tasa de inflacion para que sea el 100% mas la inflacion
            item.setPrecioBase(item.getPrecioBase()*(1+tasInflacion));
        }

    }
}
