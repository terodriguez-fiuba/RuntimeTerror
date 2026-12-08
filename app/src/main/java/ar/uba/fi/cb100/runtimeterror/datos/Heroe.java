package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Jugador;

import java.util.ArrayList;
import java.util.List;

/**
 * El personaje que maneja quien juega. Tiene energía, que gasta al moverse y pierde con los golpes,
 * y una lista de efectos activos (por ejemplo, AguaComoPiso o Escudo) que cambian sus reglas
 * sin que el héroe necesite saber qué hace cada uno.
 *
 * Es un Jugador (el nombre y las partidas ganadas los guarda Jugador). No sabe dónde está:
 * su ubicación la guarda la PartidaDeMazmorra.
 */
public class Heroe extends Jugador implements CeldeableDeMazmorra {
//ATRIBUTOS -----------------------------------------------------------------------------------------------

    private final int energiaMaxima;
    private int energia;
    private final List<Efecto> efectos;

//CONSTRUCTORES -------------------------------------------------------------------------------------------

    /**
     * Pre: nombre no es null ni está en blanco y energiaInicial es mayor que 0.
     * Post: el héroe queda con esa energía y sin ningún efecto activo.
     *       La energía inicial es también el tope: nunca puede tener más que eso.
     */
    public Heroe(String nombre, int energiaInicial) {
        this(nombre, energiaInicial, energiaInicial);
    }

    /**
     * Para retomar una partida guardada: el héroe vuelve con la energía que tenía, pero su tope
     * sigue siendo el de la configuración. Si se usara el otro constructor con la energía actual
     * (por ejemplo 72), el tope quedaría en 72 y ya no podría recuperar hasta 100.
     *
     * Pre: nombre no es null ni está en blanco, energiaMaxima es mayor que 0 y energia está
     *      entre 0 y energiaMaxima.
     * Post: el héroe queda con esa energía, ese tope y sin ningún efecto activo
     *       (los efectos los vuelve a agregar quien carga la partida).
     */
    public Heroe(String nombre, int energiaMaxima, int energia) {
        super(nombre);
        ValidacionesUtiles.esMayorQueCero(energiaMaxima, "energiaMaxima");
        ValidacionesUtiles.validarRango(energia, 0, energiaMaxima, "energia");
        this.energiaMaxima = energiaMaxima;
        this.energia = energia;
        this.efectos = new ArrayList<>();
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------

    /**
     * Post: devuelve true si al héroe le queda energía (si llegó a 0, la partida está perdida).
     */
    public boolean estaVivo() {
        return energia > 0;
    }

    /**
     * Pre: cantidad es mayor o igual a 0.
     * Post: le resta cantidad a la energía; si no alcanza, la energía queda en 0 (nunca negativa).
     */
    public void gastarEnergia(int cantidad) {
        ValidacionesUtiles.validarFalso(cantidad < 0, "La cantidad a gastar no puede ser negativa.");
        energia = Math.max(0, energia - cantidad);
    }

    /**
     * Pre: cantidad es mayor o igual a 0.
     * Post: le suma cantidad a la energía, sin pasar de la energía inicial (el tope).
     *
     * Decisión (Mili, 04/11/2026): la energía nunca supera la energía inicial. Con la configuración
     * actual el tope es 100: si el héroe tiene 90 y recupera 30, queda en 100. El tope no está fijo
     * en el código: sale de la energía inicial de configuracion.json. Lo usa el cofre de Energía (Manu).
     */
    public void recuperarEnergia(int cantidad) {
        ValidacionesUtiles.validarFalso(cantidad < 0, "La cantidad a recuperar no puede ser negativa.");
        energia = Math.min(energiaMaxima, energia + cantidad);
    }

    /**
     * Pre: efecto no es null.
     * Post: el efecto queda activo hasta que alguien lo quite (la agenda o el propio héroe).
     */
    public void agregarEfecto(Efecto efecto) {
        ValidacionesUtiles.validarDistintoDeNull(efecto, "efecto");
        efectos.add(efecto);
    }

    /**
     * Post: si el efecto estaba activo, lo saca y devuelve true. Si no estaba, no hace nada
     *       y devuelve false.
     *
     * Decisión (Mili, 04/11/2026): quitar un efecto que no está no es un error. Puede pasar que la
     * agenda tenga programado un QuitarEfecto para un efecto que ya se gastó antes (por ejemplo, un
     * Escudo que absorbió un golpe), y eso no tiene que cortar la partida.
     */
    public boolean quitarEfecto(Efecto efecto) {
        return efectos.remove(efecto);
    }

    /**
     * Pre: base es el costo del agua sin efectos (sale de la configuración).
     * Post: devuelve lo que le cuesta al héroe pisar agua con sus efectos activos. No cobra nada:
     *       solo calcula. Cada efecto recibe el costo que viene acumulado y devuelve uno nuevo;
     *       los que no tienen que ver con el agua lo devuelven igual (método por defecto de Efecto).
     */
    public int costoEnAgua(int base) {
        ValidacionesUtiles.validarFalso(base < 0, "El costo base no puede ser negativo.");
        int costo = base;
        for (Efecto efecto : efectos) {
            costo = efecto.costoAgua(costo);
        }
        return costo;
    }

    /**
     * El héroe es el único que usa las escaleras y los pasillos: un pasillo cerrado lo frena.
     */
    @Override
    public boolean cruzaConexiones() {
        return true;
    }

    /**
     * Post: devuelve true si alguno de los efectos activos le permite atravesar paredes.
     *       Alcanza con uno: apenas lo encuentra, deja de buscar. Sin efectos, devuelve false.
     */
    @Override
    public boolean atraviesaParedes() {
        for (Efecto efecto : efectos) {
            if (efecto.atraviesaParedes()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Pre: danio es mayor o igual a 0.
     * Post: si algún efecto absorbe el golpe (el Escudo), se gasta ese efecto (sale de la lista)
     *       y la energía no cambia. Se gasta uno solo por golpe. Si ninguno lo absorbe, el héroe
     *       pierde danio de energía (sin bajar de 0).
     */
    public void recibirGolpe(int danio) {
        for (Efecto efecto : efectos) {
            if (efecto.absorbeGolpe()) {
                efectos.remove(efecto);
                return;   // cortar ya: seguir recorriendo la lista después de sacar algo da error
            }
        }
        gastarEnergia(danio);
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------

    /**
     * Post: devuelve la energía actual del héroe (nunca es negativa).
     */
    public int getEnergia() {
        return energia;
    }

    /**
     * Post: devuelve el tope de energía: recuperarEnergia nunca pasa de este número
     *       (hace falta para guardar la partida y retomarla con el mismo tope).
     */
    public int getEnergiaMaxima() {
        return energiaMaxima;
    }

    /**
     * Post: devuelve una copia de los efectos activos, en el orden en que se agregaron
     *       (para mostrarlos en pantalla y para guardar la partida).
     */
    public List<Efecto> getEfectos() {
        return new ArrayList<>(efectos);
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * Sigue usando el equals de {@link Jugador} (por nombre); acá solo se muestra
     * más que el nombre.
     */
    @Override
    public String toString() {
        return "Heroe[nombre=" + getNombre()
                + ", energia=" + energia + "/" + energiaMaxima
                + ", efectos=" + efectos + "]";
    }
}
