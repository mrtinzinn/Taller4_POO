package patrones;

import dominio.Cancion;
import dominio.EpisodioPodcast;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Implementa Visitor para acumular tiempo de escucha y calcular las estadísticas de canciones, artistas y géneros.
 */

public class WrappedVisitor implements AudioVisitor {

    private long tiempoTotal;

    private Cancion masReproducida;
    private Cancion masSaltada;

    private LinkedHashMap<String, Integer> artistas;
    private LinkedHashMap<String, Integer> generos;

    /**
     * Inicializa los acumuladores, referencias y mapas de estadísticas.
     */

    
    public WrappedVisitor() {

        tiempoTotal = 0;

        masReproducida = null;
        masSaltada = null;

        artistas = new LinkedHashMap<String, Integer>();

        generos = new LinkedHashMap<String, Integer>();
    }

    /**
     * Acumula el tiempo de una canción, compara reproducciones y saltos y suma las reproducciones por artista y género.
     *
     * @param cancion Canción que se incorpora al cálculo.
     */

    @Override
    public void visitar(Cancion cancion) {

        // Acumular tiempo reproducido

        tiempoTotal += cancion.getTiempoReproducido();

        // Buscar cancion mas reproducida

        if (cancion.getReproducciones() > 0) {

            if (masReproducida == null
                    || cancion.getReproducciones()
                    > masReproducida.getReproducciones()) {

                masReproducida = cancion;
            }
        }

        // Buscar cancion mas saltada

        if (cancion.getSaltos() > 0) {

            if (masSaltada == null
                    || cancion.getSaltos()
                    > masSaltada.getSaltos()) {

                masSaltada = cancion;
            }
        }

        // Contabilizar artistas y generos

        if (cancion.getReproducciones() > 0) {

            String artista = cancion.getArtista();

            String genero = cancion.getGenero();

            int reproducciones = cancion.getReproducciones();

            artistas.put(artista,
                    artistas.getOrDefault(artista, 0)
                    + reproducciones);

            generos.put(genero,
                    generos.getOrDefault(genero, 0)
                    + reproducciones);
        }
    }

    /**
     * Suma el tiempo de escucha del episodio al total.
     *
     * @param episodio Episodio que se incorpora al cálculo.
     */


    @Override
    public void visitar(EpisodioPodcast episodio) {

        tiempoTotal += episodio.getTiempoReproducido();
    }

    /**
     * Convierte el tiempo acumulado de microsegundos a minutos.
     *
     * @return Minutos totales escuchados.
     */

    public double getMinutosTotales() {

        return tiempoTotal / 60000000.0;
    }

    /**
     * Consulta el tiempo acumulado por el visitante.
     *
     * @return Tiempo total en microsegundos.
     */

    public long getTiempoTotal() {

        return tiempoTotal;
    }

    /**
     * Consulta la canción con más reproducciones; conserva la primera en caso de empate.
     *
     * @return Canción más reproducida o null si no hay reproducciones.
     */

    public Cancion getMasReproducida() {

        return masReproducida;
    }

    /**
     * Consulta la canción con más saltos; conserva la primera en caso de empate.
     *
     * @return Canción más saltada o null si no hay saltos.
     */

    public Cancion getMasSaltada() {

        return masSaltada;
    }

    /**
     * Obtiene el artista con más reproducciones acumuladas.
     *
     * @return Nombre del artista o Sin datos.
     */

    public String getArtistaFavorito() {

        return obtenerMayor(artistas);
    }

    /**
     * Obtiene el género con más reproducciones acumuladas.
     *
     * @return Nombre del género o Sin datos.
     */

    public String getGeneroFavorito() {

        return obtenerMayor(generos);
    }

    /**
     * Busca la clave con el mayor valor positivo, conservando la primera en caso de empate.
     *
     * @param datos Mapa ordenado de nombres y cantidades.
     * @return Clave con mayor cantidad o Sin datos.
     */

    private String obtenerMayor(
            LinkedHashMap<String, Integer> datos) {

        String favorito = "Sin datos";

        int mayorCantidad = 0;

        for (Map.Entry<String, Integer> elemento
                : datos.entrySet()) {

            if (elemento.getValue() > mayorCantidad) {

                mayorCantidad = elemento.getValue();

                favorito = elemento.getKey();
            }
        }

        return favorito;
    }

    /**
     * Consulta el número de reproducciones del artista favorito.
     *
     * @return Cantidad de reproducciones o cero si no hay datos.
     */

    public int getReproduccionesArtistaFavorito() {

        return artistas.getOrDefault(
                getArtistaFavorito(), 0);
    }

    /**
     * Consulta el número de reproducciones del género favorito.
     *
     * @return Cantidad de reproducciones o cero si no hay datos.
     */

    public int getReproduccionesGeneroFavorito() {

        return generos.getOrDefault(
                getGeneroFavorito(), 0);
    }
}