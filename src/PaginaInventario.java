import java.util.Scanner;

public class PaginaInventario implements PaginaMenu {
    @Override
    public String getTitulo() {
        return "Inventario Personal";
    }

    @Override
    public int mostrar(Scanner sc, ContextoApp ctx) {
        System.out.println("\nUsuario: " + ctx.jugador.getUsuario()
                + " | Oro: " + String.format("%.2f", ctx.jugador.getOroDisponible()));
        System.out.println(ctx.jugador.imprimirInventarioPersonal());
        System.out.println("[2] Agregar | [5] Subastar | [-1] Atrás | [0] Salir");
        return leerDestino(sc);
    }

    static int leerDestino(Scanner sc) {
        System.out.print("Destino: ");
        String raw = sc.nextLine().trim();
        if (raw.equals("0")) return -2;
        if (raw.equals("-1")) return -1;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
