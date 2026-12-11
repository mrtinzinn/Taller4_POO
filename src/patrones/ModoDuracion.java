package patrones;

import java.io.File;
import java.util.List;
import java.util.Comparator;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioFileFormat;

import dominio.Audio;

public class ModoDuracion implements ModoReproduccion {

    @Override
    public void ordenar(List<Audio> audios) {

        audios.sort(Comparator.comparingDouble(
                this::obtenerDuracion));
    }

    private double obtenerDuracion(Audio audio) {

        try {

            AudioFileFormat formato = AudioSystem.getAudioFileFormat(
                    new File(audio.getRutaSonido()));

            int frames = formato.getFrameLength();

            double frecuencia = formato.getFormat().getFrameRate();

            if (frames < 0 || frecuencia <= 0) {

                return Double.POSITIVE_INFINITY;
            }

            return frames / frecuencia;

        } catch (Exception e) {

            return Double.POSITIVE_INFINITY;
        }
    }
}