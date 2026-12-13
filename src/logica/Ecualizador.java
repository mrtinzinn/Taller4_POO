package logica;

import java.util.ArrayList;

import javax.sound.sampled.AudioFormat;

import patrones.PresetEcualizador;
import patrones.PresetBandas;

/**
 * Administra los presets disponibles y delega el procesamiento a la estrategia seleccionada.
 */


public class Ecualizador {

    private ArrayList<PresetEcualizador> presets;

    private PresetEcualizador presetActual;

    /**
     * Crea los ocho presets iniciales y selecciona Flat como opción por defecto.
     */

    
    public Ecualizador() {

        presets = new ArrayList<PresetEcualizador>();

        presets.add(new PresetBandas(
                "Flat", 1.0, 1.0, 1.0));

        presets.add(new PresetBandas(
                "Bass Boost", 2.0, 1.0, 1.0));

        presets.add(new PresetBandas(
                "High Boost", 1.0, 1.0, 2.0));

        presets.add(new PresetBandas(
                "Vocal", 0.6, 1.6, 0.8));

        presets.add(new PresetBandas(
                "Clasica", 1.2, 1.0, 1.5));

        presets.add(new PresetBandas(
                "Jazz", 1.4, 0.8, 1.2));

        presets.add(new PresetBandas(
                "Pop", 0.8, 1.4, 1.2));

        presets.add(new PresetBandas(
                "Rock", 1.8, 0.7, 1.6));

        

        presetActual = presets.get(0);
    }

    /**
     * Obtiene una copia de la lista de presets disponibles.
     *
     * @return Nueva lista de presets.
     */
    
    public ArrayList<PresetEcualizador> getPresets() {

        return new ArrayList<PresetEcualizador>(presets);
    }
    
    /**
     * Consulta la estrategia activa.
     *
     * @return Preset seleccionado.
     */


    public PresetEcualizador getPresetActual() {

        return presetActual;
    }

    /**
     * Establece el preset activo si no es nulo.
     *
     * @param preset Nuevo preset.
     */
    
    public void cambiarPreset(PresetEcualizador preset) {

        if (preset != null) {

            presetActual = preset;
        }
    }

    /**
     * Delega el procesamiento del audio al preset activo.
     *
     * @param datos Bytes del audio.
     * @param formato Formato del audio.
     * @return Bytes resultantes.
     */
    
    public byte[] procesar(byte[] datos, AudioFormat formato) {

        return presetActual.procesar(datos, formato);
    }

    /**
     * Incorpora un preset adicional si no es nulo.
     *
     * @param preset Preset que se desea agregar.
     */
    
    public void agregarPreset(PresetEcualizador preset) {

        if (preset != null) {

            presets.add(preset);
        }
    }
}