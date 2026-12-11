package patrones;

import javax.sound.sampled.AudioFormat;

public interface PresetEcualizador {

    String getNombre();

    double getGraves();

    double getMedios();

    double getAgudos();

    byte[] procesar(byte[] datos, AudioFormat formato);
}