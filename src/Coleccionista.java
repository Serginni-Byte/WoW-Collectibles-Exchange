import java.util.*;

public class Coleccionista extends ActorMercado{

    private String usuario;
    private String constraseña;
    Scanner scan = new Scanner(System.in);

    @Override
    public boolean ofertarPorItem(INegociable item, double ofertaMaxima){
        return //retorna booleano
    }

    public boolean verificarIdentidad(){
        return
    }

    public String crearUsuario(){
        System.out.println("Por favor ingrese un nombre para su usuario: ");
        usuario = scan.nextLine();
        return usuario;
    }

    public String imprimirInventarioPersonal(){
        return
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getConstraseña() {
        return constraseña;
    }

    public void setConstraseña(String constraseña) {
        this.constraseña = constraseña;
    }
}
