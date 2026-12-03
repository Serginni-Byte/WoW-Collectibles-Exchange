import java.util.ArrayList;

public class Inventario {
    private ArrayList<Coleccionables> listaObjetos;

    public void agregarItem(Coleccionables item){

    }

    public ArrayList<Coleccionables> getListaObjetos() {
        return ListaObjetos;
    }

    public Coleccionables removerItem(String idObjeto){
        return
    }

    public Coleccionables obtenerItem(String idObjeto){
        return
    }

    public int getCantidadItems(){
        return listaObjetos.size();
    }

    public double calcularValorTotal(){
        double suma = 0.0;
        /*Aqui lo que ocurre es que recorremos con un for-each la ListaObjetos
        cada item será de tipo Colecciobales pero al momento de utilizar el metodo
        calcularValorMercado el programa debería utilizar las versioes overriden de
        cada hijo respectivo, y esto se suma en una iteración normal, se retorna esa
        suma final*/
        for(Coleccionables object:ListaObjetos){
            suma +=object.calcularValorMercado();
        }
        return suma;
    }

}
