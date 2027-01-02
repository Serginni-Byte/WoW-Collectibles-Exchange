import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public class BotComerciante extends ActorMercado {

    public enum CategoriaTxt {
        CATEGORIA_1,
        CATEGORIA_2,
        CATEGORIA_3
    }

    public static final int TAMANO_MINIMO_INVENTARIO = 5;
    private static final double EPSILON_PESO = 0.02;

    private double agresividadOferta = 0.10;
    private MotorEconomía motorEconomía;

    // Configuración probabilística y de categorías (.txt)
    private final EnumMap<CategoriaTxt, List<String>> idsPorCategoria = new EnumMap<>(CategoriaTxt.class);
    private double umbralProbabilidad = 0.0; // threshold en [0.0, 1.0]
    private double factorSuerte = 1.0;
    private int cupoObjetivoSubasta = 8;
    private long semillaBase = 20261231L;
    private String ultimaAuditoriaActualizacion = "Sin actualizaciones por subasta aún.";
    private final Set<String> idsLoteGenerado = new HashSet<>();

    public BotComerciante(MotorEconomía motorEconomía) {
        this.motorEconomía = Objects.requireNonNull(motorEconomía);
        for (CategoriaTxt cat : CategoriaTxt.values()) {
            idsPorCategoria.put(cat, new ArrayList<>());
        }
    }

    public void configurarParametrosProbabilidad(
            double umbralProbabilidad,
            double factorSuerte,
            int cupoObjetivoSubasta,
            long semillaBase
    ) {
        this.umbralProbabilidad = clamp(umbralProbabilidad, 0.0, 1.0);
        this.factorSuerte = Math.max(0.1, factorSuerte);
        this.cupoObjetivoSubasta = Math.max(TAMANO_MINIMO_INVENTARIO, cupoObjetivoSubasta);
        this.semillaBase = semillaBase;
    }

    /**
     * Carga los IDs de ítems desde 3 archivos .txt (uno por línea; soporta comentarios con '#').
     * Si algún archivo no existe o está vacío, deja su lista vacía para activar respaldos.
     */
    public void cargarCategoriasDesdeTxt(Path rutaCat1, Path rutaCat2, Path rutaCat3) {
        cargarListaIds(CategoriaTxt.CATEGORIA_1, rutaCat1);
        cargarListaIds(CategoriaTxt.CATEGORIA_2, rutaCat2);
        cargarListaIds(CategoriaTxt.CATEGORIA_3, rutaCat3);
    }

    private void cargarListaIds(CategoriaTxt categoria, Path ruta) {
        List<String> ids = new ArrayList<>();
        if (ruta != null && Files.isRegularFile(ruta)) {
            try {
                for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
                    if (!linea.isEmpty() && linea.charAt(0) == '\uFEFF') {
                        linea = linea.substring(1);
                    }
                    String limpio = linea.trim();
                    if (limpio.isEmpty() || limpio.startsWith("#")) {
                        continue;
                    }
                    // Si la línea tiene CSV/separador, toma el primer campo como ID
                    int sep = limpio.indexOf(';');
                    if (sep < 0) {
                        sep = limpio.indexOf(',');
                    }
                    String id = (sep >= 0 ? limpio.substring(0, sep) : limpio).trim().toUpperCase(Locale.ROOT);
                    if (!id.isEmpty() && !ids.contains(id)) {
                        ids.add(id);
                    }
                }
            } catch (IOException ignored) {
                // Caso borde: archivo ilegible -> se trata como vacío y se usa respaldo
            }
        }
        idsPorCategoria.put(categoria, ids);
    }

    /**
     * Actualiza el inventario activo del bot de forma reproducible al iniciar una subasta:
     * 1) Filtra por umbral de probabilidad (con relajación si queda insuficiente).
     * 2) Garantiza diversidad (mínimo 1 ítem por categoría con ítems válidos).
     * 3) Asegura el mínimo de 5 ítems (con respaldo desde catalogoGlobal si hace falta).
     */
    public void actualizarInventarioParaSubasta(
            Inventario catalogoGlobal,
            String idSubasta,
            int ronda
    ) {
        Objects.requireNonNull(catalogoGlobal, "catalogoGlobal no puede ser nulo");

        long semillaSubasta = derivarSemilla(this.semillaBase, idSubasta, ronda);
        Random rng = new Random(semillaSubasta);
        String idSubastaNorm = (idSubasta == null) ? "" : idSubasta.trim().toUpperCase(Locale.ROOT);

        // Conservar todo ítem que NO provenga del lote rotativo anterior (compras y trueques)
        Set<String> idsConservados = new HashSet<>();
        for (Coleccionables actual : getInventarioPersonal().getListaObjetos()) {
            String idNorm = actual.getIdObjeto().trim().toUpperCase(Locale.ROOT);
            if (!idsLoteGenerado.contains(idNorm)) {
                idsConservados.add(idNorm);
            }
        }

        Map<String, Coleccionables> diccionarioCatalogo = new HashMap<>();
        for (Coleccionables item : catalogoGlobal.getListaObjetos()) {
            if (item != null && item.getIdObjeto() != null) {
                diccionarioCatalogo.put(item.getIdObjeto().trim().toUpperCase(Locale.ROOT), item);
            }
        }

        EnumMap<CategoriaTxt, List<Coleccionables>> poolPorCat = new EnumMap<>(CategoriaTxt.class);
        for (CategoriaTxt cat : CategoriaTxt.values()) {
            List<Coleccionables> itemsCat = new ArrayList<>();
            Set<String> vistos = new HashSet<>();
            for (String idRaw : idsPorCategoria.getOrDefault(cat, Collections.emptyList())) {
                String id = idRaw.trim().toUpperCase(Locale.ROOT);
                Coleccionables item = diccionarioCatalogo.get(id);
                if (item != null && !id.equals(idSubastaNorm) && !idsConservados.contains(id) && vistos.add(id)) {
                    itemsCat.add(item);
                }
            }
            poolPorCat.put(cat, itemsCat);
        }

        // Filtrado por umbral sobre probabilidad relativa dentro de cada categoría
        EnumMap<CategoriaTxt, List<Coleccionables>> elegiblesPorCat = new EnumMap<>(CategoriaTxt.class);
        int totalElegibles = 0;
        for (CategoriaTxt cat : CategoriaTxt.values()) {
            List<Coleccionables> baseCat = poolPorCat.get(cat);
            List<Coleccionables> filtrados = filtrarPorUmbral(baseCat, umbralProbabilidad, factorSuerte);
            elegiblesPorCat.put(cat, filtrados);
            totalElegibles += filtrados.size();
        }

        boolean relajoUmbral = false;
        if (totalElegibles < TAMANO_MINIMO_INVENTARIO) {
            relajoUmbral = true;
            for (CategoriaTxt cat : CategoriaTxt.values()) {
                elegiblesPorCat.put(cat, new ArrayList<>(poolPorCat.get(cat)));
            }
        }

        // Diversidad: al menos 1 ítem por cada categoría con candidatos válidos
        Map<String, Coleccionables> seleccion = new LinkedHashMap<>();
        int categoriasCubiertas = 0;
        for (CategoriaTxt cat : CategoriaTxt.values()) {
            List<Coleccionables> candidatosCat = elegiblesPorCat.get(cat);
            if (!candidatosCat.isEmpty()) {
                Coleccionables elegido = seleccionarConRuleta(candidatosCat, rng, factorSuerte);
                if (elegido != null) {
                    seleccion.put(elegido.getIdObjeto().trim().toUpperCase(Locale.ROOT), elegido);
                    categoriasCubiertas++;
                }
            }
        }

        // Completar hasta cupoObjetivoSubasta usando el pool combinado de los 3 .txt
        List<Coleccionables> poolCombinado = new ArrayList<>();
        Set<String> vistosCombinados = new HashSet<>();
        for (CategoriaTxt cat : CategoriaTxt.values()) {
            for (Coleccionables item : elegiblesPorCat.get(cat)) {
                String clave = item.getIdObjeto().trim().toUpperCase(Locale.ROOT);
                if (!seleccion.containsKey(clave) && vistosCombinados.add(clave)) {
                    poolCombinado.add(item);
                }
            }
        }

        int objetivo = Math.max(TAMANO_MINIMO_INVENTARIO, cupoObjetivoSubasta);
        while (seleccion.size() < objetivo && !poolCombinado.isEmpty()) {
            Coleccionables elegido = seleccionarConRuleta(poolCombinado, rng, factorSuerte);
            if (elegido == null) {
                break;
            }
            String clave = elegido.getIdObjeto().trim().toUpperCase(Locale.ROOT);
            poolCombinado.remove(elegido);
            seleccion.putIfAbsent(clave, elegido);
        }

        // Regla dura: mínimo 5 ítems totales (respaldo ALEATORIO ponderado con rng)
        boolean usoRespaldoGlobal = false;
        int faltantes = Math.max(0, TAMANO_MINIMO_INVENTARIO - (idsConservados.size() + seleccion.size()));
        if (faltantes > 0) {
            List<Coleccionables> respaldo = new ArrayList<>();
            for (Map.Entry<String, Coleccionables> entry : diccionarioCatalogo.entrySet()) {
                String clave = entry.getKey();
                if (!seleccion.containsKey(clave) && !idsConservados.contains(clave) && !clave.equals(idSubastaNorm)) {
                    respaldo.add(entry.getValue());
                }
            }
            while (faltantes > 0 && !respaldo.isEmpty()) {
                Coleccionables elegido = seleccionarConRuleta(respaldo, rng, factorSuerte);
                if (elegido == null) {
                    break;
                }
                respaldo.remove(elegido);
                usoRespaldoGlobal = true;
                seleccion.put(elegido.getIdObjeto().trim().toUpperCase(Locale.ROOT), elegido);
                faltantes--;
            }
        }

        reemplazarLoteGenerado(new ArrayList<>(seleccion.values()));
        this.ultimaAuditoriaActualizacion = String.format(
                Locale.US,
                "seed=%d | umbral=%.4f (relajado=%s) | cats=%d/3 | conservados=%d | lote=%d | total=%d | respaldoGlobal=%s",
                semillaSubasta,
                umbralProbabilidad,
                relajoUmbral,
                categoriasCubiertas,
                idsConservados.size(),
                idsLoteGenerado.size(),
                getInventarioPersonal().getCantidadItems(),
                usoRespaldoGlobal
        );
    }

    private void reemplazarLoteGenerado(List<Coleccionables> nuevosItems) {
        Inventario inv = getInventarioPersonal();
        for (String idViejo : idsLoteGenerado) {
            inv.removerItem(idViejo);
        }
        idsLoteGenerado.clear();
        for (Coleccionables item : nuevosItems) {
            String idNorm = item.getIdObjeto().trim().toUpperCase(Locale.ROOT);
            if (inv.obtenerItem(idNorm) == null) {
                inv.agregarItem(item);
                idsLoteGenerado.add(idNorm);
            }
        }
    }

    public String getUltimaAuditoriaActualizacion() {
        return ultimaAuditoriaActualizacion;
    }



    private List<Coleccionables> filtrarPorUmbral(
            List<Coleccionables> items,
            double umbral,
            double suerte
    ) {
        if (items == null || items.isEmpty() || umbral <= 0.0) {
            return items == null ? Collections.emptyList() : new ArrayList<>(items);
        }
        double sumaPesos = 0.0;
        Map<String, Double> pesos = new HashMap<>();
        for (Coleccionables item : items) {
            double p = calcularPeso(item, suerte);
            pesos.put(item.getIdObjeto(), p);
            sumaPesos += p;
        }
        if (sumaPesos <= 0.0) {
            return new ArrayList<>(items);
        }

        List<Coleccionables> filtrados = new ArrayList<>();
        for (Coleccionables item : items) {
            double probRelativa = pesos.getOrDefault(item.getIdObjeto(), 0.0) / sumaPesos;
            if (probRelativa >= umbral) {
                filtrados.add(item);
            }
        }
        return filtrados;
    }

    public boolean aceptarIntercambio(Coleccionables itemOfrecidoJugador, Coleccionables itemSolicitadoBot) {
        if (itemOfrecidoJugador == null || itemSolicitadoBot == null) {
            return false;
        }
        String idJugador = itemOfrecidoJugador.getIdObjeto().trim();
        String idBot = itemSolicitadoBot.getIdObjeto().trim();
        if (idJugador.equalsIgnoreCase(idBot)) {
            return false;
        }
        if (getInventarioPersonal().obtenerItem(idBot) == null) {
            return false;
        }
        if (getInventarioPersonal().obtenerItem(idJugador) != null) {
            return false;
        }

        double valorJugador = itemOfrecidoJugador.calcularValorMercado();
        double valorBot = itemSolicitadoBot.calcularValorMercado();
        if (!Double.isFinite(valorJugador) || !Double.isFinite(valorBot) || valorBot <= 0) {
            return false;
        }

        // Tolerancia de trueque puro: el ítem del jugador debe cubrir al menos el 85% del valor del bot
        return valorJugador >= valorBot * 0.85;
    }

    public void realizarTrueque(
            ActorMercado jugador,
            Coleccionables itemOfrecidoJugador,
            Coleccionables itemSolicitadoBot
    ) {
        if (jugador == null || itemOfrecidoJugador == null || itemSolicitadoBot == null) {
            throw new IllegalArgumentException("Datos de intercambio inválidos.");
        }
        String idJugador = itemOfrecidoJugador.getIdObjeto().trim();
        String idBot = itemSolicitadoBot.getIdObjeto().trim();
        if (idJugador.equalsIgnoreCase(idBot)) {
            throw new IllegalArgumentException("No puedes intercambiar el mismo ID.");
        }
        if (jugador.getInventarioPersonal().obtenerItem(idJugador) == null) {
            throw new IllegalStateException("Ya no posees el ítem ofrecido.");
        }
        if (jugador.getInventarioPersonal().obtenerItem(idBot) != null) {
            throw new IllegalStateException("Ya tienes ese ítem en tu inventario.");
        }
        if (getInventarioPersonal().obtenerItem(idBot) == null) {
            throw new IllegalStateException("El bot ya no posee el ítem solicitado.");
        }
        if (getInventarioPersonal().obtenerItem(idJugador) != null) {
            throw new IllegalStateException("El bot ya posee el ítem que intentas ofrecer.");
        }
        if (!aceptarIntercambio(itemOfrecidoJugador, itemSolicitadoBot)) {
            throw new IllegalStateException("El ítem ofrecido no cubre el 85% del valor del bot.");
        }

        Coleccionables saleJugador = jugador.getInventarioPersonal().removerItem(idJugador);
        Coleccionables saleBot = getInventarioPersonal().removerItem(idBot);
        boolean agregadoAJugador = false;
        try {
            jugador.getInventarioPersonal().agregarItem(saleBot);
            agregadoAJugador = true;
            getInventarioPersonal().agregarItem(saleJugador);
            idsLoteGenerado.remove(idBot.toUpperCase(Locale.ROOT));
            idsLoteGenerado.remove(idJugador.toUpperCase(Locale.ROOT));
        } catch (RuntimeException ex) {
            if (agregadoAJugador) {
                jugador.getInventarioPersonal().removerItem(idBot);
            }
            if (jugador.getInventarioPersonal().obtenerItem(idJugador) == null) {
                jugador.getInventarioPersonal().agregarItem(saleJugador);
            }
            if (getInventarioPersonal().obtenerItem(idBot) == null) {
                getInventarioPersonal().agregarItem(saleBot);
            }
            throw ex;
        }
    }

    private Coleccionables seleccionarConRuleta(
            List<Coleccionables> candidatos,
            Random rng,
            double suerte
    ) {
        if (candidatos == null || candidatos.isEmpty()) {
            return null;
        }
        double suma = 0.0;
        double[] acumulados = new double[candidatos.size()];
        for (int i = 0; i < candidatos.size(); i++) {
            suma += calcularPeso(candidatos.get(i), suerte);
            acumulados[i] = suma;
        }
        if (suma <= 0.0) {
            return candidatos.get(rng.nextInt(candidatos.size()));
        }
        double corte = rng.nextDouble() * suma;
        for (int i = 0; i < acumulados.length; i++) {
            if (corte <= acumulados[i]) {
                return candidatos.get(i);
            }
        }
        return candidatos.get(candidatos.size() - 1);
    }

    private double calcularPeso(Coleccionables item, double suerte) {
        if (item == null) {
            return EPSILON_PESO;
        }
        double rarezaPeso = switch (String.valueOf(item.getRareza()).toLowerCase(Locale.ROOT)) {
            case "comun", "común", "common" -> 1.00;
            case "poco comun", "poco común", "uncommon" -> 0.65;
            case "rara", "raro", "rare" -> 0.38;
            case "epica", "épica", "epico", "épico", "epic" -> 0.18;
            case "reliquia", "heirloom" -> 0.12;
            case "legendaria", "legendario", "legendary" -> 0.07;
            case "artefacto", "artifact" -> 0.05;
            default -> 0.50;
        };
        double dropNorm = clamp(item.getTasaDrop() / 100.0, 0.0, 1.0);
        double bonusDrop = 1.0 + (0.25 * dropNorm);
        double peso = rarezaPeso * bonusDrop * Math.max(0.1, suerte);
        return Math.max(EPSILON_PESO, peso);
    }

    private long derivarSemilla(long base, String idSubasta, int ronda) {
        long h = base;
        h = h * 31L + ronda;
        if (idSubasta != null) {
            for (int i = 0; i < idSubasta.length(); i++) {
                h = h * 131L + idSubasta.charAt(i);
            }
        }
        return h;
    }

    private double clamp(double valor, double min, double max) {
        return Math.max(min, Math.min(max, valor));
    }

    @Override
    public boolean ofertarPorItem(INegociable item, double ofertaMaxima) {
        if (item == null || !Double.isFinite(ofertaMaxima) || ofertaMaxima <= 0) {
            return false;
        }
        if (!(item instanceof CasaSubastas)) {
            return false;
        }

        CasaSubastas subasta = (CasaSubastas) item;

        if (subasta.getVendedor() == this) {
            return false;
        }

        Coleccionables objeto = subasta.getItemSubastado();

        if (objeto == null) {
            return false;
        }
        if (getInventarioPersonal().obtenerItem(objeto.getIdObjeto()) != null) {
            return false;
        }

        double valorMercado = objeto.calcularValorMercado();

        if (!Double.isFinite(valorMercado) || valorMercado <= 0) {
            return false;
        }

        double ofertaBot = valorMercado * (1 + agresividadOferta);

        ofertaBot = Math.min(ofertaBot, ofertaMaxima);

        if (ofertaBot > getOroDisponible()) {
            return false;
        }

        return subasta.recibirPuja(this, ofertaBot);
    }

    @Override
    public void comprarObjeto(Coleccionables item, double precioFinal) {
        super.comprarObjeto(item, precioFinal);
        idsLoteGenerado.remove(item.getIdObjeto().trim().toUpperCase(Locale.ROOT));
    }

    public void generarOferta() {
        /*Aqui debe llamar a la funcion .actualizarPrecios() de MotorEconomía
        Ya que dentro de esa funcion estamos tambien calculando la inflacion
        se genera la oferta en base a los precios actualizados.*/
        motorEconomía.actualizarPrecios();
    }
}