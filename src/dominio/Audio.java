package dominio;

import patrones.AudioVisitor;

/**
 * Clase abstracta que representa un audio y conserva sus datos y estadísticas de reproducción.
 */

public abstract class Audio {

    private String titulo;
    private String rutaSonido;
    private String rutaPortada;

    private int reproducciones;
    private int saltos;
    private long tiempoReproducido;

    /**
     * Inicializa los datos del audio y sus contadores en cero.
     *
     * @param titulo Título del audio.
     * @param rutaSonido Ruta del archivo de sonido.
     * @param rutaPortada Ruta de la portada.
     */

    
    public Audio(String titulo, String rutaSonido,
            String rutaPortada) {

        this.titulo = titulo;
        this.rutaSonido = rutaSonido;
        this.rutaPortada = rutaPortada;

        this.reproducciones = 0;
        this.saltos = 0;
        this.tiempoReproducido = 0;
    }

    /**
     * Obtiene el título del audio.
     *
     * @return Título del audio.
     */
    
    public String getTitulo() {

        return titulo;
    }

    /**
     * Obtiene la ubicación del archivo de sonido.
     *
     * @return Ruta del sonido.
     */
    
    public String getRutaSonido() {

        return rutaSonido;
    }

    /**
     * Obtiene la ubicación de la imagen de portada.
     *
     * @return Ruta de la portada.
     */

    
    public String getRutaPortada() {

        return rutaPortada;
    }

    /**
     * Consulta el número de reproducciones registradas.
     *
     * @return Cantidad de reproducciones.
     */
    
    public int getReproducciones() {

        return reproducciones;
    }

    /**
     * Consulta los saltos registrados.
     *
     * @return Cantidad de saltos.
     */
    
    public int getSaltos() {

        return saltos;
    }

    /**
     * Consulta el tiempo de escucha acumulado.
     *
     * @return Tiempo en microsegundos.
     */
    
    
    public long getTiempoReproducido() {

        return tiempoReproducido;
    }

    /**
     * Incrementa en uno el contador de reproducciones.
     */
    
    public void registrarReproduccion() {

        reproducciones++;
    }

    /**
     * Incrementa en uno el contador de saltos.
     */
    
    public void registrarSalto() {

        saltos++;
    }

    /**
     * Acumula el tiempo escuchado cuando el incremento es positivo.
     *
     * @param tiempo Tiempo adicional en microsegundos.
     */
    
    public void agregarTiempoReproducido(long tiempo) {

        if (tiempo > 0) {

            tiempoReproducido += tiempo;
        }
    }

    /**
     * Permite que una subclase reciba un visitante según su tipo concreto.
     *
     * @param visitor Visitante que procesa el audio.
     */
    
    public abstract void aceptar(AudioVisitor visitor);

    /**
     * Representa el audio mediante su título.
     *
     * @return Título del audio.
     */
    
    @Override
    public String toString() {

        return titulo;
    }
}