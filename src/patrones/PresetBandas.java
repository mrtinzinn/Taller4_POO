package patrones;

import javax.sound.sampled.AudioFormat;

/**
 * Implementa una estrategia de ecualización mediante multiplicadores de graves, medios y agudos.
 */

public class PresetBandas implements PresetEcualizador {

    private String nombre;

    private double graves;
    private double medios;
    private double agudos;

    /**
     * Crea un preset con sus tres multiplicadores.
     *
     * @param nombre Nombre del preset.
     * @param graves Factor de graves.
     * @param medios Factor de medios.
     * @param agudos Factor de agudos.
     */
    
    public PresetBandas(String nombre, double graves,
            double medios, double agudos) {

        this.nombre = nombre;
        this.graves = graves;
        this.medios = medios;
        this.agudos = agudos;
    }

    /**
     * Consulta el nombre del preset.
     *
     * @return Nombre del preset.
     */
    
    @Override
    public String getNombre() {

        return nombre;
    }

    /**
     * Consulta el multiplicador de graves.
     *
     * @return Factor de graves.
     */
    
    @Override
    public double getGraves() {

        return graves;
    }

    /**
     * Consulta el multiplicador de medios.
     *
     * @return Factor de medios.
     */

    
    @Override
    public double getMedios() {

        return medios;
    }

    /**
     * Consulta el multiplicador de agudos.
     *
     * @return Factor de agudos.
     */
    
    @Override
    public double getAgudos() {

        return agudos;
    }

    /**
     * Separa las bandas mediante filtros de suavizado, aplica los factores por canal y limita las muestras a 16 bits. Conserva una copia sin cambios para Flat o formatos incompatibles.
     *
     * @param datos Bytes originales del audio.
     * @param formato Formato de audio.
     * @return Copia de los bytes procesados o sin cambios.
     */
    
    @Override
    public byte[] procesar(byte[] datos, AudioFormat formato) {

        byte[] resultado = datos.clone();

        int canales = formato.getChannels();

        double fs = formato.getSampleRate();

        // Comprobar que el formato sea compatible

        if (!AudioFormat.Encoding.PCM_SIGNED.equals(
                formato.getEncoding())
                || formato.getSampleSizeInBits() != 16
                || formato.isBigEndian()
                || canales < 1
                || canales > 2
                || formato.getFrameSize() != canales * 2
                || fs <= 0) {

            return resultado;
        }

        // Flat conserva el audio original

        if (graves == 1.0 && medios == 1.0 && agudos == 1.0) {

            return resultado;
        }

        // Coeficientes de suavizado

        double kFuerte = 1 - Math.exp(
                -2 * Math.PI * 250 / fs);

        double kLeve = 1 - Math.exp(
                -2 * Math.PI * 4000 / fs);

        // Estados independientes para cada canal

        double[] suaveFuerte = new double[canales];

        double[] suaveLeve = new double[canales];

        int bytesPorFrame = canales * 2;

        // Recorrer las muestras

        for (int i = 0; i + bytesPorFrame <= datos.length;
                i += bytesPorFrame) {

            for (int canal = 0; canal < canales; canal++) {

                int posicion = i + canal * 2;

                // Convertir bytes a muestra

                short muestra = (short) (
                        (datos[posicion + 1] << 8)
                        | (datos[posicion] & 0xFF));

                double x = muestra;

                // Aplicar filtros

                suaveFuerte[canal] += kFuerte
                        * (x - suaveFuerte[canal]);

                suaveLeve[canal] += kLeve
                        * (x - suaveLeve[canal]);

                // Separar las tres bandas

                double bandaGraves = suaveFuerte[canal];

                double bandaAgudos = x - suaveLeve[canal];

                double bandaMedios = x
                        - bandaGraves - bandaAgudos;

                // Aplicar multiplicadores del preset

                double y = bandaGraves * graves
                        + bandaMedios * medios
                        + bandaAgudos * agudos;

                // Evitar desbordamiento

                y = Math.max(-32768, Math.min(32767, y));

                short nuevaMuestra = (short) Math.round(y);

                // Convertir nuevamente a bytes

                resultado[posicion] =
                        (byte) (nuevaMuestra & 0xFF);

                resultado[posicion + 1] =
                        (byte) ((nuevaMuestra >> 8) & 0xFF);
            }
        }

        return resultado;
    }
    /**
     * Representa el preset mediante su nombre.
     *
     * @return Nombre del preset.
     */

    
    @Override
    public String toString() {

        return nombre;
    }
}