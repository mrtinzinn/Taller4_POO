package logica;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

import javax.swing.SwingUtilities;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;

import patrones.ModoReproduccion;
import patrones.ModoNormal;
import patrones.PresetEcualizador;

/**
 * Controla el Clip de audio, las colas de reproducción, el ecualizador y el registro de estadísticas.
 */

public class Reproductor {

    private Clip clip;
    private Audio audioActual;

    private ArrayList<Audio> cola;
    private ArrayList<Audio> colaOriginal;

    private int indiceActual;
    private int ultimoIndiceVisitado;

    private boolean avanceAutomatico;
    private boolean reproduciendoPlaylist;
    private boolean reproduciendoPodcast;

    private ModoReproduccion modo;

    private Ecualizador ecualizador;

    private AudioFormat formatoAudio;

    private byte[] datosOriginales;
    private byte[] datosProcesados;

    private long versionAudio;

    // Estadisticas Wrapped

    private long ultimaPosicionContabilizada;
    private boolean sesionActiva;

    /**
     * Inicializa las colas, el modo normal, el ecualizador y los indicadores de reproducción.
     */
    
    public Reproductor() {

        cola = new ArrayList<Audio>();
        colaOriginal = new ArrayList<Audio>();

        indiceActual = -1;
        ultimoIndiceVisitado = -1;

        avanceAutomatico = false;
        reproduciendoPlaylist = false;
        reproduciendoPodcast = false;

        modo = new ModoNormal();

        ecualizador = new Ecualizador();

        versionAudio = 0;

        ultimaPosicionContabilizada = 0;
        sesionActiva = false;
    }

    /**
     * Prepara una cola individual e inicia el audio indicado.
     *
     * @param audio Audio que se reproducirá.
     */

    public void reproducir(Audio audio) {

        reproduciendoPlaylist = false;
        reproduciendoPodcast = false;

        ultimoIndiceVisitado = -1;

        colaOriginal.clear();
        cola.clear();

        cola.add(audio);

        indiceActual = 0;

        reproducirActual();
    }

    /**
     * Selecciona el audio y prepara una cola de canciones o episodios según su tipo.
     *
     * @param seleccionado Audio elegido.
     * @param biblioteca Biblioteca de audios disponible.
     */

    public void reproducirDesdeBiblioteca(Audio seleccionado,
            List<Audio> biblioteca) {

        if (seleccionado instanceof EpisodioPodcast) {

            reproducirPodcast(
                    (EpisodioPodcast) seleccionado, biblioteca);

            return;
        }

        if (!(seleccionado instanceof Cancion)) {

            reproducir(seleccionado);

            return;
        }

        reproduciendoPlaylist = false;
        reproduciendoPodcast = false;

        ultimoIndiceVisitado = -1;

        colaOriginal.clear();
        cola.clear();

        for (Audio audio : biblioteca) {

            if (audio instanceof Cancion) {

                cola.add(audio);
            }
        }

        indiceActual = cola.indexOf(seleccionado);

        reproducirActual();
    }

    /**
     * Agrupa los episodios del mismo podcast, los ordena por número e inicia el seleccionado.
     *
     * @param seleccionado Episodio elegido.
     * @param biblioteca Biblioteca de audios disponible.
     */

    public void reproducirPodcast(EpisodioPodcast seleccionado,
            List<Audio> biblioteca) {

        reproduciendoPlaylist = false;
        reproduciendoPodcast = true;

        ultimoIndiceVisitado = -1;

        cola.clear();
        colaOriginal.clear();

        for (Audio audio : biblioteca) {

            if (audio instanceof EpisodioPodcast) {

                EpisodioPodcast episodio =
                        (EpisodioPodcast) audio;

                if (episodio.getNombrePodcast().equalsIgnoreCase(
                        seleccionado.getNombrePodcast())) {

                    cola.add(episodio);
                }
            }
        }

        cola.sort(Comparator.comparingInt(
                audio -> ((EpisodioPodcast) audio)
                        .getNumeroEpisodio()));

        indiceActual = cola.indexOf(seleccionado);

        reproducirActual();
    }

    /**
     * Crea la cola a partir de una lista no vacía, aplica el modo activo e inicia la reproducción.
     *
     * @param audios Audios de la playlist.
     */


