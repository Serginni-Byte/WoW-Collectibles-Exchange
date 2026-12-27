import java.util.*;

public class Coleccionista extends ActorMercado{

    private String usuario;
    private String constrasena;
    Scanner scan = new Scanner(System.in);

    @Override
    public boolean ofertarPorItem(INegociable item, double ofertaMaxima){
        return false;//retorna booleano
    }

    public String imprimirInventarioPersonal(){
        return getInventarioPersonal().generarResumen();
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getConstrasena() {
        return constrasena;
    }

    public void setConstrasena(String constrasena) {
        this.constrasena = constrasena;
    }
}
