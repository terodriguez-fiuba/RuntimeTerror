package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;

/**
 * Lee las teclas del jugador desde la consola y las traduce a comandos.
 * Solo lee: lo que se muestra antes de pedir la tecla (plano, energía, bitácora)
 * lo imprime VistaBmp.
 */
class TecladoPorConsola {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final String TECLA_USAR = "u";
    private static final String TEXTO_PEDIR_TECLA =
            "Comando (w a s d mover, u usar, e esperar, g guardar, q salir): ";

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Scanner teclado;
    private final Map<String, Comando> comandos;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea el teclado sobre System.in, con el comando de cada tecla.
     */
    TecladoPorConsola() {
        this.teclado = new Scanner(System.in);
        this.comandos = new HashMap<>();
        cargarComandos();
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Pide una tecla y la traduce a un comando. Si la tecla no sirve, avisa y vuelve a pedir:
     * así nunca devuelve null.
     * @param mochila la mochila del héroe, para elegir qué objeto usar con la tecla u
     * @return el comando que eligió el jugador
     */
    Comando leerComando(Mochila mochila) {
        ValidacionesUtiles.validarDistintoDeNull(mochila, "mochila");

        Comando comando = null;
        while (comando == null) {
            System.out.print(TEXTO_PEDIR_TECLA);
            String tecla = teclado.nextLine().trim().toLowerCase();

            if (tecla.equals(TECLA_USAR)) {
                comando = pedirObjeto(mochila);
            } else {
                comando = comandos.get(tecla);
                if (comando == null) {
                    System.out.println("Tecla no válida: " + tecla);
                }
            }
        }
        return comando;
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Carga el comando de cada tecla fija. La tecla de usar no va acá porque pide un objeto.
     */
    private void cargarComandos() {
        comandos.put("w", Comando.mover(Direccion.ARRIBA));
        comandos.put("s", Comando.mover(Direccion.ABAJO));
        comandos.put("a", Comando.mover(Direccion.IZQUIERDA));
        comandos.put("d", Comando.mover(Direccion.DERECHA));
        comandos.put("e", Comando.esperar());
        comandos.put("g", Comando.guardar());
        comandos.put("q", Comando.salir());
        // Los trucos: en la consola no hay Ctrl, así que van con "!" adelante.
        comandos.put("!e", Comando.trucoDeEnergia());
        comandos.put("!m", Comando.trucoDeMonstruos());
        comandos.put("!f", Comando.trucoDeAgua());
    }

    /**
     * Muestra los objetos de la mochila y pide cuál usar.
     * @param mochila la mochila del héroe
     * @return comando para usar el objeto elegido, o null si la mochila está vacía o no se eligió ninguno
     */
    private Comando pedirObjeto(Mochila mochila) {
        if (mochila.estaVacia()) {
            System.out.println("La mochila está vacía.");
            return null;
        }

        System.out.println("Mochila: " + mochila.ids());
        System.out.print("Objeto a usar (Enter para cancelar): ");
        String id = teclado.nextLine().trim();

        // Comando.usar no acepta un id vacío: sin elección no hay comando.
        if (id.isBlank()) {
            return null;
        }
        return Comando.usar(id);
    }
}
