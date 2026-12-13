package patrones;

import dominio.Cancion;
import dominio.EpisodioPodcast;

/**
 * Define las operaciones del patrón Visitor para los dos tipos de audio del sistema.
 */

public interface AudioVisitor {

	/**
     * Define el procesamiento de una canción.
     *
     * @param cancion Canción visitada.
     */
	
	
    void visitar(Cancion cancion);

    /**
     * Define el procesamiento de un episodio de podcast.
     *
     * @param episodio Episodio visitado.
     */
    
    void visitar(EpisodioPodcast episodio);
}