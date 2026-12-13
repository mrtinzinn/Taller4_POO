package dominio;

import patrones.AudioVisitor;

/**
 * Representa un episodio reproducible identificado por el nombre del podcast y su número.
 */

public class EpisodioPodcast extends Audio {

    private String nombrePodcast;
    private int numeroEpisodio;

    /**
     * Inicializa los datos de un episodio y los atributos heredados.
     *
     * @param titulo Título del episodio.
     * @param rutaSonido Ruta del sonido.
     * @param rutaPortada Ruta de la portada.
     * @param nombrePodcast Nombre del podcast.
     * @param numeroEpisodio Número del episodio.
     */
    
    public EpisodioPodcast(String titulo, String rutaSonido,
            String rutaPortada, String nombrePodcast,
            int numeroEpisodio) {

        super(titulo, rutaSonido, rutaPortada);

        this.nombrePodcast = nombrePodcast;
        this.numeroEpisodio = numeroEpisodio;
    }

    /**
     * Consulta el podcast al que pertenece el episodio.
     *
     * @return Nombre del podcast.
     */
    
    
    public String getNombrePodcast() {

        return nombrePodcast;
    }

    /**
     * Consulta la posición del episodio dentro del podcast.
     *
     * @return Número del episodio.
     */
    
    public int getNumeroEpisodio() {

        return numeroEpisodio;
    }

    /**
     * Invoca la operación del visitante correspondiente a un episodio.
     *
     * @param visitor Visitante que procesa el episodio.
     */

    @Override
    public void aceptar(AudioVisitor visitor) {

        visitor.visitar(this);
    }
}