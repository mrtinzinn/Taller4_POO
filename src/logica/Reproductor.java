package logica;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.swing.SwingUtilities;

import dominio.Audio;

public class Reproductor {

    private Clip clip;
    private Audio audioActual;

    private ArrayList<Audio> cola;
    private int indiceActual;

    private boolean avanceAutomatico;

    public Reproductor() {

        cola = new ArrayList<Audio>();
        indiceActual = -1;
        avanceAutomatico = false;
    }

    // Reproducir un audio individual

    public void reproducir(Audio audio) {

        cola.clear();

        cola.add(audio);

        indiceActual = 0;

        reproducirActual();
    }

    // Reproducir una playlist completa

    public void reproducirPlaylist(List<? extends Audio> audios) {

        if (audios.isEmpty()) {
            return;
        }

        cola = new ArrayList<Audio>(audios);

        indiceActual = 0;

        reproducirActual();
    }

    // Reproducir el audio del indice actual

    private void reproducirActual() {

        if (indiceActual >= 0 && indiceActual < cola.size()) {

            Audio audio = cola.get(indiceActual);

            abrirAudio(audio.getRutaSonido());

            if (clip != null && clip.isOpen()) {

                audioActual = audio;
            }
        }
    }

    // Abrir archivo WAV

    private void abrirAudio(String ruta) {

        cerrarClip();

        try (AudioInputStream sonido =
                AudioSystem.getAudioInputStream(new File(ruta))) {

            clip = AudioSystem.getClip();

            clip.open(sonido);

            Clip clipActual = clip;

            clip.addLineListener(evento -> {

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

            avanceAutomatico = true;

            clip.start();

        } catch (Exception e) {

            cerrarClip();

            System.out.println("Error al reproducir: "
                    + e.getMessage());
        }
    }

    // Siguiente audio

    public void siguiente() {

        if (haySiguiente()) {

            indiceActual++;

            reproducirActual();
        }
    }

    // Audio anterior

    public void anterior() {

        if (hayAnterior()) {

            indiceActual--;

            reproducirActual();
        }
    }

    public boolean haySiguiente() {

        return indiceActual >= 0
                && indiceActual < cola.size() - 1;
    }

    public boolean hayAnterior() {

        return indiceActual > 0;
    }

    // Pausar audio

    public void pausar() {

        if (clip != null && clip.isOpen()) {

            avanceAutomatico = false;

            clip.stop();
        }
    }

    // Reanudar audio

    public void reanudar() {

        if (clip != null && clip.isOpen()) {

            if (clip.getMicrosecondPosition()
                    >= clip.getMicrosecondLength()) {

                clip.setMicrosecondPosition(0);
            }

            avanceAutomatico = true;

            clip.start();
        }
    }

    // Detener audio

    public void detener() {

        if (clip != null && clip.isOpen()) {

            avanceAutomatico = false;

            clip.stop();

            clip.setMicrosecondPosition(0);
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

    // Cerrar solamente el Clip

    private void cerrarClip() {

        avanceAutomatico = false;

        Clip anterior = clip;

        clip = null;

        if (anterior != null) {

            anterior.stop();

            anterior.close();
        }

        audioActual = null;
    }

    // Cerrar reproductor y limpiar cola

    public void cerrar() {

        cerrarClip();

        cola.clear();

        indiceActual = -1;
    }
}