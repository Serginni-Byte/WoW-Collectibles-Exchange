import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("DIR: " + new java.io.File("data").getAbsolutePath());
        //Objetos
        GestorAutenticacion auth = new GestorAutenticacion();
        GestorPersistencia persistencia = new GestorPersistencia();
        persistencia.cargarUsuarios(auth.getUsuariosPorNombre());

        Scanner sc = new Scanner(System.in);


        Coleccionista jugador = MenuAcceso.mostrar(sc, auth, persistencia);
        if (jugador == null) {
            System.out.println("Saliendo...");
            sc.close();
            return;
        }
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
            sc.close();
            return;
        }

        persistencia.cargarInventarios(auth.getUsuariosPorNombre(), catalogoGlobal);


        BotComerciante bot = new BotComerciante(new MotorEconomía(catalogoGlobal));
        bot.actualizarOro(5000000.0, true);

        String[] idsIniciales = {"MNT-50818", "ARM-001", "PET-2540", "MNT-32458"};
        for (String id : idsIniciales) {
            Coleccionables item = catalogoGlobal.obtenerItem(id);
            if (item != null && jugador.getInventarioPersonal().obtenerItem(id) == null) {
                jugador.getInventarioPersonal().agregarItem(item);
            }
        }

        int opcion;
        do {
            System.out.println("\n========= MENÚ DE PRUEBAS =========");
            System.out.println("1. Ver mi inventario personal");
            System.out.println("2. Agregar ítem desde el catálogo por ID");
            System.out.println("3. Remover ítem de mi inventario por ID");
            System.out.println("4. Ver catálogo global completo (" + catalogoGlobal.getCantidadItems() + " ítems)");
            System.out.println("5. Subastar un objeto con ID");
            System.out.println("0. Salir");
            opcion = leerEntero(sc, "Elige una opción: ", -1);

            switch (opcion) {
                case 1:
                    System.out.println("\n" + jugador.imprimirInventarioPersonal());
                    break;
                case 2:
                    System.out.print("Ingresa el ID del catálogo (ej. ARM-002, PET-1646): ");
                    String idAgregar = sc.nextLine().trim();
                    Coleccionables encontrado = catalogoGlobal.obtenerItem(idAgregar);
                    if (encontrado == null) {
                        System.out.println("No existe ese ID en el catálogo.");
                    } else if (jugador.getInventarioPersonal().obtenerItem(idAgregar) != null) {
                        System.out.println("Ese ítem ya está en tu inventario.");
                    } else {
                        jugador.getInventarioPersonal().agregarItem(encontrado);
                        System.out.println("Agregado: " + encontrado.getNombre());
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

                    System.out.printf("Precio base: %.2f oro | Valor estimado: %.2f oro%n",
                            itemSubastar.getPrecioBase(), itemSubastar.calcularValorMercado());
                    double precioInicial = leerDouble(sc, "Ingresa el precio inicial de la subasta: ", -1.0);
                    if (precioInicial < 0) {
                        System.out.println("Precio inicial inválido.");
                        break;
                    }

                    CasaSubastas subasta = new CasaSubastas(itemSubastar, jugador, precioInicial, 60);
                    System.out.printf("%nSubasta abierta: %s | Precio inicial: %.2f oro%n",
                            itemSubastar.getNombre(), subasta.getPrecioInicial());
                    System.out.printf("Saldos ANTES -> %s: %.2f oro | BotComerciante: %.2f oro%n",
                            jugador.getUsuario(), jugador.getOroDisponible(), bot.getOroDisponible());

                    double ofertaMaximaBot = Math.max(precioInicial, itemSubastar.calcularValorMercado()) * 1.15;
                    boolean ofertaAceptada = bot.ofertarPorItem(subasta, ofertaMaximaBot);
                    if (ofertaAceptada) {
                        System.out.printf("El BotComerciante ofertó %.2f oro y lidera la subasta.%n",
                                subasta.getPujaActual());
                    } else {
                        System.out.println("El BotComerciante no realizó oferta.");
                    }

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
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("Error al procesar el intercambio: " + e.getMessage());
                    }

                    String comprador = (subasta.getMejorPostor() instanceof Coleccionista c)
                            ? c.getUsuario()
                            : "BotComerciante";
                    persistencia.registrarSubasta(
                            itemSubastar.getIdObjeto(),
                            jugador.getUsuario(),
                            comprador,
                            subasta.getPujaActual()
                    );
                    persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
                    persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
                    break;
                case 0:
                    System.out.println("Cerrando sesión...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
        persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
        persistencia.guardarInventarios(auth.getUsuariosPorNombre().values());
        sc.close();
    }

    private static int leerEntero(Scanner sc, String prompt, int fallback) {
        System.out.print(prompt);
        String raw = sc.nextLine().trim();
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double leerDouble(Scanner sc, String prompt, double fallback) {
        System.out.print(prompt);
        String raw = sc.nextLine().trim().replace(',', '.');
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}