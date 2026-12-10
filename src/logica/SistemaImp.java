package logica;

import java.util.ArrayList;

import dominio.Audio;
import dominio.Playlist;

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
	
}
