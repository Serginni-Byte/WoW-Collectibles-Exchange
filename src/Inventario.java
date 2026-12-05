import java.util.ArrayList;

public class Inventario {
    private ArrayList<Coleccionables> listaObjetos;

    public void agregarItem(Coleccionables item){
        /*Tomar en consideración validaciones, que pasa si el item no existe
        * o que pasa si ya está agregado, por el momento esta es la lógica
        * principal para agregarlo*/
        listaObjetos.add(item);
    }

    public ArrayList<Coleccionables> getListaObjetos() {
        return ListaObjetos;
    }

    public Coleccionables removerItem(String idObjeto){
        return
    }

    public Coleccionables obtenerItem(String idObjeto){
        /*Se crea un for-each para recorrer item por y comparar sus idObjeto
        * se retorna si lo encontramos, si no, retorna vacío. importante usar
        * el ignoreCase, aunque queda a decisión si lo conservamos o cambiamos
        * a un simple equals()*/
        for(Coleccionables item: listaObjetos){
            if(item.getIdObjeto().equalsIgnoreCase(idObjeto)){
                return item;
            }
        }
        return null;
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