    public void reproducirPlaylist(List<? extends Audio> audios) {

        if (audios.isEmpty()) {

            return;
        }

        cola = new ArrayList<Audio>(audios);
        colaOriginal = new ArrayList<Audio>(audios);

        reproduciendoPlaylist = true;
        reproduciendoPodcast = false;

        indiceActual = 0;
        ultimoIndiceVisitado = -1;

        ordenarPendientes();

        reproducirActual();
    }

    /**
     * Cambia la estrategia de reproducción y reordena las canciones pendientes de la playlist.
     *
     * @param nuevoModo Nueva estrategia de ordenamiento.
     */

    public void cambiarModo(ModoReproduccion nuevoModo) {

        if (nuevoModo != null) {

            modo = nuevoModo;

            ordenarPendientes();
        }
    }

    /**
     * Reordena únicamente los elementos de la playlist que aún no se han visitado.
     */

    private void ordenarPendientes() {

        if (!reproduciendoPlaylist || cola.isEmpty()) {

            return;
        }

        int inicio = ultimoIndiceVisitado + 1;

        if (inicio >= cola.size()) {

            return;
        }

        ArrayList<Audio> pendientes = new ArrayList<Audio>(
                cola.subList(inicio, cola.size()));

        ArrayList<Audio> ordenados = new ArrayList<Audio>();

        for (Audio audio : colaOriginal) {

            if (pendientes.remove(audio)) {

                ordenados.add(audio);
            }
        }

        modo.ordenar(ordenados);

        for (int i = 0; i < ordenados.size(); i++) {

            cola.set(inicio + i, ordenados.get(i));
        }
    }

    /**
     * Abre el audio de la posición actual de la cola si el índice es válido.
     */

    private void reproducirActual() {

        if (indiceActual >= 0 && indiceActual < cola.size()) {

            ultimoIndiceVisitado = Math.max(
                    ultimoIndiceVisitado, indiceActual);

            Audio audio = cola.get(indiceActual);

            abrirAudio(audio);
        }
    }

    /**
     * Cierra el Clip anterior, carga el archivo, aplica el preset si es compatible y registra el inicio de reproducción.
     *
     * @param audio Audio que se desea abrir.
     */

    private void abrirAudio(Audio audio) {

        cerrarClip();

        versionAudio++;

        audioActual = null;

        sesionActiva = false;
        ultimaPosicionContabilizada = 0;

        datosOriginales = null;
        datosProcesados = null;
        formatoAudio = null;

        try (AudioInputStream sonido =
                AudioSystem.getAudioInputStream(
                        new File(audio.getRutaSonido()))) {

            formatoAudio = sonido.getFormat();

            if (formatoCompatible()) {

                datosOriginales = sonido.readAllBytes();

                datosProcesados = ecualizador.procesar(
                        datosOriginales, formatoAudio);

                abrirClipProcesado(datosProcesados, 0, true);

            } else {

                clip = AudioSystem.getClip();

                clip.open(sonido);

                registrarListener();

                avanceAutomatico = true;

                clip.start();
            }

            audioActual = audio;

            // Registrar una nueva reproduccion

            audioActual.registrarReproduccion();

            sesionActiva = true;

        } catch (Exception e) {

            cerrarClip();

            audioActual = null;

            sesionActiva = false;

            datosOriginales = null;
            datosProcesados = null;
            formatoAudio = null;

            System.out.println("Error al reproducir: "
                    + e.getMessage());
        }
    }

    /**
     * Comprueba si el formato permite ecualizar muestras PCM de 16 bits little endian de uno o dos canales.
     *
     * @return True si el formato es compatible; false en otro caso.
     */

    private boolean formatoCompatible() {

        if (formatoAudio == null) {

            return false;
        }

        int canales = formatoAudio.getChannels();

        return AudioFormat.Encoding.PCM_SIGNED.equals(
                formatoAudio.getEncoding())

                && formatoAudio.getSampleSizeInBits() == 16

                && !formatoAudio.isBigEndian()

                && canales >= 1

                && canales <= 2

                && formatoAudio.getFrameSize() == canales * 2

                && formatoAudio.getSampleRate() > 0;
    }

