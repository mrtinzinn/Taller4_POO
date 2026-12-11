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

    // Identificador para reiniciar el visualizador

    private long versionAudio;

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
    }

    // Reproducir audio individual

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

    // Reproducir desde biblioteca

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

    // Reproducir podcast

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

    // Reproducir playlist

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

    // Cambiar estrategia de reproduccion

    public void cambiarModo(ModoReproduccion nuevoModo) {

        if (nuevoModo != null) {

            modo = nuevoModo;

            ordenarPendientes();
        }
    }

    // Ordenar canciones pendientes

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

    // Reproducir audio actual

    private void reproducirActual() {

        if (indiceActual >= 0 && indiceActual < cola.size()) {

            ultimoIndiceVisitado = Math.max(
                    ultimoIndiceVisitado, indiceActual);

            Audio audio = cola.get(indiceActual);

            abrirAudio(audio);
        }
    }

    // Abrir archivo WAV

    private void abrirAudio(Audio audio) {

        cerrarClip();

        versionAudio++;

        audioActual = null;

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

        } catch (Exception e) {

            cerrarClip();

            audioActual = null;
            datosOriginales = null;
            datosProcesados = null;
            formatoAudio = null;

            System.out.println("Error al reproducir: "
                    + e.getMessage());
        }
    }

    // Comprobar formato compatible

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

    // Abrir Clip procesado

    private void abrirClipProcesado(byte[] datos,
            long posicion, boolean iniciar) throws Exception {

        clip = AudioSystem.getClip();

        clip.open(formatoAudio, datos, 0, datos.length);

        registrarListener();

        long posicionValida = Math.max(0,
                Math.min(posicion, clip.getMicrosecondLength()));

        clip.setMicrosecondPosition(posicionValida);

        avanceAutomatico = iniciar;

        if (iniciar) {

            clip.start();
        }
    }

    // Detectar final del audio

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

                        avanceAutomatico = false;

                        if (haySiguiente()) {

                            siguiente();
                        }
                    }
                });
            }
        });
    }

    // Cambiar preset del ecualizador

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

        if (avanceAutomatico
                && !clip.isRunning()
                && clip.getFramePosition() >= clip.getFrameLength()
                && haySiguiente()) {

            siguiente();

            return;
        }

        long posicion = getPosicion();

        boolean estabaReproduciendo = estaReproduciendo();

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
            }

            System.out.println("Error al cambiar preset: "
                    + e.getMessage());
        }
    }

    public Ecualizador getEcualizador() {

        return ecualizador;
    }

    // NUEVO: Calcular nivel digital en decibeles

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

        int frameActual = clip.getFramePosition();

        // Ventana de aproximadamente 30 milisegundos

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

        // Calcular RMS

        double rms = Math.sqrt(
                sumaCuadrados / cantidadMuestras);

        if (rms <= 0) {

            return -60.0;
        }

        // Convertir a decibeles digitales

        double db = 20 * Math.log10(rms / 32768.0);

        // Limitar entre -60 y 0 dBFS

        return Math.max(-60.0, Math.min(0.0, db));
    }

    // Identificador del audio para el visualizador

    public long getVersionAudio() {

        return versionAudio;
    }

    // Siguiente audio

    public void siguiente() {

        if (haySiguiente()) {

            indiceActual = (indiceActual + 1) % cola.size();

            reproducirActual();
        }
    }

    // Audio anterior

    public void anterior() {

        if (hayAnterior()) {

            indiceActual = (indiceActual - 1
                    + cola.size()) % cola.size();

            reproducirActual();
        }
    }

    public boolean haySiguiente() {

        if (reproduciendoPodcast) {

            return !cola.isEmpty() && indiceActual >= 0;
        }

        return indiceActual >= 0
                && indiceActual < cola.size() - 1;
    }

    public boolean hayAnterior() {

        if (reproduciendoPodcast) {

            return !cola.isEmpty() && indiceActual >= 0;
        }

        return indiceActual > 0;
    }

    // Pausar

    public void pausar() {

        if (clip != null && clip.isOpen()) {

            avanceAutomatico = false;

            clip.stop();
        }
    }

    // Reanudar

    public void reanudar() {

        if (clip != null && clip.isOpen()) {

            if (clip.getMicrosecondPosition()
                    >= clip.getMicrosecondLength()) {

                clip.setMicrosecondPosition(0);

                versionAudio++;
            }

            avanceAutomatico = true;

            clip.start();
        }
    }

    // Detener

    public void detener() {

        if (clip != null && clip.isOpen()) {

            avanceAutomatico = false;

            clip.stop();

            clip.setMicrosecondPosition(0);

            versionAudio++;
        }
    }

    public boolean estaReproduciendo() {

        return clip != null
                && clip.isOpen()
                && clip.isRunning();
    }

    public long getDuracion() {

        if (clip != null && clip.isOpen()) {

            return clip.getMicrosecondLength();
        }

        return 0;
    }

    public long getPosicion() {

        if (clip != null && clip.isOpen()) {

            return clip.getMicrosecondPosition();
        }

        return 0;
    }

    public Audio getAudioActual() {

        return audioActual;
    }

    public ModoReproduccion getModo() {

        return modo;
    }

    public boolean isReproduciendoPlaylist() {

        return reproduciendoPlaylist;
    }

    public boolean isReproduciendoPodcast() {

        return reproduciendoPodcast;
    }

    // Cerrar solamente el Clip

    private void cerrarClip() {

        avanceAutomatico = false;

        Clip anterior = clip;

        clip = null;

        if (anterior != null) {

            anterior.stop();

            anterior.close();
        }
    }

    // Cerrar reproductor completamente

    public void cerrar() {

        cerrarClip();

        cola.clear();
        colaOriginal.clear();

        indiceActual = -1;
        ultimoIndiceVisitado = -1;

        reproduciendoPlaylist = false;
        reproduciendoPodcast = false;

        audioActual = null;

        datosOriginales = null;
        datosProcesados = null;
        formatoAudio = null;

        versionAudio++;
    }
}