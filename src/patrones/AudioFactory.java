package patrones;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;

public class AudioFactory {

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