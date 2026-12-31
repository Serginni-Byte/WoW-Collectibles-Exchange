public class BotComerciante extends ActorMercado{

    private double agresividadOferta = 0.10;
    private MotorEconomía motorEconomía;

    public BotComerciante(MotorEconomía motorEconomía){
        this.motorEconomía = java.util.Objects.requireNonNull(motorEconomía);
    }

    @Override
    public boolean ofertarPorItem(INegociable item, double ofertaMaxima){
        if (item == null || !Double.isFinite(ofertaMaxima) || ofertaMaxima <= 0){
            return false;
        }
        if (!(item instanceof CasaSubastas)){
            return false;
        }

        CasaSubastas subasta = (CasaSubastas) item;

        if (subasta.getVendedor() == this){
            return false;
        }

        Coleccionables objeto = subasta.getItemSubastado();

        if (objeto == null){
            return false;
        }
        if (getInventarioPersonal().obtenerItem(objeto.getIdObjeto()) != null) {
            return false;
        }

        double valorMercado = objeto.calcularValorMercado();

        if (!Double.isFinite(valorMercado) || valorMercado <= 0){
            return false;
        }

        double ofertaBot = valorMercado * (1 + agresividadOferta);

        ofertaBot = Math.min(ofertaBot, ofertaMaxima);

        if (ofertaBot > getOroDisponible()){
            return false;
        }

        return subasta.recibirPuja(this, ofertaBot);

    }

    public void generarOferta(){
        /*Aqui debe llamar a la funcion .actualizarPrecios() de MotorEconomía
        Ya que dentro de esa funcion estamos tambien calculando la inflacion
        se genera la oferta en base a los precios actualizados.*/
        motorEconomía.actualizarPrecios();

    }
}
