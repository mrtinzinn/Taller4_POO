package patrones;

import java.util.List;
import java.util.Collections;
import dominio.Audio;

public class ModoAleatorio implements ModoReproduccion {

    @Override
    public void ordenar(List<Audio> audios) {

        Collections.shuffle(audios);
    }
}