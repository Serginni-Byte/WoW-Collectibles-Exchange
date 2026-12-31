import java.util.Scanner;

public interface PaginaMenu {
    String getTitulo();

    int mostrar(Scanner sc, ContextoApp ctx);
}

