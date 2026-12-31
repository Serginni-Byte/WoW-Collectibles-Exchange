import java.util.Scanner;

public class PaginaHub implements PaginaMenu {
    @Override
    public String getTitulo() {
        return "Hub Principal";
    }

    @Override
    public int mostrar(Scanner sc, ContextoApp ctx) {
        System.out.println("1. Mi inventario (" + ctx.jugador.getInventarioPersonal().getCantidadItems() + " ítems)");
        System.out.println("2. Agregar ítem desde catálogo");
        System.out.println("3. Remover ítem de mi mochila");
        System.out.println("4. Catálogo global (" + ctx.catalogoGlobal.getCantidadItems() + " ítems)");
        System.out.println("5. Casa de subastas");
        System.out.println("6. Duelo de mascotas");
        System.out.println("0. Salir y guardar");
        System.out.print("Ir a página: ");

        String raw = sc.nextLine().trim();
        if (raw.equals("0")) {
            return -2;
        }
        try {
            int op = Integer.parseInt(raw);
            return (op >= 1 && op <= 6) ? op : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
