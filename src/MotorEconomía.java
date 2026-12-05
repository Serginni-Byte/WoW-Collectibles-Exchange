public class MotorEconomía {
    //MotorEconomía usa Inventario

    private Inventario catalogoGlobal;

    public double calcularInflacion(){
        double valorMercado = catalogoGlobal.calcularValorTotal();
        double sumaBase = 0.0;
        for(Coleccionables item: catalogoGlobal.getListaObjetos()){
            sumaBase+=item.getPrecioBase();
        }
        if(sumaBase == 0){
            return 0.0;
        }
        return tasaInflacion = ((valorMercado-sumaBase)/sumaBase)*AMORTIGUADOR_INFLACION;

    }

    public void actualizarPrecios(){

    }
}
