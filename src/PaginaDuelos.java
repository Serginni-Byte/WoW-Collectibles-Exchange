import java.util.Scanner;

public class PaginaDuelos implements PaginaMenu {
    @Override
    public String getTitulo() {
        return "Duelo de Mascotas";
    }

    @Override
    public int mostrar(Scanner sc, ContextoApp ctx) {
        System.out.print("ID de tu mascota: ");
        Coleccionables propia = ctx.jugador.getInventarioPersonal().obtenerItem(sc.nextLine().trim());
        if (!(propia instanceof Mascotas mPropia)) {
            System.out.println("Ese ID no es una mascota de tu inventario.");
            return -1;
        }

        System.out.print("ID de la mascota rival (catálogo): ");
        Coleccionables rival = ctx.catalogoGlobal.obtenerItem(sc.nextLine().trim());
        if (!(rival instanceof Mascotas mRival)) {
            System.out.println("Ese ID no es una mascota válida del catálogo.");
            return -1;
        }

        double poderPropio = mPropia.getNivelActual() * (0.85 + Math.random() * 0.35);
        double poderRival = mRival.getNivelActual() * (0.85 + Math.random() * 0.35);

        if (poderPropio >= poderRival) {
            mPropia.entrenar(100);
            System.out.printf("¡Victoria! %s (Nv.%d) venció a %s (Nv.%d).%n",
                    mPropia.getNombre(), mPropia.getNivelActual(), mRival.getNombre(), mRival.getNivelActual());
        } else {
            System.out.printf("Derrota: %s (Nv.%d) superó a %s (Nv.%d).%n",
                    mRival.getNombre(), mRival.getNivelActual(), mPropia.getNombre(), mPropia.getNivelActual());
        }

        System.out.println("[1] Ver inventario | [-1] Atrás | [0] Salir");
        return PaginaInventario.leerDestino(sc);
    }
}
