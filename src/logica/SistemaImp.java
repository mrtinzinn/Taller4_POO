package logica;

import java.util.ArrayList;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import dominio.Audio;
import dominio.Cancion;
import dominio.Playlist;

import patrones.AudioFactory;
import patrones.WrappedVisitor;

/**
 * Implementa las operaciones del sistema y aplica Singleton para mantener una instancia compartida.
 */

public class SistemaImp implements Sistema {

    private static SistemaImp instancia;

    private ArrayList<Audio> biblioteca;

    private ArrayList<Playlist> playlists;

    private Reproductor reproductor;

    /**
     * Inicializa las colecciones y el reproductor; su acceso privado impide construir instancias desde fuera de la clase.
     */

    private SistemaImp() {

        biblioteca = new ArrayList<Audio>();

        playlists = new ArrayList<Playlist>();

        reproductor = new Reproductor();
    }

    /**
     * Obtiene la instancia compartida, creándola si aún no existe.
     *
     * @return Instancia del sistema.
     */

    public static SistemaImp getInstancia() {

        if (instancia == null) {

            instancia = new SistemaImp();
        }

        return instancia;
    }

    /**
     * Lee el archivo de texto, omite líneas vacías y crea los audios mediante AudioFactory.
     *
     * @param ruta Ruta del archivo de biblioteca.
     */

    @Override
    public void cargarBiblioteca(String ruta) {

        try (BufferedReader br =
                new BufferedReader(new FileReader(ruta))) {

            biblioteca.clear();

            String linea;

            while ((linea = br.readLine()) != null) {

                if (linea.trim().isEmpty()) {

                    continue;
                }

                try {

                    Audio audio = AudioFactory.crearAudio(linea);

                    if (audio != null) {

                        biblioteca.add(audio);
                    }

                } catch (NumberFormatException e) {

                    System.out.println("Linea incorrecta: "
                            + linea);
                }
            }

        } catch (IOException e) {

            System.out.println("Error al cargar biblioteca: "
                    + e.getMessage());
        }
    }

    /**
     * Consulta la colección de audios cargados.
     *
     * @return Lista de audios almacenada.
     */
    
    @Override
    public ArrayList<Audio> getBiblioteca() {

        return biblioteca;
    }

    /**
     * Consulta las listas de reproducción creadas.
     *
     * @return Lista de playlists almacenada.
     */

    
    @Override
    public ArrayList<Playlist> getPlaylists() {

        return playlists;
    }

    /**
     * Crea una playlist si el nombre es válido y no está repetido.
     *
     * @param nombre Nombre de la nueva playlist.
     */

    @Override
    public void crearPlaylist(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {

            return;
        }

        nombre = nombre.trim();

        if (buscarPlaylist(nombre) == null) {

            Playlist playlist = new Playlist(nombre);

            playlists.add(playlist);
        }
    }

    /**
     * Busca una playlist sin distinguir mayúsculas y minúsculas.
     *
     * @param nombre Nombre de la playlist buscada.
     * @return Playlist encontrada o null si no existe.
     */

    @Override
    public Playlist buscarPlaylist(String nombre) {

        for (Playlist playlist : playlists) {

            if (playlist.getNombre().equalsIgnoreCase(nombre)) {

                return playlist;
            }
        }

        return null;
    }

    /**
     * Añade una canción no nula a una playlist existente.
     *
     * @param nombrePlaylist Nombre de la playlist.
     * @param cancion Canción que se incorpora.
     */

    @Override
    public void agregarCancionPlaylist(
            String nombrePlaylist, Cancion cancion) {

        Playlist playlist = buscarPlaylist(nombrePlaylist);

        if (playlist != null && cancion != null) {

            playlist.agregarCancion(cancion);
        }
    }

    /**
     * Consulta el reproductor compartido por los paneles.
     *
     * @return Reproductor del sistema.
     */

    @Override
    public Reproductor getReproductor() {

        return reproductor;
    }

    /**
     * Filtra por título y, en canciones, por artista o género, sin distinguir mayúsculas y minúsculas.
     *
     * @param texto Texto que se busca.
     * @return Lista de audios coincidentes.
     */

    @Override
    public ArrayList<Audio> buscarAudios(String texto) {

        ArrayList<Audio> resultados =
                new ArrayList<Audio>();

        if (texto == null) {

            texto = "";
        }

        texto = texto.toLowerCase().trim();

        for (Audio audio : biblioteca) {

            boolean coincide = audio.getTitulo()
                    .toLowerCase().contains(texto);

            if (audio instanceof Cancion) {

                Cancion cancion = (Cancion) audio;

                coincide = coincide

                        || cancion.getArtista()
                        .toLowerCase().contains(texto)

                        || cancion.getGenero()
                        .toLowerCase().contains(texto);
            }

            if (coincide) {

                resultados.add(audio);
            }
        }

        return resultados;
    }

    /**
     * Actualiza el tiempo de escucha y recorre la biblioteca con un visitante nuevo.
     *
     * @return Visitante con las estadísticas calculadas.
     */

    @Override
    public WrappedVisitor obtenerWrapped() {

        // Actualizar tiempo de la cancion actual

        reproductor.actualizarTiempoReproducido();

        // Crear un visitante nuevo

        WrappedVisitor visitor = new WrappedVisitor();

        // Recorrer toda la biblioteca

        for (Audio audio : biblioteca) {

            audio.aceptar(visitor);
        }

        return visitor;
    }
}