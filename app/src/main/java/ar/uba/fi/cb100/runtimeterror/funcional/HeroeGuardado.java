package ar.uba.fi.cb100.runtimeterror.funcional;

import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;

/**
 * El bloque "heroe" del archivo de una partida guardada: solo datos simples que Gson sabe escribir.
 * Los efectos van por su tipo(), porque Gson no sabría qué clase crear a partir de la interfaz Efecto.
 *
 * @param nombre        nombre del héroe
 * @param energiaMaxima tope de energía (la energía inicial de la partida)
 * @param energia       energía actual
 * @param efectos       tipo() de cada efecto activo, en el orden en que se agregaron
 */
record HeroeGuardado(String nombre, int energiaMaxima, int energia, List<String> efectos) {

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia los datos del héroe, listos para escribir en el JSON.
     * @param heroe el héroe de la partida
     * @return el héroe como datos simples
     */
    static HeroeGuardado de(Heroe heroe) {
        List<String> efectos = new ArrayList<>();
        for (Efecto efecto : heroe.getEfectos()) {
            efectos.add(efecto.tipo());
        }
        return new HeroeGuardado(heroe.getNombre(), heroe.getEnergiaMaxima(), heroe.getEnergia(), efectos);
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de de: crea el héroe con su nombre, su tope y su energía actual,
     * y le vuelve a poner sus efectos, cada uno creado nuevo con el Catalogo de efectos.
     * Van en el mismo orden en que se guardaron: así un evento de la agenda puede apuntar a un
     * efecto por su posición en la lista.
     * @param efectos el Catalogo de efectos (CatalogoDeEfectos)
     * @return el héroe con sus efectos activos
     */
    Heroe crearHeroe(Catalogo<Efecto> efectos) {
        Heroe heroe = new Heroe(nombre, energiaMaxima, energia);
        for (String tipo : this.efectos) {
            heroe.agregarEfecto(efectos.crear(tipo));
        }
        return heroe;
    }
}