    /**
     * Abre un Clip con los bytes procesados, restaura la posición y lo inicia si corresponde.
     *
     * @param datos Bytes procesados.
     * @param posicion Posición en microsegundos.
     * @param iniciar Indica si debe iniciar la reproducción.
     * @throws Exception Si no es posible abrir o configurar el Clip.
     */

    private void abrirClipProcesado(byte[] datos,
            long posicion, boolean iniciar) throws Exception {

        clip = AudioSystem.getClip();

        clip.open(formatoAudio, datos, 0, datos.length);

        registrarListener();

        long posicionValida = Math.max(0,
                Math.min(posicion, clip.getMicrosecondLength()));

        clip.setMicrosecondPosition(posicionValida);

        // Evitar contabilizar dos veces el tiempo

        ultimaPosicionContabilizada = getPosicion();

        avanceAutomatico = iniciar;

        if (iniciar) {

            clip.start();
        }
    }

    /**
     * Registra el evento de final de audio para contabilizar el tiempo y avanzar automáticamente cuando corresponde.
     */

    private void registrarListener() {

        Clip clipActual = clip;

        clipActual.addLineListener(evento -> {

            if (evento.getType() == LineEvent.Type.STOP) {

                SwingUtilities.invokeLater(() -> {

                    if (clip == clipActual
                            && avanceAutomatico
                            && clipActual.isOpen()
                            && !clipActual.isRunning()
                            && clipActual.getFramePosition()
                            >= clipActual.getFrameLength()) {

                        actualizarTiempoReproducido();

                        avanceAutomatico = false;
                        sesionActiva = false;

                        // Avance automatico sin registrar salto

                        if (haySiguiente()) {

                            avanzarCola();
                        }
                    }
                });
            }
        });
    }

    /**
     * Procesa el audio original con otro preset y restaura la posición y el estado del Clip; intenta recuperar el anterior si falla.
     *
     * @param nuevoPreset Preset que se desea aplicar.
     */


    public void cambiarPreset(PresetEcualizador nuevoPreset) {

        if (nuevoPreset == null
                || nuevoPreset == ecualizador.getPresetActual()) {

            return;
        }

        PresetEcualizador presetAnterior =
                ecualizador.getPresetActual();

        ecualizador.cambiarPreset(nuevoPreset);

        if (clip == null || !clip.isOpen()
                || datosOriginales == null
                || !formatoCompatible()) {

            return;
        }

        byte[] nuevosDatos;

        try {

            nuevosDatos = ecualizador.procesar(
                    datosOriginales, formatoAudio);

        } catch (Exception e) {

            ecualizador.cambiarPreset(presetAnterior);

            System.out.println("Error al procesar preset: "
                    + e.getMessage());

            return;
        }

        // Comprobar si termino naturalmente

        if (avanceAutomatico
                && !clip.isRunning()
                && clip.getFramePosition()
                >= clip.getFrameLength()) {

            actualizarTiempoReproducido();

            avanceAutomatico = false;
            sesionActiva = false;

            if (haySiguiente()) {

                avanzarCola();

                return;
            }
        }

        boolean estabaReproduciendo = estaReproduciendo();

        // Detener antes de guardar la posicion definitiva

        avanceAutomatico = false;

        clip.stop();

        actualizarTiempoReproducido();

        long posicion = getPosicion();

        byte[] datosAnteriores = datosProcesados;

        cerrarClip();

        try {

            datosProcesados = nuevosDatos;

            abrirClipProcesado(
                    datosProcesados,
                    posicion,
                    estabaReproduciendo);

        } catch (Exception e) {

            cerrarClip();

            ecualizador.cambiarPreset(presetAnterior);

            datosProcesados = datosAnteriores;

            try {

                abrirClipProcesado(
                        datosProcesados,
                        posicion,
                        estabaReproduciendo);

            } catch (Exception error) {

                cerrarClip();

                audioActual = null;

                datosOriginales = null;
                datosProcesados = null;
                formatoAudio = null;

                sesionActiva = false;

                versionAudio++;
            }

            System.out.println("Error al cambiar preset: "
                    + e.getMessage());
        }
    }

    /**
     * Consulta el administrador de presets.
     *
     * @return Ecualizador del reproductor.
     */
    
