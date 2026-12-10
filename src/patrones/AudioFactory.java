package patrones;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;

public class AudioFactory {

    public static Audio crearAudio(String linea) {

        String[] datos = linea.split(";");

        if (datos.length != 6) {
            return null;
        }

        if (datos[0].equalsIgnoreCase("cancion")) {

            

        } else if (datos[0].equalsIgnoreCase("podcast")) {

           

        }

        return null;
    }
}