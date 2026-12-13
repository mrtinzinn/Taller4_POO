package patrones;

import java.io.File;
import java.util.List;
import java.util.Comparator;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioFileFormat;

import dominio.Audio;

/**
 * Implementa una estrategia que ordena los audios de menor a mayor duración.
 */

public class ModoDuracion implements ModoReproduccion {

	 /**
     * Ordena la lista por la duración de sus archivos de sonido.
     *
     * @param audios Lista de audios que se ordenará.
     */
	
    @Override
    public void ordenar(List<Audio> audios) {

        audios.sort(Comparator.comparingDouble(
                this::obtenerDuracion));
    }
    
    /**
     * Calcula la duración a partir de los frames y la frecuencia del archivo.
     *
     * @param audio Audio cuyo archivo se consulta.
     * @return Duración en segundos o infinito positivo si no se puede determinar.
     */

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