    public Ecualizador getEcualizador() {

        return ecualizador;
    }

    /**
     * Calcula el nivel RMS de una ventana de aproximadamente 30 ms de muestras procesadas y lo convierte a dBFS.
     *
     * @return Nivel entre -60 y 0 dBFS, o NaN si no está disponible.
     */

    public double getNivelDb() {

        if (clip == null
                || !clip.isOpen()
                || datosProcesados == null
                || !formatoCompatible()) {

            return Double.NaN;
        }

        int canales = formatoAudio.getChannels();

        int bytesPorFrame = formatoAudio.getFrameSize();

        int totalFrames =
                datosProcesados.length / bytesPorFrame;

        int frameActual = Math.max(0,
                clip.getFramePosition());

        int cantidadFrames = Math.max(1,
                (int) (formatoAudio.getFrameRate() * 0.03));

        if (frameActual >= totalFrames) {

            return -60.0;
        }

        int frameFinal = Math.min(
                frameActual + cantidadFrames, totalFrames);

        double sumaCuadrados = 0;

        int cantidadMuestras = 0;

        for (int frame = frameActual;
                frame < frameFinal; frame++) {

            for (int canal = 0; canal < canales; canal++) {

                int posicion = frame * bytesPorFrame
                        + canal * 2;

                short muestra = (short) (
                        (datosProcesados[posicion + 1] << 8)
                        | (datosProcesados[posicion] & 0xFF));

                double valor = muestra;

                sumaCuadrados += valor * valor;

                cantidadMuestras++;
            }
        }

        if (cantidadMuestras == 0) {

            return -60.0;
        }

        double rms = Math.sqrt(
                sumaCuadrados / cantidadMuestras);

        if (rms <= 0) {

            return -60.0;
        }

        double db = 20 * Math.log10(rms / 32768.0);

        return Math.max(-60.0, Math.min(0.0, db));
    }

    /**
     * Consulta el identificador de actualización del visualizador.
     *
     * @return Versión actual del audio.
     */
    
    public long getVersionAudio() {

        return versionAudio;
    }

    /**
     * Acumula el incremento de la posición del Clip desde la última contabilización.
     */

    public void actualizarTiempoReproducido() {

        if (audioActual == null
                || clip == null
                || !clip.isOpen()) {

            return;
        }

        long posicionActual = getPosicion();

        long diferencia = posicionActual
                - ultimaPosicionContabilizada;

        if (diferencia > 0) {

            audioActual.agregarTiempoReproducido(diferencia);
        }

        ultimaPosicionContabilizada = posicionActual;
    }

    /**
     * Avanza manualmente si hay otro audio y registra un salto de canción cuando corresponde.
     */

    public void siguiente() {

        if (haySiguiente()) {

            // Registrar salto solamente de una cancion

            if (audioActual instanceof Cancion
                    && sesionActiva
                    && getDuracion() > 0
                    && getPosicion() < getDuracion()) {

                audioActual.registrarSalto();
            }

            avanzarCola();
        }
    }

    /**
     * Avanza al siguiente elemento de la cola sin registrar un salto manual.
     */

    private void avanzarCola() {

        if (haySiguiente()) {

            indiceActual = (indiceActual + 1) % cola.size();

            reproducirActual();
        }
    }

    /**
     * Retrocede al elemento anterior si está disponible.
     */

    public void anterior() {

        if (hayAnterior()) {

            indiceActual = (indiceActual - 1
                    + cola.size()) % cola.size();

            reproducirActual();
        }
    }

    /**
     * Comprueba si se puede avanzar, considerando el ciclo de podcasts.
     *
     * @return True si hay un siguiente audio; false en otro caso.
     */
    
    public boolean haySiguiente() {

        if (reproduciendoPodcast) {

            return !cola.isEmpty() && indiceActual >= 0;
        }

        return indiceActual >= 0
                && indiceActual < cola.size() - 1;
    }

    /**
     * Comprueba si se puede retroceder, considerando el ciclo de podcasts.
     *
     * @return True si hay un audio anterior; false en otro caso.
     */

    
    public boolean hayAnterior() {

        if (reproduciendoPodcast) {

            return !cola.isEmpty() && indiceActual >= 0;
        }

        return indiceActual > 0;
    }

