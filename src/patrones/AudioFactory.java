package patrones;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;

/**
 * Aplica el patrón Factory para crear audios según el tipo indicado en una línea del archivo de biblioteca.
 */


public class AudioFactory {

	 /**
     * Interpreta seis campos separados por punto y coma y construye la subclase correspondiente.
     *
     * @param linea Línea del archivo de biblioteca.
     * @return Audio creado o null si el tipo o la cantidad de campos no son válidos.
     * @throws NumberFormatException Si el número de episodio no es un entero válido.
     */
	
    public static Audio crearAudio(String linea) {

        String[] datos = linea.split(";", -1);

        if (datos.length != 6) {
            return null;
        }

        String tipo = datos[0].trim();

        if (tipo.equalsIgnoreCase("cancion")) {

            return new Cancion(
                    datos[1],
                    datos[4],
                    datos[5],
                    datos[2],
                    datos[3]
            );

        } else if (tipo.equalsIgnoreCase("podcast")) {

            return new EpisodioPodcast(
                    datos[1],
                    datos[4],
                    datos[5],
                    datos[2],
                    Integer.parseInt(datos[3])
            );
        }

        return null;
    }
}