package patrones;

import java.util.List;
import dominio.Audio;

/**
 * Implementa el modo de reproducción que conserva el orden recibido.
 */

public class ModoNormal implements ModoReproduccion {

	/**
     * Mantiene intacto el orden de la lista.
     *
     * @param audios Lista de audios cuyo orden se conserva.
     */
	
    @Override
    public void ordenar(List<Audio> audios) {

        // Mantener el orden recibido.
    }
}