    /**
     * Detiene temporalmente el Clip y contabiliza el tiempo transcurrido.
     */

    public void pausar() {

        if (clip != null && clip.isOpen()) {

            avanceAutomatico = false;

            clip.stop();

            actualizarTiempoReproducido();
        }
    }

    /**
     * Continúa la reproducción desde su posición o reinicia un audio terminado; registra un nuevo inicio cuando corresponde.
     */

    public void reanudar() {

        if (clip != null && clip.isOpen()) {

            if (clip.isRunning()) {

                return;
            }

            actualizarTiempoReproducido();

            if (clip.getMicrosecondPosition()
                    >= clip.getMicrosecondLength()) {

                clip.setMicrosecondPosition(0);

                ultimaPosicionContabilizada = 0;

                sesionActiva = false;

                versionAudio++;
            }

            avanceAutomatico = true;

            clip.start();

            // Contar otra reproduccion solo si es un nuevo inicio

            if (!sesionActiva && audioActual != null) {

                audioActual.registrarReproduccion();

                sesionActiva = true;
            }
        }
    }

    /**
     * Detiene el audio, acumula el tiempo escuchado y devuelve la posición a cero.
     */

    public void detener() {

        if (clip != null && clip.isOpen()) {

            avanceAutomatico = false;

            clip.stop();

            actualizarTiempoReproducido();

            clip.setMicrosecondPosition(0);

            ultimaPosicionContabilizada = 0;

            sesionActiva = false;

            versionAudio++;
        }
    }

    /**
     * Comprueba si existe un Clip abierto que está en ejecución.
     *
     * @return True si el Clip está reproduciendo; false en otro caso.
     */
    
    public boolean estaReproduciendo() {

        return clip != null
                && clip.isOpen()
                && clip.isRunning();
    }

    /**
     * Consulta la duración del Clip abierto.
     *
     * @return Duración en microsegundos o cero si no hay Clip abierto.
     */
    
    public long getDuracion() {

        if (clip != null && clip.isOpen()) {

            return clip.getMicrosecondLength();
        }

        return 0;
    }

    /**
     * Consulta la posición del Clip abierto.
     *
     * @return Posición en microsegundos o cero si no hay Clip abierto.
     */

    
    public long getPosicion() {

        if (clip != null && clip.isOpen()) {

            return clip.getMicrosecondPosition();
        }

        return 0;
    }

    /**
     * Consulta el audio seleccionado actualmente.
     *
     * @return Audio actual o null si no hay audio.
     */	
    
    public Audio getAudioActual() {

        return audioActual;
    }
    
    /**
     * Consulta la estrategia de reproducción activa.
     *
     * @return Modo de reproducción actual.
     */


    public ModoReproduccion getModo() {

        return modo;
    }

    /**
     * Consulta si la cola actual corresponde a una playlist.
     *
     * @return True si la cola es de playlist; false en otro caso.
     */
    
    public boolean isReproduciendoPlaylist() {

        return reproduciendoPlaylist;
    }

    /**
     * Consulta si la cola actual corresponde a un podcast.
     *
     * @return True si la cola es de podcast; false en otro caso.
     */

    
    public boolean isReproduciendoPodcast() {

        return reproduciendoPodcast;
    }

    /**
     * Detiene el Clip, contabiliza el tiempo pendiente y libera sus recursos.
     */


    private void cerrarClip() {

        avanceAutomatico = false;

        Clip anterior = clip;

        if (anterior != null) {

            anterior.stop();

            // Guardar tiempo antes de cerrar

            actualizarTiempoReproducido();

            clip = null;

            anterior.close();
        }

        ultimaPosicionContabilizada = 0;
    }

    /**
     * Cierra el Clip y limpia las colas, datos de audio e indicadores de reproducción.
     */

    public void cerrar() {

        cerrarClip();

        cola.clear();
        colaOriginal.clear();

        indiceActual = -1;
        ultimoIndiceVisitado = -1;

        reproduciendoPlaylist = false;
        reproduciendoPodcast = false;

        sesionActiva = false;

        audioActual = null;

        datosOriginales = null;
        datosProcesados = null;
        formatoAudio = null;

        versionAudio++;
    }
}