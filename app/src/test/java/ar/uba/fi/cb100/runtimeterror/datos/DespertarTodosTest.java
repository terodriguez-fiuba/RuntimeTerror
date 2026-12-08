
package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DespertarTodosTest {

    @Test
    void rechazaUnPlanoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new DespertarTodos(null));
    }

    @Test
    void identificaCorrectamenteSuTipo() {
        Plano plano = crearPlano();

        DespertarTodos accion = new DespertarTodos(plano);

        assertEquals("DESPERTAR_TODOS", accion.tipo());
        assertSame(plano, accion.plano());
    }

    @Test
    void finalizaElSuenoTemporalDeUnMonstruo() {
        Plano plano = crearPlano();
        Cazador cazador = new Cazador();

        plano.monstruos().agregar(cazador, new Posicion(2, 2));

        cazador.aplicarSuenoTemporal();

        assertTrue(cazador.estaDormido());
        assertTrue(cazador.tieneSuenoTemporal());

        DespertarTodos accion = new DespertarTodos(plano);
        accion.ejecutar(crearContexto(plano));

        assertFalse(cazador.tieneSuenoTemporal());
        assertFalse(cazador.estaDormido());
    }

    @Test
    void noDespiertaAlDormilonQueSigueDormidoNaturalmente() {
        Plano plano = crearPlano();
        Dormilon dormilon = new Dormilon();

        plano.monstruos().agregar(dormilon, new Posicion(2, 2));

        assertTrue(dormilon.estaDormido());

        dormilon.aplicarSuenoTemporal();

        DespertarTodos accion = new DespertarTodos(plano);
        accion.ejecutar(crearContexto(plano));

        assertFalse(dormilon.tieneSuenoTemporal());
        assertTrue(dormilon.estaDormido());
    }

    @Test
    void dosSuspensionesNoFinalizanConElPrimerDespertar() {
        Plano plano = crearPlano();
        Cazador cazador = new Cazador();

        plano.monstruos().agregar(cazador, new Posicion(2, 2));

        cazador.aplicarSuenoTemporal();
        cazador.aplicarSuenoTemporal();

        DespertarTodos accion = new DespertarTodos(plano);
        ContextoMonstruosDePrueba ctx = crearContexto(plano);

        // Termina la primera suspension.
        accion.ejecutar(ctx);

        assertTrue(cazador.tieneSuenoTemporal());
        assertTrue(cazador.estaDormido());

        // Termina la segunda suspension.
        accion.ejecutar(ctx);

        assertFalse(cazador.tieneSuenoTemporal());
        assertFalse(cazador.estaDormido());
    }

    @Test
    void noModificaMonstruosDeOtroPlano() {
        Plano primerPlano = crearPlano();
        Plano segundoPlano = crearPlano();

        Cazador primero = new Cazador();
        Cazador segundo = new Cazador();

        primerPlano.monstruos().agregar(
                primero, new Posicion(2, 2));

        segundoPlano.monstruos().agregar(
                segundo, new Posicion(2, 2));

        primero.aplicarSuenoTemporal();
        segundo.aplicarSuenoTemporal();

        DespertarTodos accion = new DespertarTodos(primerPlano);
        accion.ejecutar(crearContexto(primerPlano));

        assertFalse(primero.estaDormido());
        assertTrue(segundo.estaDormido());
        assertTrue(segundo.tieneSuenoTemporal());
    }

    @Test
    void unDespertarNaturalPendienteNoCancelaElSomnifero() {
        Plano plano = crearPlano();
        Cazador cazador = new Cazador();

        plano.monstruos().agregar(cazador, new Posicion(2, 2));

        cazador.dormir();
        cazador.aplicarSuenoTemporal();

        AgendaDeMazmorra agenda = new AgendaDeMazmorra();

        agenda.programar(3, new DespertarMonstruo(cazador));
        agenda.programar(5, new DespertarTodos(plano));

        ContextoMonstruosDePrueba ctx = crearContexto(plano);

        // Paso 3: termina el sueno natural, no el temporal.
        assertEquals(1, agenda.ejecutarVencidos(3, ctx));

        assertTrue(cazador.estaDormido());
        assertTrue(cazador.tieneSuenoTemporal());

        // Paso 4: sigue suspendido.
        assertEquals(0, agenda.ejecutarVencidos(4, ctx));

        assertTrue(cazador.estaDormido());

        // Paso 5: termina el Somnifero.
        assertEquals(1, agenda.ejecutarVencidos(5, ctx));

        assertFalse(cazador.tieneSuenoTemporal());
        assertFalse(cazador.estaDormido());
        assertTrue(agenda.estaVacia());
    }

    @Test
    void finalizarSinSuspensionesNoDespiertaAlMonstruo() {
        Plano plano = crearPlano();
        Dormilon dormilon = new Dormilon();

        plano.monstruos().agregar(dormilon, new Posicion(2, 2));

        DespertarTodos accion = new DespertarTodos(plano);
        accion.ejecutar(crearContexto(plano));

        assertTrue(dormilon.estaDormido());
        assertFalse(dormilon.tieneSuenoTemporal());
    }

    @Test
    void dormilonNoProgramaDespertarDuranteSuenoTemporal() {
        Plano plano = crearPlano();
        Dormilon dormilon = new Dormilon();

        plano.monstruos().agregar(dormilon, new Posicion(2, 2));

        AgendaDeMazmorra agenda = new AgendaDeMazmorra();

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(
                        plano, new Posicion(2, 3)) {

                    @Override
                    public AgendaDeMazmorra agenda() {
                        return agenda;
                    }
                };

        dormilon.aplicarSuenoTemporal();

        // El heroe esta cerca, pero el Somnifero sigue activo.
        dormilon.actuar(ctx);

        assertEquals(0, agenda.cantidad());
        assertTrue(dormilon.estaDormido());

        // Finaliza el Somnifero.
        new DespertarTodos(plano).ejecutar(ctx);

        // Ahora puede detectar al heroe.
        dormilon.actuar(ctx);

        assertEquals(1, agenda.cantidad());
        assertTrue(dormilon.estaDormido());
    }

    /**
     * Crea un plano transitable para las pruebas.
     *
     * @return plano de cuatro filas y cuatro columnas
     */
    private static Plano crearPlano() {
        Plano plano = new Plano(
                4, 4, 0, 0, new Posicion(1, 1));

        for (int fila = 1; fila <= 4; fila++) {
            for (int columna = 1; columna <= 4; columna++) {
                plano.poner(
                        new Posicion(fila, columna),
                        new Piso(1));
            }
        }

        return plano;
    }

    /**
     * Crea un contexto para ejecutar acciones programadas.
     *
     * @param plano plano utilizado en la prueba
     * @return contexto de prueba
     */
    private static ContextoMonstruosDePrueba crearContexto(
            Plano plano) {

        return new ContextoMonstruosDePrueba(
                plano, new Posicion(1, 1));
    }
}
