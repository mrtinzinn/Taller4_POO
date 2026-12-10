package dominio;
import java.util.ArrayList;


public class Playlist {
	
	private String nombre;
	private ArrayList<Cancion> canciones;
	
	public Playlist(String nombre) {
		this.nombre = nombre;
		canciones = new ArrayList<Cancion>();
	}

	public String getNombre() {
		return nombre;
	}

	public ArrayList<Cancion> getCanciones() {
		return canciones;
	}
	
	public void agregarCancion(Cancion cancion) {
		canciones.add(cancion);
	}
	
	
}
