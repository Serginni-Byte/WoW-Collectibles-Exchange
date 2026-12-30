import java.util.Scanner;

public class PaginaRemover implements PaginaMenu {
    @Override
    public String getTitulo() {
        return "Remover de Mochila";
    }

    @Override
    public int mostrar(Scanner sc, ContextoApp ctx) {
        System.out.print("ID a remover: ");
        String id = sc.nextLine().trim();
        Coleccionables removido = ctx.jugador.removerItemColeccion(id);

        if (removido != null) {
            System.out.println("Removido: " + removido.getNombre());
        } else {
            System.out.println("No tienes ese ID en tu inventario.");
        }

        System.out.println("[1] Ver inventario | [-1] Atrás | [0] Salir");
        return PaginaInventario.leerDestino(sc);
    }
}
