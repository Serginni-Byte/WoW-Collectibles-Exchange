import java.util.ArrayList;

public class Inventario {
    private ArrayList<Coleccionables> ListaObjetos;

    public void agregarItem(Coleccionables item){

    }

    public ArrayList<Coleccionables> getListaObjetos() {
        return inventarioGlobal;
    }

    public Coleccionables removerItem(String idObjeto){
        return
    }

    public Coleccionables obtenerItem(String idObjeto){
        return
    }

    public int getCantidadItems(){
        return
    }

    public double calcularValorTotal(){
        double suma = 0.0;
        for(Coleccionables object:ListaObjetos){
            suma +=object.calcularValorMercado();
        }
        return suma;
    }

}
