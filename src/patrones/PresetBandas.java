package patrones;

import javax.sound.sampled.AudioFormat;

public class PresetBandas implements PresetEcualizador {

    private String nombre;

    private double graves;
    private double medios;
    private double agudos;

    public PresetBandas(String nombre, double graves,
            double medios, double agudos) {

        this.nombre = nombre;
        this.graves = graves;
        this.medios = medios;
        this.agudos = agudos;
    }

    @Override
    public String getNombre() {

        return nombre;
    }

    @Override
    public double getGraves() {

        return graves;
    }

    @Override
    public double getMedios() {

        return medios;
    }

    @Override
    public double getAgudos() {

        return agudos;
    }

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

    @Override
    public String toString() {

        return nombre;
    }
}