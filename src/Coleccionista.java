import java.util.*;

public class Coleccionista extends ActorMercado{

    private String usuario;
    private String contrasena;
    Scanner scan = new Scanner(System.in);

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
        if (ofertaMaxima > getOroDisponible()){
            return false;
        }

        Coleccionables objeto = subasta.getItemSubastado();

        if (objeto == null || getInventarioPersonal().obtenerItem(objeto.getIdObjeto()) != null){
            return false;
        }
        return subasta.recibirPuja(this, ofertaMaxima);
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