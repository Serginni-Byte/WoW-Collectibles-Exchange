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
        BotComerciante bot = new BotComerciante(new MotorEconomía(catalogoGlobal));
        bot.actualizarOro(5000000.0, true);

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
            System.out.println("5. Subastar un objeto con ID");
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
                case 5:
                    System.out.println("\n=== CASA DE SUBASTAS ===");
                    System.out.println(jugador.imprimirInventarioPersonal());
                    System.out.print("\nIngresa el ID del ítem que deseas subastar: ");
                    String idSubastar = sc.nextLine().trim();
                    Coleccionables itemSubastar = jugador.getInventarioPersonal().obtenerItem(idSubastar);

                    if (itemSubastar == null) {
                        System.out.println("No tienes ese ítem en tu inventario.");
                        break;
                    }

                    System.out.printf("Precio base de referencia: %.2f oro%n", itemSubastar.getPrecioBase());
                    System.out.print("Ingresa el precio inicial de la subasta: ");
                    double precioInicial = Double.parseDouble(sc.nextLine().trim());

                    // 1. Abrir la subasta (duración de prueba: 60 segundos)
                    CasaSubastas subasta = new CasaSubastas(itemSubastar, jugador, precioInicial, 60);

                    System.out.printf("%nSubasta abierta: %s | Precio inicial: %.2f oro%n",
                            itemSubastar.getNombre(), subasta.getPrecioInicial());
                    System.out.printf("Saldos ANTES -> %s: %.2f oro | BotComerciante: %.2f oro%n",
                            jugador.getUsuario(), jugador.getOroDisponible(), bot.getOroDisponible());

                    // 2. El bot evalúa la subasta y realiza su oferta (tope de prueba: 1.5x del precio inicial)
                    double ofertaMaximaBot = precioInicial * 1.5;
                    boolean ofertaAceptada = bot.ofertarPorItem(subasta, ofertaMaximaBot);

                    if (ofertaAceptada) {
                        System.out.printf("El BotComerciante ofertó %.2f oro y lidera la subasta.%n",
                                subasta.getPujaActual());
                    } else {
                        System.out.println("El BotComerciante no realizó oferta (sin fondos o fuera de rango).");
                    }

                    // 3. Cerrar la subasta y ejecutar la transferencia de ítem y oro
                    try {
                        subasta.cerrarSubasta();
                        if (subasta.getMejorPostor() != null) {
                            System.out.println("\n=== SUBASTA CERRADA CON VENTA ===");
                            System.out.printf("Vendido: %s por %.2f oro%n",
                                    itemSubastar.getNombre(), subasta.getPujaActual());
                            System.out.printf("Saldos DESPUÉS -> %s: %.2f oro | BotComerciante: %.2f oro%n",
                                    jugador.getUsuario(), jugador.getOroDisponible(), bot.getOroDisponible());
                            System.out.println("\nInventario del BotComerciante:");
                            System.out.println(bot.getInventarioPersonal().generarResumen());
                        } else {
                            System.out.println("\nSubasta cerrada sin ofertas. El ítem sigue en tu mochila.");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error al procesar el intercambio: " + e.getMessage());
                    }
                    break;
                case 0:
                    System.out.println("Cerrando sesión...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);

    }
}


