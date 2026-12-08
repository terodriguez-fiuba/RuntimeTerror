package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.*;

import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.*;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Pasillo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CatalogosDeContenidosTest {
    private static final ParametrosDeContenidos PARAMETROS =
            new ParametrosDeContenidos(2, 30, 15, 7, 4);

    @ParameterizedTest
    @ValueSource(strings = {"PUNTOS", "TRAMPA", "ENERGIA", "MAPA", "ZAPATOS_DE_AGUA",
            "ESCALADOR", "SOMNIFERO", "LLAVE", "BRUJULA", "ESCUDO"})
    void creaLosDiezContenidosSinCompartirInstancias(String tipo) {
        Catalogo<Aplicable> catalogo = CatalogosDeContenidos.crearContenidos(PARAMETROS);
        Aplicable primero = catalogo.crear(tipo);
        assertEquals(tipo, primero.tipo());
        assertNotSame(primero, catalogo.crear(tipo));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ZAPATOS_DE_AGUA", "ESCALADOR", "SOMNIFERO", "LLAVE", "BRUJULA", "ESCUDO"})
    void reconstruyeUnidadesDeMochilaPorIdYCantidad(String id) {
        Catalogo<Usable> catalogo = CatalogosDeContenidos.crearUsables(PARAMETROS);
        var partida = PartidasDeContenidos.partida();
        Usable primero = catalogo.crear(id);
        Usable segundo = catalogo.crear(id);
        assertEquals(id, primero.id());
        assertNotSame(primero, segundo);
        partida.mochila().agregar(primero);
        partida.mochila().agregar(segundo);

        new AdministradorDePartidaDeMazmorra(partida)
                .jugar(ar.uba.fi.cb100.runtimeterror.datos.Comando.usar(id));

        assertEquals(1, partida.mochila().cantidad(id));
        assertEquals(1, partida.pasoActual());
    }

    @ParameterizedTest
    @ValueSource(strings = {"PUNTOS", "TRAMPA", "ENERGIA", "MAPA"})
    void elCatalogoDeMochilaNoIncluyeContenidosInmediatos(String tipo) {
        var catalogo = CatalogosDeContenidos.crearUsables(PARAMETROS);
        assertThrows(IllegalArgumentException.class, () -> catalogo.crear(tipo));
    }

    @Test
    void conservaLosParametrosRecibidos() {
        var catalogo = CatalogosDeContenidos.crearContenidos(PARAMETROS);
        assertEquals(30, assertInstanceOf(Energia.class, catalogo.crear("ENERGIA")).getCantidad());
        assertEquals(15, assertInstanceOf(Trampa.class, catalogo.crear("TRAMPA")).getDanio());
        assertEquals(2, assertInstanceOf(ZapatoDeAgua.class,
                catalogo.crear("ZAPATOS_DE_AGUA")).getCostoPiso());
        assertEquals(7, assertInstanceOf(Escalador.class, catalogo.crear("ESCALADOR")).getDuracion());
        assertEquals(4, assertInstanceOf(Somnifero.class, catalogo.crear("SOMNIFERO")).getDuracion());
    }

    @Test
    void laLlaveReconstruidaUsaElContextoActual() {
        var partida = PartidasDeContenidos.partida();
        var origen = partida.planoActual().ubicacionDe(new Posicion(3, 4));
        var destino = partida.planoActual().ubicacionDe(new Posicion(5, 5));
        Pasillo pasillo = new Pasillo(1, new Conexion(origen, destino), false);
        partida.planoActual().poner(origen.posicion(), pasillo);

        CatalogosDeContenidos.crearUsables(PARAMETROS).crear("LLAVE").usar(partida);

        assertTrue(pasillo.estaAbierto());
    }

    @Test
    void rechazaDependenciasNulas() {
        assertThrows(IllegalArgumentException.class,
                () -> CatalogosDeContenidos.crearContenidos(null));
        assertThrows(IllegalArgumentException.class,
                () -> CatalogosDeContenidos.crearUsables(null));
    }
}
