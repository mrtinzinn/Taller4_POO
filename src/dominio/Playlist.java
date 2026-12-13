package dominio;
import java.util.ArrayList;

/**
 * Representa una lista de reproducción identificada por un nombre y compuesta por canciones.
 */

public class Playlist {
	
	private String nombre;
	private ArrayList<Cancion> canciones;
	
	/**
	 * Crea una lista de reproducción inicialmente vacía.
	 *
	 * @param nombre Nombre de la playlist.
	 */
	
	public Playlist(String nombre) {
		this.nombre = nombre;
		canciones = new ArrayList<Cancion>();
	}

	/**
	 * Consulta el nombre de la lista.
	 *
	 * @return Nombre de la playlist.
	 */
	
	public String getNombre() {
		return nombre;
	}

	/**
	 * Obtiene la colección de canciones de la lista.
	 *
	 * @return Lista de canciones almacenada.
	 */
	
	public ArrayList<Cancion> getCanciones() {
		return canciones;
	}
	
	/**
	 * Añade una canción al final de la colección.
	 *
	 * @param cancion Canción que se incorpora.
	 */
	
	public void agregarCancion(Cancion cancion) {
		canciones.add(cancion);
	}
	
	
}
