package logica;

import java.util.ArrayList;

import dominio.Audio;
import dominio.Playlist;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import patrones.AudioFactory;

public class SistemaImp implements Sistema{
	
	private static SistemaImp instancia;
	
	private ArrayList<Audio> biblioteca;
    private ArrayList<Playlist> playlists;

	private SistemaImp() {
		biblioteca = new ArrayList<Audio>();
		playlists = new ArrayList<Playlist>();
	}
	
	public static SistemaImp getInstancia(){
		if (instancia == null) {
			instancia = new SistemaImp();
			return instancia;
		}
		return instancia;
	}
	
	@Override
	public ArrayList<Audio> getBiblioteca() {
	    return biblioteca;
	}

	@Override
	public ArrayList<Playlist> getPlaylists() {
	    return playlists;
	}

	@Override
	public void cargarBiblioteca(String ruta) {

	    try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {

	        String linea;

	        while ((linea = br.readLine()) != null) {

	            // Crear el Audio utilizando AudioFactory.

	            // Si el Audio no es null, agregarlo a biblioteca.

	        }

	    } catch (IOException e) {
	        System.out.println("Error al cargar la biblioteca.");
	    }
	}
	
}
