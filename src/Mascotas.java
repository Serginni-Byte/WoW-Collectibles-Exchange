public class Mascotas extends Coleccionables{
    private int nivelActual;
    private String familiaAtaque;

    public Mascotas(int nivelActual,String familiaAtaque, String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado) {
        super(idObjeto, nombre, rareza, tasaDrop, precioBase, descatalogado);
        if (nivelActual < 1 || nivelActual > 25) {
            throw new IllegalArgumentException("Nivel inválido");
        }

        if (familiaAtaque == null || familiaAtaque.isBlank()) {
            throw new IllegalArgumentException("Familia de ataque inválida");
        }
        this.familiaAtaque = familiaAtaque;
        this.nivelActual = nivelActual;
    }

    @Override
    public double calcularValorMercado(){
        double factor = 1.0;

        if (this.nivelActual <= 1) {
            factor -= 0.10;
        } else if (this.nivelActual < 10) {
            factor -= (10 - this.nivelActual) * 0.01;
        } else {
            factor += (Math.min(25, this.nivelActual) - 10) * 0.015;
        }

        if (this.tasaDrop < 1.0f) {
            factor += 0.15;
        } else if (this.tasaDrop <= 10.0f) {
            factor += 0.05;
        } else if (this.tasaDrop >= 50.0f) {
            factor -= 0.10;
        }

        if (this.descatalogado) {
            factor += 0.20;
        }

        if (this.familiaAtaque != null) {
            String fam = this.familiaAtaque.toLowerCase();
            if (fam.equals("dragonante") || fam.equals("mágico") || fam.equals("mecánico")) {
                factor += 0.05;
            }
        }

        factor = Math.max(0.50, factor);
        return Math.round(this.precioBase * factor * 100.0) / 100.0;
    }

    public int getNivelActual() {
        return nivelActual;
    }

    public String getFamiliaAtaque() {
        return familiaAtaque;
    }

    public void entrenar(int experiencia){
        if (experiencia < 100 || this.nivelActual >= 25) {
            return;
        }
        this.nivelActual = Math.min(25, this.nivelActual + (experiencia / 100));
    }

}
