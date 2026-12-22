import javax.imageio.IIOException;
import java.io.IOException;
import java.util.Scanner;

/*NOTA:
ESTE MAIN SOLO ES UNA PRUEBA PARA FUNCIONES BÁSICAS,
YA QUE HAY METODOS EN OTRAS CLASES QUE RETORNAN VALORES POR DEFECTO COMO:
0.0 - false - null, etc. Y no funcionará si quieren hacer pruebas del sistema
de economía en sí, todavía falta desarrollar esa lógica.*/
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // 1. Cargar los 3 CSV en el inventario global del servidor
        Inventario catalogoGlobal = new Inventario();
        CargadorCatalogo cargador = new CargadorCatalogo();

        try {
            cargador.cargarTodo(
                    "mascotas_wow.csv",
                    "armaduras_armas_wow.csv",
                    "monturas_wow.csv",
                    catalogoGlobal
            );
            System.out.println("Catálogo cargado: " + catalogoGlobal.getCantidadItems() + " ítems disponibles.");
        } catch (IOException e) {
            System.err.println("Error al leer los archivos CSV: " + e.getMessage());
            return;
        }

        // 2. Registrar al coleccionista (su Inventario personal ya nace inicializado)
        Coleccionista jugador = new Coleccionista();
        jugador.crearUsuario();

        // 3. Asignar algunos ítems iniciales desde el catálogo global a su inventario personal
        String[] idsIniciales = {"MNT-50818", "ARM-001", "PET-2540", "MNT-32458"};
        for (String id : idsIniciales) {
            Coleccionables item = catalogoGlobal.obtenerItem(id);
            if (item != null) {
                jugador.getInventarioPersonal().agregarItem(item);
            }
        }

        // 4. Menú de pruebas de inventario
        int opcion;
        do {
            System.out.println("\n========= MENÚ DE PRUEBAS =========");
            System.out.println("1. Ver mi inventario personal");
            System.out.println("2. Agregar ítem desde el catálogo por ID");
            System.out.println("3. Remover ítem de mi inventario por ID");
            System.out.println("4. Ver catálogo global completo (" + catalogoGlobal.getCantidadItems() + " ítems)");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");
            opcion = Integer.parseInt(sc.nextLine().trim());

            switch (opcion) {
                case 1:
                    System.out.println("\n" + jugador.imprimirInventarioPersonal());
                    break;
                case 2:
                    System.out.print("Ingresa el ID del catálogo (ej. ARM-002, PET-1646): ");
                    String idAgregar = sc.nextLine().trim();
                    Coleccionables encontrado = catalogoGlobal.obtenerItem(idAgregar);
                    if (encontrado != null) {
                        jugador.getInventarioPersonal().agregarItem(encontrado);
                        System.out.println("Agregado: " + encontrado.getNombre());
                    } else {
                        System.out.println("No existe ese ID en el catálogo.");
                    }
                    break;
                case 3:
                    System.out.print("Ingresa el ID a remover de tu mochila: ");
                    String idRemover = sc.nextLine().trim();
                    Coleccionables removido = jugador.getInventarioPersonal().removerItem(idRemover);
                    if (removido != null) {
                        System.out.println("Removido: " + removido.getNombre());
                    } else {
                        System.out.println("No tienes ese ID en tu inventario.");
                    }
                    break;
                case 4:
                    System.out.println("\n=== CATÁLOGO GLOBAL ===");
                    System.out.println(catalogoGlobal.generarResumen());
                    break;
                case 0:
                    System.out.println("Cerrando sesión...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
        //hola jajajaja
    }
}


