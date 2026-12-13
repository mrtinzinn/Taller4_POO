package patrones;

import javax.sound.sampled.AudioFormat;

/**
 * Define el contrato de una estrategia de ecualización y los valores que se muestran para sus bandas.
 */

public interface PresetEcualizador {

	/**
     * Consulta el nombre del preset.
     *
     * @return Nombre del preset.
     */
	
    String getNombre();
    
    /**
     * Consulta el multiplicador de graves.
     *
     * @return Factor de graves.
     */

    double getGraves();

    /**
     * Consulta el multiplicador de medios.
     *
     * @return Factor de medios.
     */
    
    double getMedios();

    /**
     * Consulta el multiplicador de agudos.
     *
     * @return Factor de agudos.
     */

    
    double getAgudos();

    /**
     * Procesa las muestras según la estrategia del preset.
     *
     * @param datos Bytes originales del audio.
     * @param formato Formato de las muestras.
     * @return Bytes resultantes del procesamiento.
     */
    
    byte[] procesar(byte[] datos, AudioFormat formato);
}