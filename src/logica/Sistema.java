package logica;

import java.util.ArrayList;

import dominio.Audio;
import dominio.Cancion;
import dominio.Playlist;

import patrones.WrappedVisitor;

/**
 * Define las operaciones de biblioteca, playlists, reproducción y estadísticas que ofrece el sistema a la interfaz gráfica.
 */

public interface Sistema {

	  /**
     * Carga los audios descritos en el archivo de biblioteca.
     *
     * @param ruta Ruta del archivo de texto.
     */
	
    void cargarBiblioteca(String ruta);

    /**
     * Consulta los audios de la biblioteca.
     *
     * @return Colección de audios.
     */
    
    ArrayList<Audio> getBiblioteca();

    /**
     * Consulta las listas de reproducción.
     *
     * @return Colección de playlists.
     */
    
    ArrayList<Playlist> getPlaylists();

    /**
     * Solicita crear una lista identificada por un nombre.
     *
     * @param nombre Nombre de la nueva playlist.
     */
    
    void crearPlaylist(String nombre);

    /**
     * Busca una lista por su nombre.
     *
     * @param nombre Nombre buscado.
     * @return Playlist encontrada o null si no existe.
     */
    
    Playlist buscarPlaylist(String nombre);

    /**
     * Añade una canción a una lista existente.
     *
     * @param nombrePlaylist Nombre de la playlist.
     * @param cancion Canción que se desea agregar.
     */
    
    void agregarCancionPlaylist(
            String nombrePlaylist, Cancion cancion);

    /**
     * Consulta el reproductor del sistema.
     *
     * @return Reproductor de audio.
     */
    
    Reproductor getReproductor();

    /**
     * Filtra los audios por título y, para canciones, artista o género.
     *
     * @param texto Texto de búsqueda.
     * @return Lista de coincidencias.
     */
    
    ArrayList<Audio> buscarAudios(String texto);

    /**
     * Solicita el cálculo de estadísticas de la biblioteca.
     *
     * @return Visitante con las estadísticas calculadas.
     */
    
    WrappedVisitor obtenerWrapped();
}