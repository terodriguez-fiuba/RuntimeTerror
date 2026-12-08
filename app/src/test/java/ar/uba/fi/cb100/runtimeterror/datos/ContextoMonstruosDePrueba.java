
package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import java.util.Random;

/**
 * Contexto simplificado para las pruebas de los monstruos.
 */
class ContextoMonstruosDePrueba implements ContextoDeJuego {

    private final Plano plano;
    private final Ubicacion ubicacionHeroe;
    private final Heroe heroe;
    private final Mochila mochila;
    private final Random random;

    private int pasoActual = 1;

    ContextoMonstruosDePrueba(Plano plano, Posicion posicionHeroe) {
        this.plano = plano;
        this.ubicacionHeroe = plano.ubicacionDe(posicionHeroe);
        this.heroe = new Heroe("Heroe de prueba", 100);
        this.mochila = new Mochila();
        this.random = new Random(1);
    }

    void avanzarPaso() {
        pasoActual++;
    }

    static Plano crearPlanoTransitable() {
        Plano plano = new Plano(
                6, 6, 0, 0, new Posicion(1, 1));

        for (int fila = 1; fila <= 6; fila++) {
            for (int columna = 1; columna <= 6; columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }

        return plano;
    }

    @Override
    public Heroe heroe() {
        return heroe;
    }

    @Override
    public Mochila mochila() {
        return mochila;
    }

    @Override
    public Plano planoActual() {
        return plano;
    }

    @Override
    public Ubicacion ubicacionHeroe() {
        return ubicacionHeroe;
    }

    @Override
    public int pasoActual() {
        return pasoActual;
    }

    @Override
    public Random random() {
        return random;
    }

    @Override
    public AgendaDeMazmorra agenda() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Mazmorra mazmorra() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Bitacora bitacora() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void moverHeroeA(Ubicacion destino) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void ganar() {
        throw new UnsupportedOperationException();
    }
}
