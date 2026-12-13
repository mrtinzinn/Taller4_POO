package patrones;

import java.util.List;
import dominio.Audio;

/**
 * Define la estrategia de ordenamiento de una colección de audios.
 */

public interface ModoReproduccion {

	 /**
     * Modifica el orden de los audios según la estrategia concreta.
     *
     * @param audios Lista de audios que se ordenará.
     */
	
    void ordenar(List<Audio> audios);
}