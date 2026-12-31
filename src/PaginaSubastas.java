import java.util.Scanner;

public class PaginaSubastas implements PaginaMenu {
    @Override
    public String getTitulo() {
        return "Casa de Subastas";
    }

    @Override
    public int mostrar(Scanner sc, ContextoApp ctx) {
        System.out.println(ctx.jugador.imprimirInventarioPersonal());
        System.out.print("\nID del ítem a subastar (o ENTER para cancelar): ");
        String id = sc.nextLine().trim();
        if (id.isEmpty()) {
            return -1;
        }

        Coleccionables item = ctx.jugador.getInventarioPersonal().obtenerItem(id);
        if (item == null) {
            System.out.println("No tienes ese ítem en tu inventario.");
            return -1;
        }

        System.out.print("Precio inicial: ");
        double precioInicial;
        try {
            precioInicial = Double.parseDouble(sc.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Precio inválido.");
            return -1;
        }

        ctx.bot.generarOferta();
        CasaSubastas subasta = new CasaSubastas(item, ctx.jugador, precioInicial, 60);
        double ofertaMaxBot = Math.max(precioInicial, item.calcularValorMercado()) * 1.10;
        boolean pujo = ctx.bot.ofertarPorItem(subasta, ofertaMaxBot);

        System.out.println(pujo
                ? String.format("Bot pujó %.2f oro.", subasta.getPujaActual())
                : "El bot no realizó oferta.");

        try {
            subasta.cerrarSubasta();
            if (subasta.getMejorPostor() != null) {
                System.out.printf("Vendido: %s por %.2f oro.%n", item.getNombre(), subasta.getPujaActual());
                ctx.persistencia.registrarSubasta(
                        item.getIdObjeto(),
                        ctx.jugador.getUsuario(),
                        "BotComerciante",
                        subasta.getPujaActual()
                );
                ctx.persistencia.guardarUsuarios(ctx.auth.getUsuariosPorNombre().values());
                ctx.persistencia.guardarInventarios(ctx.auth.getUsuariosPorNombre().values());
            } else {
                System.out.println("Subasta cerrada sin ventas.");
            }
        } catch (RuntimeException ex) {
            System.out.println("Error en intercambio: " + ex.getMessage());
        }

        System.out.println("[1] Ver inventario | [-1] Atrás | [0] Salir");
        return PaginaInventario.leerDestino(sc);
    }
}
