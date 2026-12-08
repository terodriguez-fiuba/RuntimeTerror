package ar.uba.fi.cb100.runtimeterror.datos;

/**
 * Absorbe el próximo golpe. Heroe lo retira al consumirlo.
 * No tiene duración por pasos ni programa un evento de vencimiento.
 * Cada instancia representa una protección independiente.
 */
public class Escudo extends Efecto {

    @Override
    public boolean absorbeGolpe() {
        return true;
    }

    @Override
    public String tipo() {
        return "ESCUDO";
    }
}
