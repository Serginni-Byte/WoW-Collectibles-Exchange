import java.util.*;

public class Coleccionista extends ActorMercado{

    private String usuario;
    private String contrasena;
    Scanner scan = new Scanner(System.in);

    @Override
    public boolean ofertarPorItem(INegociable item, double ofertaMaxima){
        return false;//retorna booleano
    }

    public String imprimirInventarioPersonal() {
        return getInventarioPersonal().generarResumen();
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}