import java.util.ArrayList;
/*LÓGICA PRINCIPAL IMPLEMENTADA
HACE FALTA:
- Hacer pruebas*/
public class Inventario {
    private ArrayList<Coleccionables> listaObjetos= new ArrayList<>();

    public void agregarItem(Coleccionables item){
        /*Tomar en consideración validaciones, que pasa si el item no existe
        * o que pasa si ya está agregado, por el momento esta es la lógica
        * principal para agregarlo
        * Recuerda validar que el item exista durante las acciones del usuario*/
        if (item == null) {
            throw new IllegalArgumentException("El objeto no existe");
        }

        if (item.getIdObjeto() == null || item.getIdObjeto().isBlank()){
            throw new IllegalArgumentException("ID inválido");
        }
        if (obtenerItem(item.getIdObjeto()) != null){
            throw new IllegalArgumentException("El objeto ya existe en el inventario");
        }
        listaObjetos.add(item);
    }

    public ArrayList<Coleccionables> getListaObjetos() {
        // Cambié el return listaObjetos por esto para que devuelva una copia de la lista y no la lista original, para así evitar modificaciones
        return new ArrayList<>(listaObjetos);
    }

    //Constructor para inicializar el inventario
    //Aunque podríamos inicializarlo directamente en el atributo
    //Ya hemos de verificar eso, tomemoslo en cuenta.
    public Inventario() {
        this.listaObjetos = new ArrayList<>();
    }

    public Coleccionables removerItem(String idObjeto){
        Coleccionables itemEncontrado = obtenerItem(idObjeto);
        if (itemEncontrado != null) {
            listaObjetos.remove(itemEncontrado);
        }
        return itemEncontrado;//Guardamos ese mismo item en otra variable y lo retornamos
        //Esto porque el removerItem debe funcionar como una transferencia, por lo que
        //sale del inventario de uno y entra al inventario de otro.

    }

    public Coleccionables obtenerItem(String idObjeto){
        /*Se crea un for-each para recorrer item por y comparar sus idObjeto
        * se retorna si lo encontramos, si no, retorna vacío. importante usar
        * el ignoreCase, aunque queda a decisión si lo conservamos o cambiamos
        * a un simple equals(). JAEL: Para mí es mejor que dejemos el for-each*/
        if (idObjeto == null || idObjeto.isBlank()){
            return null;
        }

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
        for(Coleccionables object:listaObjetos){
            suma +=object.calcularValorMercado();
        }
        return suma;
    }

    public String generarResumen() {
        if (listaObjetos.isEmpty()) {
            return "  (Inventario vacío)\n";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < listaObjetos.size(); i++) {
            Coleccionables item = listaObjetos.get(i);
            sb.append(String.format("%d. [%s] %s%n", i + 1, item.getIdObjeto(), item.getNombre()));
        }
        sb.append(String.format("Total: %d ítems | Valor colección: %.2f oro",
                getCantidadItems(), calcularValorTotal()));

        return sb.toString();
    }

}
