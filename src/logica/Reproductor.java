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
import dominio.Cancion;

import patrones.ModoReproduccion;
import patrones.ModoNormal;

public class Reproductor {

    private Clip clip;
    private Audio audioActual;

    private ArrayList<Audio> cola;
    private ArrayList<Audio> colaOriginal;

    private int indiceActual;
    private int ultimoIndiceVisitado;

    private boolean avanceAutomatico;
    private boolean reproduciendoPlaylist;

    private ModoReproduccion modo;

    public Reproductor() {

        cola = new ArrayList<Audio>();
        colaOriginal = new ArrayList<Audio>();

        indiceActual = -1;
        ultimoIndiceVisitado = -1;

        avanceAutomatico = false;
        reproduciendoPlaylist = false;

        modo = new ModoNormal();
    }

    // Reproducir un audio individual

    public void reproducir(Audio audio) {

        reproduciendoPlaylist = false;
        ultimoIndiceVisitado = -1;

        colaOriginal.clear();
        cola.clear();

        cola.add(audio);

        indiceActual = 0;

        reproducirActual();
    }

    // Reproducir desde la biblioteca

    public void reproducirDesdeBiblioteca(Audio seleccionado,
            List<Audio> biblioteca) {

        if (!(seleccionado instanceof Cancion)) {

            reproducir(seleccionado);
            return;
        }

        reproduciendoPlaylist = false;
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

    // Reproducir una playlist completa

    public void reproducirPlaylist(List<? extends Audio> audios) {

        if (audios.isEmpty()) {
            return;
        }

        cola = new ArrayList<Audio>(audios);
        colaOriginal = new ArrayList<Audio>(audios);

        reproduciendoPlaylist = true;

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

    // Ordenar solamente las canciones pendientes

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

        // Recuperar el orden original de las canciones pendientes

        for (Audio audio : colaOriginal) {

            if (pendientes.remove(audio)) {

                ordenados.add(audio);
            }
        }

        // Aplicar el patron Strategy

        modo.ordenar(ordenados);

        // Reemplazar solamente las canciones pendientes

        for (int i = 0; i < ordenados.size(); i++) {

            cola.set(inicio + i, ordenados.get(i));
        }
    }

    // Reproducir el audio del indice actual

    private void reproducirActual() {

        if (indiceActual >= 0 && indiceActual < cola.size()) {

            ultimoIndiceVisitado = Math.max(
                    ultimoIndiceVisitado, indiceActual);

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

    // Comprobar reproduccion

    public boolean estaReproduciendo() {

        return clip != null
                && clip.isOpen()
                && clip.isRunning();
    }

    // Duracion total del audio

    public long getDuracion() {

        if (clip != null && clip.isOpen()) {

            return clip.getMicrosecondLength();
        }

        return 0;
    }

    // Posicion actual del audio

    public long getPosicion() {

        if (clip != null && clip.isOpen()) {

            return clip.getMicrosecondPosition();
        }

        return 0;
    }

    // Obtener audio actual

    public Audio getAudioActual() {

        return audioActual;
    }

    // Obtener modo seleccionado

    public ModoReproduccion getModo() {

        return modo;
    }

    // Comprobar si se reproduce una playlist

    public boolean isReproduciendoPlaylist() {

        return reproduciendoPlaylist;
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

    // Cerrar reproductor y limpiar las colas

    public void cerrar() {

        cerrarClip();

        cola.clear();
        colaOriginal.clear();

        indiceActual = -1;
        ultimoIndiceVisitado = -1;

        reproduciendoPlaylist = false;
    }
}