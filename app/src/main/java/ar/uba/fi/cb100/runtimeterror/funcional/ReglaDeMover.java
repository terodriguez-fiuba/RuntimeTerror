package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;

import static ar.uba.fi.cb100.runtimeterror.datos.Puntaje.PUNTOS_POR_COFRE;

/**
 * Mover al héroe una celda (pasos 1, 3, 4 y 5 del orden de un paso).
 *
 * <p>Es válido si la celda de al lado existe y el héroe la puede pisar. Si es
 * pared (y no tiene Escalador) o se sale del plano, no es válido: no se cobra
 * nada y no cuenta como paso.</p>
 *
 * <p>La validación es antes de que corra la agenda. Si en ese mismo paso se
 * termina el Escalador y el destino era una pared, el héroe igual llega ahí, y
 * después el administrador lo baja al piso más cercano y le resta energía
 * (ver {@code AdministradorDePartidaDeMazmorra}).</p>
 */
public class ReglaDeMover implements ReglaDeComando {

    private final Desgaste desgaste;

    /** Sin cansancio: moverse cuesta solo lo que cuesta el terreno. */
    public ReglaDeMover() {
        this(Desgaste.NINGUNO);
    }

    /**
     * @param desgaste cada cuántos movimientos el héroe pierde 1 de energía
     */
    public ReglaDeMover(Desgaste desgaste) {
        ValidacionesUtiles.validarDistintoDeNull(desgaste, "desgaste");
        this.desgaste = desgaste;
    }

    @Override
    public boolean esValida(Comando comando, PartidaDeMazmorra partida) {
        Posicion destino = destino(comando, partida);
        return destino != null
                && partida.planoActual().celdaEn(destino).admite(partida.heroe());
    }

    @Override
    public String explicarPorQueNo(Comando comando, PartidaDeMazmorra partida) {
        return "No se puede ir hacia " + comando.direccion() + ": hay una pared.";
    }

    @Override
    public void aplicar(Comando comando, PartidaDeMazmorra partida) {
        Heroe heroe = partida.heroe();
        Plano plano = partida.planoActual();
        Posicion destino = destino(comando, partida);
        CeldaDeMazmorra celda = plano.celdaEn(destino);

        // paso 3: cobrar, mover (queda visitada) y encontrarse con el monstruo que esté ahí
        heroe.gastarEnergia(celda.costoPara(heroe));
        cansar(heroe, partida);
        partida.moverHeroeA(plano.ubicacionDe(destino));
        Monstruo monstruo = plano.monstruos().en(destino);
        if (monstruo != null) {
            monstruo.encontrarseConHeroe(partida);
        }

        // paso 4: el cofre se abre, sale del plano, se cuenta y se avisa qué tenía
        Cofre cofre = plano.cofres().en(destino);
        if (cofre != null) {
            String tipo = cofre.getContenido().tipo();
            int energiaAntes = heroe.getEnergia();
            int enLaMochilaAntes = partida.mochila().cantidad(tipo);
            cofre.abrir(partida);
            plano.cofres().quitar(destino);
            partida.sumarCofreAbierto();
            partida.bitacora().anotar(avisoDeCofre(tipo, heroe.getEnergia() - energiaAntes,
                    partida.mochila().cantidad(tipo) > enLaMochilaAntes));
        }

        // paso 5: lo que hace la celda (salida, escalera, pasillo)
        celda.alEntrar(partida);
    }

    /**
     * Arma el aviso de un cofre abierto sin preguntar qué contenido era: se fija qué
     * cambió (la energía, la mochila) antes y después de abrirlo. Los objetos de la
     * mochila usan su tipo() como id(), por eso alcanza con contar ese id.
     *
     * @param tipo              el tipo() del contenido
     * @param cambioDeEnergia   energía después menos energía antes
     * @param fueALaMochila     si quedó una unidad más de ese tipo en la mochila
     * @return por ejemplo "Cofre: trampa (+100 puntos, -20 de energía)."
     */
    static String avisoDeCofre(String tipo, int cambioDeEnergia, boolean fueALaMochila) {
        StringBuilder aviso = new StringBuilder("Cofre: ").append(NombresLegibles.de(tipo))
                .append(" (+").append(PUNTOS_POR_COFRE).append(" puntos");
        if (cambioDeEnergia != 0) {
            aviso.append(cambioDeEnergia > 0 ? ", +" : ", ").append(cambioDeEnergia).append(" de energía");
        }
        aviso.append(")");
        if (fueALaMochila) {
            aviso.append(". Va a la mochila: Enter para usarlo");
        }
        return aviso.append(".").toString();
    }

    /**
     * Cuenta el movimiento y, si toca, le resta 1 de energía por cansancio (no lo absorbe el Escudo).
     */
    private void cansar(Heroe heroe, PartidaDeMazmorra partida) {
        if (desgaste.cansaEn(partida.contarMovimiento())) {
            heroe.gastarEnergia(Desgaste.ENERGIA_POR_CANSANCIO);
            partida.bitacora().anotar("Cansancio: -" + Desgaste.ENERGIA_POR_CANSANCIO + " de energía (cada "
                    + desgaste.movimientosPorEnergia() + " pasos).");
        }
    }

    /**
     * @return la celda de al lado en la dirección del comando, o null si se sale del plano
     */
    private Posicion destino(Comando comando, PartidaDeMazmorra partida) {
        return BuscadorDePiso.vecinaDentro(partida.planoActual(),
                partida.ubicacionHeroe().posicion(), comando.direccion());
    }
}
