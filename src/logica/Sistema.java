package logica;

import java.util.ArrayList;
import dominio.Audio;
import dominio.Playlist;

public interface Sistema {

    void cargarBiblioteca(String ruta);

    ArrayList<Audio> getBiblioteca();

    ArrayList<Playlist> getPlaylists();

}