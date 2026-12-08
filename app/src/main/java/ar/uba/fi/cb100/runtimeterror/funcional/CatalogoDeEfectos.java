package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.AguaComoPiso;
import ar.uba.fi.cb100.runtimeterror.datos.AtraviesaParedes;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Escudo;

/**
 * Arma el catálogo de efectos con los identificadores que se guardan en la partida.
 * Las fábricas crean una instancia por activación, para que cada QuitarEfecto
 * pueda referirse a la misma instancia que se agrega al héroe.
 */
public final class CatalogoDeEfectos {

    private CatalogoDeEfectos() { }

    /**
     * Crea un catálogo independiente con los tres efectos del juego.
     *
     * <p>Al retomar, el costo debe ser el de la partida guardada. Este método
     * recibe ese dato: no lee ni modifica archivos de configuración.</p>
     *
     * @param costoPiso costo del piso que usará AguaComoPiso, mayor o igual a cero
     * @return catálogo con fábricas que producen efectos nuevos en cada llamada
     * @throws IllegalArgumentException si el costo del piso es negativo
     */
    public static Catalogo<Efecto> crear(int costoPiso) {
        ValidacionesUtiles.validarFalso(costoPiso < 0, "El costo del piso no puede ser negativo.");

        Catalogo<Efecto> catalogo = new Catalogo<>();
        catalogo.registrar("ZAPATOS_DE_AGUA", () -> new AguaComoPiso(costoPiso));
        catalogo.registrar("ESCALADOR", AtraviesaParedes::new);
        catalogo.registrar("ESCUDO", Escudo::new);
        return catalogo;
    }
}
