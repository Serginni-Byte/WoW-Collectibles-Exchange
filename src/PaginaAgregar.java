import java.util.Scanner;

public class PaginaAgregar implements PaginaMenu {
    @Override
    public String getTitulo() {
        return "Agregar desde Catálogo";
    }

    @Override
    public int mostrar(Scanner sc, ContextoApp ctx) {
        System.out.print("ID del catálogo (ej. ARM-002, PET-1646): ");
        String id = sc.nextLine().trim();
        Coleccionables encontrado = ctx.catalogoGlobal.obtenerItem(id);

        if (encontrado == null) {
            System.out.println("No existe ese ID en el catálogo.");
        } else if (ctx.jugador.getInventarioPersonal().obtenerItem(id) != null) {
            System.out.println("Ese ítem ya está en tu inventario.");
        } else {
            ctx.jugador.getInventarioPersonal().agregarItem(encontrado);
            System.out.println("Agregado: " + encontrado.getNombre());
        }

        System.out.println("[1] Ver inventario | [-1] Atrás | [0] Salir");
        return PaginaInventario.leerDestino(sc);
    }
}
