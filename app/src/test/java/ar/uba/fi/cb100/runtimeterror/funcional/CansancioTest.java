package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * El cansancio acordado con el profe: el piso no cuesta energía, pero cada tantos
 * movimientos se pierde 1 (Fácil nunca, Medio cada 10, Difícil cada 5). El agua
 * sigue costando 3 y esperar no cuenta.
 *
 * <pre>
 *   # # # # # # # # # # # # # #
 *   # E . . . . . . . . . . ~ #     (12 pisos y un agua)
 *   # # # # # # # # # # # # # #
 * </pre>
 */
class CansancioTest {

    private static final String[] PLANO = {
            "##############",
            "#E..........~#",
            "##############",
    };

    private Heroe heroe;
    private PartidaDeMazmorra partida;

    private AdministradorDePartidaDeMazmorra armar(Desgaste desgaste) {
        heroe = new Heroe("Mili", 100);
        FabricaDeCeldas celdas = new FabricaDeCeldas(new Costos(0, 3, 8));   // piso 0, como en el juego
        Plano plano = new Plano(PLANO.length, PLANO[0].length(), 0, 0, new Posicion(1, 1));
        for (int fila = 0; fila < PLANO.length; fila++) {
            for (int columna = 0; columna < PLANO[fila].length(); columna++) {
                plano.poner(new Posicion(fila + 1, columna + 1), celdas.crear(PLANO[fila].charAt(columna)));
            }
        }
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(2, 13)));
        partida = PartidaDeMazmorra.nueva(heroe, Dificultad.MEDIO, mazmorra,
                new Ubicacion(0, 0, new Posicion(2, 2)), new Mochila(), new Random(1));
        return new AdministradorDePartidaDeMazmorra(partida, desgaste);
    }

    private void moverALaDerecha(AdministradorDePartidaDeMazmorra administrador, int veces) {
        for (int i = 0; i < veces; i++) {
            administrador.jugar(Comando.mover(Direccion.DERECHA));
        }
    }

    @Test
    void enFacilCaminarPorElPisoNoCuestaEnergia() {
        AdministradorDePartidaDeMazmorra administrador = armar(Desgaste.NINGUNO);

        moverALaDerecha(administrador, 10);

        assertEquals(100, heroe.getEnergia());
        assertEquals(10, partida.pasoActual());
    }

    @Test
    void enMedioSePierdeUnoCadaDiezMovimientos() {
        AdministradorDePartidaDeMazmorra administrador = armar(new Desgaste(10));

        moverALaDerecha(administrador, 9);
        assertEquals(100, heroe.getEnergia());

        moverALaDerecha(administrador, 1);
        assertEquals(99, heroe.getEnergia());
        assertTrue(partida.bitacora().ultimos(1).get(0).startsWith("Cansancio"));
    }

    @Test
    void enDificilSePierdeUnoCadaCincoMovimientos() {
        AdministradorDePartidaDeMazmorra administrador = armar(new Desgaste(5));

        moverALaDerecha(administrador, 10);

        assertEquals(98, heroe.getEnergia());
    }

    @Test
    void esperarNoCuentaParaElCansancio() {
        AdministradorDePartidaDeMazmorra administrador = armar(new Desgaste(5));

        moverALaDerecha(administrador, 4);
        administrador.jugar(Comando.esperar());
        administrador.jugar(Comando.esperar());

        assertEquals(100, heroe.getEnergia());
        assertEquals(4, partida.getMovimientos());

        moverALaDerecha(administrador, 1);   // el 5º movimiento, aunque sea el 7º paso
        assertEquals(99, heroe.getEnergia());
    }

    @Test
    void elAguaSigueCostandoTres() {
        AdministradorDePartidaDeMazmorra administrador = armar(Desgaste.NINGUNO);

        moverALaDerecha(administrador, 11);   // el último es el agua

        assertEquals(97, heroe.getEnergia());
    }

    @Test
    void unaPartidaRetomadaSigueLaCuentaDondeQuedo() {
        AdministradorDePartidaDeMazmorra administrador = armar(new Desgaste(10));
        partida.restaurarMovimientos(9);

        moverALaDerecha(administrador, 1);

        assertEquals(99, heroe.getEnergia());
    }
}
