import java.util.*;

public class Coleccionista extends ActorMercado{

    private String usuario;
    private String constraseña;
    Scanner scan = new Scanner(System.in);

    @Override
    public boolean ofertarPorItem(INegociable item, double ofertaMaxima){
        return false;//Valor false por defecto
    }

    public boolean verificarIdentidad(){
        return false;//Valor false por defecto
    }

    public void crearUsuario(){
        System.out.println("Por favor ingrese un nombre para su usuario: ");
        this.usuario = scan.nextLine();
        System.out.println("Por favor, ingrese una contraseña para su usuario: ");
        this.constraseña = scan.nextLine();
        System.out.println("====== REGISTRO EXISTOSO ======");
        System.out.println("Bienvenido "+this.usuario+" a WoW Collectible Exchange");
        /*NOTA: Aquí hace falta hacer validaciones como por ejemplo, no puede existir
        * dos usuarios distintos, esto tomarlo en cuenta cuando implementemos ficheros
        * la contraseña si puede ser la misma para varios usuarios.*/
    }

    public String imprimirInventarioPersonal(){
        return "=== INVENTARIO DE " + this.usuario + " ===\n"
                    + getInventarioPersonal().generarResumen();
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
