package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import static org.junit.jupiter.api.Assertions.*;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Pasillo;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Abrible;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeConexion;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.funcional.AdministradorDePartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LlaveTest {
    private static final Posicion VECINA = new Posicion(3, 4);

    @Test
    void abreLosCuatroPasillosVecinosPeroNoDiagonalesNiLejanos() {
        var partida = PartidasDeContenidos.partida();
        Pasillo arriba = colocarPasillo(partida, new Posicion(2, 3));
        Pasillo abajo = colocarPasillo(partida, new Posicion(4, 3));
        Pasillo izquierda = colocarPasillo(partida, new Posicion(3, 2));
        Pasillo derecha = colocarPasillo(partida, new Posicion(3, 4));
        Pasillo diagonal = colocarPasillo(partida, new Posicion(2, 2));
        Pasillo lejano = colocarPasillo(partida, new Posicion(3, 5));

        new Llave().usar(partida);

        assertTrue(arriba.estaAbierto());
        assertTrue(abajo.estaAbierto());
        assertTrue(izquierda.estaAbierto());
        assertTrue(derecha.estaAbierto());
        assertFalse(diagonal.estaAbierto());
        assertFalse(lejano.estaAbierto());
    }

    @ParameterizedTest
    @CsvSource({"1,1,1,2", "1,5,1,4", "5,1,5,2", "5,5,5,4"})
    void respetaLosLimitesDelPlano(int fila, int columna, int filaVecina, int columnaVecina) {
        var partida = PartidasDeContenidos.partida();
        partida.moverHeroeA(partida.planoActual().ubicacionDe(new Posicion(fila, columna)));
        Pasillo pasillo = colocarPasillo(partida, new Posicion(filaVecina, columnaVecina));

        new Llave().usar(partida);

        assertTrue(pasillo.estaAbierto());
    }

    @Test
    void alAbrirElCofreSeGuardaSinAbrirElPasillo() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        Pasillo pasillo = colocarPasillo(partida);
        Llave llave = new Llave();

        llave.aplicar(partida);

        assertEquals("LLAVE", llave.tipo());
        assertEquals(llave.tipo(), llave.id());
        assertSame(llave, partida.mochila().sacar("LLAVE"));
        assertFalse(pasillo.estaAbierto());
    }

    @Test
    void usaLaPartidaActualSinModificarOtraPartida() {
        PartidaDeMazmorra primera = PartidasDeContenidos.partida();
        PartidaDeMazmorra segunda = PartidasDeContenidos.partida();
        Pasillo primero = colocarPasillo(primera);
        Pasillo segundo = colocarPasillo(segunda);

        new Llave().usar(segunda);

        assertFalse(primero.estaAbierto());
        assertTrue(segundo.estaAbierto());
        assertEquals(100, segunda.heroe().getEnergia());
        assertTrue(segunda.agenda().estaVacia());
        assertEquals(segunda.planoActual().getEntrada(), segunda.ubicacionHeroe().posicion());
    }

    @Test
    void abreLosDosExtremosDelPasilloConectado() {
        Plano primero = PartidasDeContenidos.plano(0, 0);
        Plano segundo = PartidasDeContenidos.plano(1, 0);
        Posicion posicionDestino = new Posicion(3, 2);
        var origen = primero.ubicacionDe(VECINA);
        var destino = segundo.ubicacionDe(posicionDestino);
        Pasillo ida = new Pasillo(1, new Conexion(origen, destino), false);
        Pasillo vuelta = new Pasillo(1, new Conexion(destino, origen), false);
        primero.poner(VECINA, ida);
        segundo.poner(posicionDestino, vuelta);
        PartidaDeMazmorra partida = PartidasDeContenidos.partida(
                new Plano[][]{{primero}, {segundo}},
                segundo.ubicacionDe(new Posicion(5, 5)),
                primero.ubicacionDe(primero.getEntrada()));

        new Llave().usar(partida);

        assertTrue(ida.estaAbierto());
        assertTrue(vuelta.estaAbierto());
    }

    @Test
    void elRetiroDeLaUnidadQuedaACargoDelMotor() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        colocarPasillo(partida);
        Llave llave = new Llave();
        llave.aplicar(partida);
        llave.aplicar(partida);

        partida.mochila().sacar(llave.id()).usar(partida);

        assertEquals(1, partida.mochila().cantidad(llave.id()));
    }

    @Test
    void rechazaContextosNulos() {
        Llave llave = new Llave();
        assertThrows(IllegalArgumentException.class, () -> llave.aplicar(null));
        assertThrows(IllegalArgumentException.class, () -> llave.usar(null));
    }

    private static Pasillo colocarPasillo(PartidaDeMazmorra partida) {
        return colocarPasillo(partida, VECINA);
    }

    private static Pasillo colocarPasillo(PartidaDeMazmorra partida, Posicion posicion) {
        var origen = partida.planoActual().ubicacionDe(posicion);
        var destino = partida.planoActual().ubicacionDe(new Posicion(5, 5));
        Pasillo pasillo = new Pasillo(1, new Conexion(origen, destino), false);
        partida.planoActual().poner(posicion, pasillo);
        return pasillo;
    }

    @Test
    void noAbrePasillosDesconectadosDeOtroPlano() {
        Plano primero = PartidasDeContenidos.plano(0, 0);
        Plano segundo = PartidasDeContenidos.plano(0, 1);
        var partida = PartidasDeContenidos.partida(new Plano[][]{{primero, segundo}},
                segundo.ubicacionDe(new Posicion(5, 5)), primero.ubicacionDe(primero.getEntrada()));
        Pasillo actual = colocarPasillo(partida);
        Pasillo otro = new Pasillo(1, new Conexion(segundo.ubicacionDe(VECINA),
                primero.ubicacionDe(VECINA)), false);
        segundo.poner(VECINA, otro);

        new Llave().usar(partida);

        assertTrue(actual.estaAbierto());
        assertFalse(otro.estaAbierto());
    }

    @Test
    void abrirUnPasilloYaAbiertoNoLoCierra() {
        var partida = PartidasDeContenidos.partida();
        Pasillo pasillo = colocarPasillo(partida);
        Abrible abrible = assertInstanceOf(Abrible.class, pasillo);
        abrible.abrir();

        new Llave().usar(partida);

        assertTrue(pasillo.estaAbierto());
    }

    @Test
    void reconoceLaCapacidadAbribleSinDependerDePasillo() {
        var partida = PartidasDeContenidos.partida();
        var ubicacion = partida.planoActual().ubicacionDe(VECINA);
        OtraCeldaAbrible celda = new OtraCeldaAbrible(new Conexion(ubicacion, ubicacion));
        partida.planoActual().poner(VECINA, celda);

        new Llave().usar(partida);

        assertTrue(celda.abierta);
    }

    @Test
    void elMotorConsumeUnaUnidadYPermiteAtravesarLaConexionAbierta() {
        var partida = PartidasDeContenidos.partida();
        Pasillo pasillo = colocarPasillo(partida);
        new Llave().aplicar(partida);
        new Llave().aplicar(partida);
        var administrador = new AdministradorDePartidaDeMazmorra(partida);

        administrador.jugar(Comando.usar("LLAVE"));

        assertTrue(pasillo.estaAbierto());
        assertEquals(1, partida.mochila().cantidad("LLAVE"));
        assertEquals(1, partida.pasoActual());
        assertEquals(100, partida.heroe().getEnergia());
        administrador.jugar(Comando.mover(ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion.DERECHA));
        assertEquals(pasillo.getConexion().destino(), partida.ubicacionHeroe());
        assertEquals(99, partida.heroe().getEnergia());
    }

    private static final class OtraCeldaAbrible extends CeldaDeConexion implements Abrible {
        private boolean abierta;

        OtraCeldaAbrible(Conexion conexion) {
            super(1, conexion);
        }

        @Override
        public void abrir() {
            abierta = true;
        }

        @Override
        public boolean estaAbierto() {
            return abierta;
        }

        @Override
        public char simbolo() {
            return '?';
        }
    }
}
