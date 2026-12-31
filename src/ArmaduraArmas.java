public class ArmaduraArmas extends Coleccionables {
    private String tipoArmadura;
    private boolean equipada = false;

    public ArmaduraArmas(String tipoArmadura, String idObjeto, String nombre, String rareza, float tasaDrop, double precioBase, boolean descatalogado) {
        super(idObjeto, nombre, rareza, tasaDrop, precioBase, descatalogado);

        if (tipoArmadura == null || tipoArmadura.isBlank()){
            throw new IllegalArgumentException("Tipo de armadura inválido");
        }

        this.tipoArmadura = tipoArmadura;
    }

    @Override
    public double calcularValorMercado() {
        double factor = 1.0;

        if (this.rareza != null) {
            switch (this.rareza.toLowerCase()) {
                case "pobre":
                    factor -= 0.20;
                    break;
                case "común":
                    factor -= 0.10;
                    break;
                case "poco común":
                    break;
                case "raro":
                    factor += 0.08;
                    break;
                case "épico":
                    factor += 0.15;
                    break;
                case "reliquia":
                case "legendario":
                    factor += 0.25;
                    break;
                default:
                    break;
            }
        }

        if (this.tasaDrop < 2.0f) {
            factor += 0.12;
        } else if (this.tasaDrop <= 10.0f) {
            factor += 0.05;
        } else if (this.tasaDrop >= 30.0f) {
            factor -= 0.08;
        }

        if (this.descatalogado) {
            factor += 0.20;
        }

        if (this.tipoArmadura != null) {
            String tipo = this.tipoArmadura.toLowerCase();
            if (tipo.contains("reliquia") || tipo.contains("orbe") || tipo.contains("tomo")) {
                factor += 0.05;
            }
        }

        if (this.equipada) {
            factor -= 0.05;
        }

        factor = Math.max(0.50, factor);
        return Math.round(this.precioBase * factor * 100.0) / 100.0;
    }

    public String getTipoArmadura() {
        return tipoArmadura;
    }

    public boolean isRemovidoDelJuego() {
        return this.descatalogado;
    }

    public boolean isEquipada() {
        return this.equipada;
    }

    public void equiparVisualmente() {
        this.equipada = true;
    }
}
