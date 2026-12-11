package logica;

import java.util.ArrayList;

import dominio.Audio;
import dominio.Cancion;
import dominio.Playlist;

public interface Sistema {

    void cargarBiblioteca(String ruta);

    ArrayList<Audio> getBiblioteca();

    ArrayList<Playlist> getPlaylists();

    void crearPlaylist(String nombre);

    Playlist buscarPlaylist(String nombre);

    void agregarCancionPlaylist(String nombrePlaylist, Cancion cancion);

    Reproductor getReproductor();
    
    ArrayList<Audio> buscarAudios(String texto);
}