public class BotComerciante extends ActorMercado{

    private float agresividadOferta = 0;

    @Override
    public boolean ofertarPorItem(INegociable item, double ofertaMaxima){
        //Valor de prueba false
        return false;//retorna booleano
    }

    public void generarOferta(){
        /*Aqui debe llamar a la funcion .actualizarPrecios() de MotorEconomía
        Ya que dentro de esa funcion estamos tambien calculando la inflacion
        se genera la oferta en base a los precios actualizados.*/
    }
}
