package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Cazador;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Dormilon;
import ar.uba.fi.cb100.runtimeterror.datos.Errante;
import ar.uba.fi.cb100.runtimeterror.datos.Guardian;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Ladron;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeCofres;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.ParametrosDeContenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

import java.util.function.Function;
import java.util.Random;

/**
 * Arma las partidas: una nueva (con el generador, el validador, las celdas y
 * los catálogos de monstruos y cofres) o la guardada.
 *
 * <p>Es la única clase que conoce las clases concretas del juego (qué
 * generador, qué monstruos, qué cofres): el resto trabaja con interfaces. Antes
 * esto estaba en Main; el profe pidió sacarlo de ahí ("eso es de una fábrica").</p>
 */
public class FabricaDePartidas {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Configuracion configuracion;
    /**
     * Los de la configuración, pero con el piso en 0: el cansancio ({@link Desgaste})
     * reemplaza al costo de caminar. El agua y la lava cuestan lo mismo. También lo usan
     * las celdas que cuestan como el piso (salida, escaleras) y el agua con zapatos.
     */
    private final Costos costos;
    /** Los mismos para la partida nueva y para la cargada: un Escalador guardado vuelve con la misma duración. */
    private final ParametrosDeContenidos parametros;
    private final RepositorioDePartidas repositorioDePartidas;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @param configuracion la leída de configuracion.json
     */
    public FabricaDePartidas(Configuracion configuracion) {
        ValidacionesUtiles.validarDistintoDeNull(configuracion, "configuracion");
        this.configuracion = configuracion;
        this.costos = new Costos(0, configuracion.costos().agua(), configuracion.costos().lava());
        // Lo que hace cada cofre sale de configuracion.json (bloque "cofres").
        ParametrosDeCofres cofres = configuracion.cofres();
        this.parametros = new ParametrosDeContenidos(costos.piso(), cofres.energiaRecuperada(),
                cofres.danioTrampa(), cofres.pasosEscalador(), cofres.pasosSomnifero());
        // Al cargar, el repositorio arma los catálogos con el Random guardado: por eso recibe las recetas.
        this.repositorioDePartidas = new RepositorioDePartidas(
                costos, this::catalogoDeMonstruos,
                azar -> CatalogosDeContenidos.crearContenidos(parametros),
                CatalogosDeContenidos.crearUsables(parametros));
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * @return el repositorio que guarda y carga las partidas con los mismos catálogos que usa la fábrica
     */
    public RepositorioDePartidas repositorioDePartidas() {
        return repositorioDePartidas;
    }

    /**
     * Las reglas para jugar esa partida, con el cansancio de su dificultad.
     */
    public AdministradorDePartidaDeMazmorra administrador(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        return new AdministradorDePartidaDeMazmorra(partida, desgaste(partida.getDificultad()));
    }

    /**
     * Qué carrera se juega: la guardada si se retoma, la de 10 niveles si se eligió el
     * modo carrera, o una partida suelta. Si la guardada no se puede leer, una partida
     * suelta (la partida nueva avisa en la bitácora que no se pudo retomar).
     */
    public Carrera carrera(boolean retomar, boolean modoCarrera, Dificultad dificultad, String ruta) {
        if (retomar) {
            try {
                return repositorioDePartidas.cargarCarrera(ruta);
            } catch (RuntimeException error) {
                return Carrera.deUnaPartida(dificultad);
            }
        }
        return modoCarrera ? Carrera.completa() : Carrera.deUnaPartida(dificultad);
    }

    /**
     * Cómo se arma cada nivel nuevo de una carrera: una mazmorra nueva de esa
     * dificultad, con el mismo nombre y la energía llena.
     */
    public Function<Dificultad, AdministradorDePartidaDeMazmorra> proximosNiveles(String nombre) {
        return dificultad -> administrador(nueva(dificultad, nombre));
    }

    /**
     * @return cada cuántos movimientos se cansa el héroe en esa dificultad
     */
    public Desgaste desgaste(Dificultad dificultad) {
        return configuracion.cansancioPara(dificultad);
    }

    /**
     * La partida guardada si se pidió retomarla; si no, o si no se puede cargar, una nueva.
     *
     * @param retomar    si se eligió retomar la partida guardada
     * @param ruta       dónde está la partida guardada
     * @param dificultad la de la partida nueva
     * @param nombre     el del héroe de la partida nueva
     * @return la partida para jugar. Si no se pudo retomar, la nueva lo avisa en la bitácora.
     */
    public PartidaDeMazmorra partida(boolean retomar, String ruta, Dificultad dificultad, String nombre) {
        if (!retomar) {
            return nueva(dificultad, nombre);
        }
        try {
            return repositorioDePartidas.cargar(ruta);
        } catch (RuntimeException error) {
            PartidaDeMazmorra nueva = nueva(dificultad, nombre);
            nueva.bitacora().anotar("No se pudo retomar la partida guardada (" + error.getMessage()
                    + "). Arrancó una nueva.");
            return nueva;
        }
    }

    /**
     * Arma una mazmorra nueva con el generador y pone al héroe en la entrada
     * del primer plano (tablero 0, piso 0).
     */
    public PartidaDeMazmorra nueva(Dificultad dificultad, String nombre) {
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");
        Random random = crearRandom();

        // Intercambio (semana 7): esta es la única línea que cambia para usar el generador de otro grupo.
        GeneradorDeLaberinto generador = new GeneradorRuntimeTerror();

        ConstructorDeMazmorra constructor = new ConstructorDeMazmorra(
                new ClienteDeGenerador(generador),
                new ValidadorDePlanos(),
                new FabricaDeCeldas(costos),
                catalogoDeMonstruos(random),
                CatalogosDeContenidos.crearContenidos(parametros),
                random);
        Mazmorra mazmorra = constructor.construir(dificultad, configuracion.para(dificultad));

        Plano primero = mazmorra.plano(0, 0);
        Posicion entrada = primero.getEntrada();
        return PartidaDeMazmorra.nueva(
                new Heroe(nombre, configuracion.energiaInicial()),
                dificultad, mazmorra, primero.ubicacionDe(entrada), new Mochila(), random);
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Con semilla, la partida se repite igual; sin semilla ({@code null}), cada partida es distinta.
     */
    private Random crearRandom() {
        if (configuracion.semilla() == null) {
            return new Random();
        }
        return new Random(configuracion.semilla());
    }

    /**
     * Los 5 tipos de monstruo que se sortean para cada M.
     *
     * <p>Cada nombre es el mismo que devuelve el {@code tipo()} del monstruo:
     * así, al cargar una partida guardada, se lo puede volver a crear desde
     * este catálogo. Los que se mueven al azar comparten el {@code random} de la
     * semilla, para que la partida se pueda repetir igual. El radio del Guardián sale de
     * configuracion.json (bloque "monstruos").</p>
     */
    private Catalogo<Monstruo> catalogoDeMonstruos(Random random) {
        int radioDelGuardian = configuracion.monstruos().radioGuardian();
        Catalogo<Monstruo> catalogo = new Catalogo<>();
        catalogo.registrar("ERRANTE", () -> new Errante(random));
        catalogo.registrar("CAZADOR", Cazador::new);
        catalogo.registrar("DORMILON", Dormilon::new);
        catalogo.registrar("LADRON", Ladron::new);
        // El Guardián patrulla alrededor de la posición donde el constructor lo agrega al plano.
        catalogo.registrar("GUARDIAN", () -> new Guardian(radioDelGuardian, random));
        return catalogo;
    }
}
