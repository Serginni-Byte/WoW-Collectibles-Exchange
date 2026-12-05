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
        double tasInflacion = calcularInflacion();
        for(Coleccionables item: catalogoGlobal.getListaObjetos()){
            //Aqui sumamos 1 a la tasa de inflacion para que sea el 100% mas la inflacion
            item.setPrecioBase(item.getPrecioBase()*(1+tasInflacion));
        }

    }
}
