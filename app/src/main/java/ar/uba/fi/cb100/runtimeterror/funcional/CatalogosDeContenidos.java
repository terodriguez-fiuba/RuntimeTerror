package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Puntos;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Brujula;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Energia;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Escalador;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Escudo;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Llave;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Mapa;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.ParametrosDeContenidos;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Somnifero;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Trampa;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.ZapatoDeAgua;

/**
 * Arma los catálogos de los cofres y de los objetos que pueden ir a la mochila.
 * Cada fábrica crea un objeto nuevo: no se reutiliza un ejemplar de otra partida.
 */
public final class CatalogosDeContenidos {
    private CatalogosDeContenidos() { }

    /**
     * Pre: parametros no es null.
     * Post: devuelve un catálogo nuevo con los diez contenidos, incluido Puntos.
     *       Las cantidades, duraciones y el costo del piso salen de parametros.
     */
    public static Catalogo<Aplicable> crearContenidos(ParametrosDeContenidos parametros) {
        ValidacionesUtiles.validarDistintoDeNull(parametros, "parametros");
        Catalogo<Aplicable> catalogo = new Catalogo<>();
        catalogo.registrar("PUNTOS", Puntos::new);
        catalogo.registrar("ZAPATOS_DE_AGUA", () -> new ZapatoDeAgua(parametros.costoPiso()));
        catalogo.registrar("TRAMPA", () -> new Trampa(parametros.danioTrampa()));
        catalogo.registrar("ENERGIA", () -> new Energia(parametros.energiaRecuperada()));
        catalogo.registrar("LLAVE", Llave::new);
        catalogo.registrar("ESCALADOR", () -> new Escalador(parametros.pasosEscalador()));
        catalogo.registrar("SOMNIFERO", () -> new Somnifero(parametros.pasosSomnifero()));
        catalogo.registrar("BRUJULA", Brujula::new);
        catalogo.registrar("MAPA", Mapa::new);
        catalogo.registrar("ESCUDO", Escudo::new);
        return catalogo;
    }

    /**
     * Pre: parametros no es null.
     * Post: devuelve un catálogo nuevo con los seis objetos que van a la mochila,
     *       registrados por el mismo nombre que usan como id.
     *
     * Para cargar una cantidad, se crea y agrega una unidad por vez a la mochila.
     * No se llama a aplicar: cargar un objeto no debe volver a abrir un cofre.
     */
    public static Catalogo<Usable> crearUsables(ParametrosDeContenidos parametros) {
        ValidacionesUtiles.validarDistintoDeNull(parametros, "parametros");
        Catalogo<Usable> catalogo = new Catalogo<>();
        catalogo.registrar("ZAPATOS_DE_AGUA", () -> new ZapatoDeAgua(parametros.costoPiso()));
        catalogo.registrar("LLAVE", Llave::new);
        catalogo.registrar("ESCALADOR", () -> new Escalador(parametros.pasosEscalador()));
        catalogo.registrar("SOMNIFERO", () -> new Somnifero(parametros.pasosSomnifero()));
        catalogo.registrar("BRUJULA", Brujula::new);
        catalogo.registrar("ESCUDO", Escudo::new);
        return catalogo;
    }

}
