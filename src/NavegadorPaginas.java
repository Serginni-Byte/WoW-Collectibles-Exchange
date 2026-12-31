import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class NavegadorPaginas {
    private final List<PaginaMenu> paginas = new ArrayList<>();
    private final LinkedList<Integer> historial = new LinkedList<>();
    private int indiceActual = 0;

    public void registrarPagina(PaginaMenu pagina) {
        if (pagina != null) {
            paginas.add(pagina);
        }
    }

    public void iniciar(Scanner sc, ContextoApp ctx) {
        if (paginas.isEmpty()) {
            return;
        }

        while (true) {
            PaginaMenu actual = paginas.get(indiceActual);
            imprimirBarra(actual);

            int destino = actual.mostrar(sc, ctx);

            if (destino == -2) {
                break;
            }
            if (destino == -1) {
                if (!historial.isEmpty()) {
                    indiceActual = historial.removeLast();
                } else {
                    indiceActual = 0;
                }
                continue;
            }
            if (destino >= 0 && destino < paginas.size() && destino != indiceActual) {
                historial.addLast(indiceActual);
                indiceActual = destino;
            }
        }
    }

    private void imprimirBarra(PaginaMenu actual) {
        System.out.println("\n==================================================");
        System.out.printf("PÁGINA [%d/%d]: %s | Usuario: %s | Oro: %.2f%n",
                indiceActual + 1,
                paginas.size(),
                actual.getTitulo(),
                ctxUsuario(actual),
                0.0);
        System.out.println("==================================================");
    }

    private String ctxUsuario(PaginaMenu actual) {
        return actual.getTitulo();
    }
}

