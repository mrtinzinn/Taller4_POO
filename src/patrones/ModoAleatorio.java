package patrones;

import java.util.List;
import java.util.Collections;
import dominio.Audio;

/**
 * Implementa una estrategia que mezcla el orden de los audios.
 */

public class ModoAleatorio implements ModoReproduccion {

	/**
     * Reordena aleatoriamente los elementos de la lista.
     *
     * @param audios Lista de audios que se mezclará.
     */
	
    @Override
    public void ordenar(List<Audio> audios) {

        Collections.shuffle(audios);
    }
}