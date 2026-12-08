package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import static org.junit.jupiter.api.Assertions.*;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.funcional.AdministradorDePartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.funcional.CatalogosDeContenidos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ContenidosIntegracionTest {
    @ParameterizedTest
    @CsvSource({"PUNTOS,99,false", "TRAMPA,84,false", "ENERGIA,100,false", "MAPA,99,false",
            "ZAPATOS_DE_AGUA,99,true", "ESCALADOR,99,true", "SOMNIFERO,99,true",
            "LLAVE,99,true", "BRUJULA,99,true", "ESCUDO,99,true"})
    void elMotorAbreCadaContenidoUnaSolaVez(String tipo, int energia, boolean guardable) {
        var partida = PartidasDeContenidos.partida();
        var parametros = new ParametrosDeContenidos(1, 30, 15, 7, 4);
        var catalogo = CatalogosDeContenidos.crearContenidos(parametros);
        Posicion destino = new Posicion(3, 4);
        partida.planoActual().cofres().poner(destino, new Cofre(catalogo.crear(tipo)));
        var administrador = new AdministradorDePartidaDeMazmorra(partida);

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertNull(partida.planoActual().cofres().en(destino));
        assertEquals(energia, partida.heroe().getEnergia());
        assertEquals(1, partida.puntaje().cofresAbiertos());
        assertEquals(100 + energia * 2, partida.puntaje().total());
        assertEquals(guardable ? 1 : 0, partida.mochila().cantidad(tipo));
        assertTrue(partida.heroe().getEfectos().isEmpty());
        assertTrue(partida.agenda().estaVacia());

        administrador.jugar(Comando.mover(Direccion.IZQUIERDA));
        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(1, partida.puntaje().cofresAbiertos());
        assertEquals(energia - 2, partida.heroe().getEnergia());
        assertEquals(guardable ? 1 : 0, partida.mochila().cantidad(tipo));
    }

    @Test
    void losZapatosVencenTrasVeintePasosContandoTambienEsperar() {
        var partida = PartidasDeContenidos.partida();
        new ZapatoDeAgua(1).aplicar(partida);
        var administrador = new AdministradorDePartidaDeMazmorra(partida);
        administrador.jugar(Comando.usar("ZAPATOS_DE_AGUA"));
        var efecto = partida.heroe().getEfectos().getFirst();
        assertEquals(20, partida.pasosRestantes(efecto));
        assertEquals(21, partida.agenda().pasoEnQueSeQuita(efecto));

        for (int paso = 0; paso < 19; paso++) administrador.jugar(Comando.esperar());

        assertEquals(1, partida.pasosRestantes(efecto));
        assertEquals(1, partida.heroe().costoEnAgua(9));
        administrador.jugar(Comando.esperar());
        assertTrue(partida.heroe().getEfectos().isEmpty());
        assertEquals(9, partida.heroe().costoEnAgua(9));
        assertFalse(partida.mochila().tiene("ZAPATOS_DE_AGUA"));
    }

    @Test
    void alVencerElEscaladorElMotorBajaAlHeroeDeLaPared() {
        var partida = PartidasDeContenidos.partida();
        Posicion pared = new Posicion(3, 4);
        partida.planoActual().poner(pared, new Pared(1));
        new Escalador(2).aplicar(partida);
        var administrador = new AdministradorDePartidaDeMazmorra(partida);
        administrador.jugar(Comando.usar("ESCALADOR"));
        administrador.jugar(Comando.mover(Direccion.DERECHA));
        assertEquals(pared, partida.ubicacionHeroe().posicion());
        assertTrue(partida.heroe().atraviesaParedes());

        administrador.jugar(Comando.esperar());

        assertFalse(partida.heroe().atraviesaParedes());
        assertNotEquals(pared, partida.ubicacionHeroe().posicion());
        assertEquals(89, partida.heroe().getEnergia());
        assertTrue(partida.heroe().getEfectos().isEmpty());
    }
}
