package dominio;

import patrones.AudioVisitor;

/**
 * Representa una canción con artista y género, además de los datos heredados de Audio.
 */

public class Cancion extends Audio {

    private String artista;
    private String genero;

    /**
     * Inicializa una canción y sus datos específicos.
     *
     * @param titulo Título de la canción.
     * @param rutaSonido Ruta del sonido.
     * @param rutaPortada Ruta de la portada.
     * @param artista Nombre del artista.
     * @param genero Género musical.
     */
    
    public Cancion(String titulo, String rutaSonido,
            String rutaPortada, String artista,
            String genero) {

        super(titulo, rutaSonido, rutaPortada);

        this.artista = artista;
        this.genero = genero;
    }

    /**
     * Consulta el artista de la canción.
     *
     * @return Nombre del artista.
     */
    
    public String getArtista() {

        return artista;
    }

    /**
     * Consulta el género musical.
     *
     * @return Género de la canción.
     */
    
    public String getGenero() {

        return genero;
    }
    
    /**
     * Invoca la operación del visitante correspondiente a una canción.
     *
     * @param visitor Visitante que procesa la canción.
     */

    @Override
    public void aceptar(AudioVisitor visitor) {

        visitor.visitar(this);
    }
}