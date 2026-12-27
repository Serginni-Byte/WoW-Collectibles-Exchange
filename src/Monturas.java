public class Monturas extends Coleccionables {
    private boolean esTCG = false;
    private int velocidad = 0;

    public Monturas(boolean esTCG, int velocidad, String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado) {
        super(idObjeto, nombre, rareza, tasaDrop, precioBase, descatalogado);
        this.esTCG = esTCG;
        this.velocidad = velocidad;
    }

    @Override
    public double calcularValorMercado() {
        double factor = 1.0;

        if (this.velocidad >= 310) {
            factor += 0.18;
        } else if (this.velocidad >= 280) {
            factor += 0.08;
        } else if (this.velocidad >= 150) {
            factor += 0.02;
        } else if (this.velocidad < 100) {
            factor -= 0.08;
        }

        if (this.tasaDrop < 1.0f) {
            factor += 0.15;
        } else if (this.tasaDrop <= 5.0f) {
            factor += 0.08;
        } else if (this.tasaDrop >= 50.0f) {
            factor -= 0.08;
        }

        if (this.esTCG) {
            factor += 0.25;
        }

        if (this.descatalogado) {
            factor += 0.20;
        }

        factor = Math.max(0.50, factor);
        return Math.round(this.precioBase * factor * 100.0) / 100.0;
    }

    public boolean isTCG() {
        return this.esTCG;
    }

    public int getVelocidad() {
        return this.velocidad;
    }
}
