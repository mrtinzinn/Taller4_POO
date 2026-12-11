package logica;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import dominio.Audio;
import dominio.Cancion;
import dominio.Playlist;
import patrones.AudioFactory;

public class SistemaImp implements Sistema {

    private static SistemaImp instancia;

    private ArrayList<Audio> biblioteca;
    private ArrayList<Playlist> playlists;
    private Reproductor reproductor;

    private SistemaImp() {

        biblioteca = new ArrayList<Audio>();
        playlists = new ArrayList<Playlist>();
        reproductor = new Reproductor();

    }

    public static SistemaImp getInstancia() {

        if (instancia == null) {
            instancia = new SistemaImp();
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
    public Reproductor getReproductor() {
        return reproductor;
    }

    @Override
    public void cargarBiblioteca(String ruta) {

        try (BufferedReader br = new BufferedReader(
                new FileReader(ruta))) {

            biblioteca.clear();

            String linea;

            while ((linea = br.readLine()) != null) {

                if (linea.isBlank()) {
                    continue;
                }

                try {

                    Audio audio = AudioFactory.crearAudio(linea);

                    if (audio != null) {
                        biblioteca.add(audio);
                    } else {
                        System.out.println("Linea invalida: " + linea);
                    }

                } catch (NumberFormatException e) {

                    System.out.println("Numero de episodio invalido: "
                            + linea);
                }
            }

        } catch (IOException e) {

            System.out.println("Error al cargar la biblioteca: "
                    + e.getMessage());
        }
    }

    @Override
    public void crearPlaylist(String nombre) {

        if (buscarPlaylist(nombre) == null) {

            Playlist playlist = new Playlist(nombre);

            playlists.add(playlist);
        }
    }

    @Override
    public Playlist buscarPlaylist(String nombre) {

        for (Playlist playlist : playlists) {

            if (playlist.getNombre().equalsIgnoreCase(nombre)) {

                return playlist;
            }
        }

        return null;
    }

    @Override
    public void agregarCancionPlaylist(String nombrePlaylist,
            Cancion cancion) {

        Playlist playlist = buscarPlaylist(nombrePlaylist);

        if (playlist != null) {

            playlist.agregarCancion(cancion);
        }
    }

    @Override
    public ArrayList<Audio> buscarAudios(String texto) {

        ArrayList<Audio> resultados = new ArrayList<Audio>();

        texto = texto.toLowerCase().trim();

        for (Audio audio : biblioteca) {

            boolean coincide = audio.getTitulo()
                    .toLowerCase().contains(texto);

            if (audio instanceof Cancion) {

                Cancion cancion = (Cancion) audio;

                coincide = coincide
                        || cancion.getArtista().toLowerCase().contains(texto)
                        || cancion.getGenero().toLowerCase().contains(texto);
            }

            if (coincide) {
                resultados.add(audio);
            }
        }

        return resultados;
    }
}