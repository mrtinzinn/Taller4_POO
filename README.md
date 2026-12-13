
# SPOOtify - Taller 4 POO

## Descripción del proyecto

SPOOtify es un reproductor de música y podcasts desarrollado en Java utilizando Programación Orientada a Objetos y una interfaz gráfica mediante Java Swing.

El programa permite reproducir audios locales, crear playlists, modificar el sonido mediante un ecualizador, visualizar los decibeles del audio y consultar estadísticas de reproducción mediante una sección Wrapped.

## Integrantes

- Nombre: Martin Alonso Hofer Ochoa
- RUT: 22.368.055-0
- Carrera: ICCI
- Usuario GitHub: mrtinzinn

## Funcionalidades

- Carga de canciones y podcasts desde biblioteca.txt.
- Búsqueda por título, artista y género.
- Creación y reproducción de múltiples playlists.
- Reproducción de archivos WAV.
- Visualización de portadas.
- Barra de progreso de reproducción.
- Controles de pausa, reanudación, anterior, siguiente y detener.
- Modos de reproducción normal, aleatorio y según duración.
- Reproducción automática y cíclica de podcasts.
- Ecualizador con ocho presets.
- Visualizador dinámico de decibeles.
- Estadísticas de reproducción mediante Wrapped.

## Estructura del proyecto

### Paquete dominio

Contiene las clases que representan los elementos principales del sistema.

- Audio.java
- Cancion.java
- EpisodioPodcast.java
- Playlist.java

### Paquete logica

Contiene la lógica y el funcionamiento del sistema.

- App.java
- Sistema.java
- SistemaImp.java
- Reproductor.java
- Ecualizador.java

### Paquete patrones

Contiene las interfaces y clases correspondientes a los patrones de diseño implementados.

- AudioFactory.java
- AudioVisitor.java
- WrappedVisitor.java
- ModoReproduccion.java
- ModoNormal.java
- ModoAleatorio.java
- ModoDuracion.java
- PresetEcualizador.java
- PresetBandas.java

### Paquete gui

Contiene las clases encargadas de la interfaz gráfica.

- VentanaPrincipal.java
- PanelBiblioteca.java
- PanelPlaylists.java
- PanelReproductor.java
- PanelPortada.java
- PanelEcualizador.java
- PanelVisualizador.java
- PanelWrapped.java

### Carpetas adicionales

- sonidos: contiene biblioteca.txt y los archivos de audio.
- portadas: contiene las imágenes correspondientes a los audios.

## Patrones de diseño

### Singleton

Implementado en SistemaImp para garantizar que exista una única instancia del sistema.

### Factory

Implementado mediante AudioFactory para crear objetos de tipo Cancion o EpisodioPodcast a partir de los datos del archivo biblioteca.txt.

### Visitor

Implementado mediante AudioVisitor y WrappedVisitor para recorrer los audios y calcular las estadísticas de reproducción.

### Strategy

Utilizado para intercambiar los modos de reproducción de las playlists y los presets del ecualizador sin modificar la estructura principal del reproductor.

## Ecualizador

El programa cuenta con ocho presets de ecualización:

| Preset | Graves | Medios | Agudos |
|---|---:|---:|---:|
| Flat | 1.0 | 1.0 | 1.0 |
| Bass Boost | 2.0 | 1.0 | 1.0 |
| High Boost | 1.0 | 1.0 | 2.0 |
| Vocal | 0.6 | 1.6 | 0.8 |
| Clásica | 1.2 | 1.0 | 1.5 |
| Jazz | 1.4 | 0.8 | 1.2 |
| Pop | 0.8 | 1.4 | 1.2 |
| Rock | 1.8 | 0.7 | 1.6 |

## Wrapped

La sección Wrapped permite consultar las siguientes estadísticas:

- Minutos totales reproducidos.
- Canción más escuchada.
- Canción más saltada.
- Artista favorito.
- Género favorito.

Las estadísticas se almacenan durante la ejecución del programa.

## Requisitos

- Java JDK 25.
- Eclipse IDE.
- Archivos de audio WAV.
- Imágenes PNG o JPG.

El proyecto utiliza librerías estándar de Java, como Java Swing, Java Sound, AWT e ImageIO.

No requiere librerías externas.

## Instrucciones de ejecución

1. Clonar o descargar el repositorio.
2. Abrir Eclipse IDE.
3. Seleccionar File > Import.
4. Seleccionar General > Existing Projects into Workspace.
5. Seleccionar la carpeta del proyecto.
6. Verificar que las carpetas sonidos y portadas estén ubicadas en la raíz.
7. Abrir la clase App.java del paquete logica.
8. Ejecutar mediante Run As > Java Application.

## Formato del archivo biblioteca.txt

Cada línea contiene los atributos del audio separados por punto y coma.

Formato para canciones:

    cancion;titulo;artista;genero;rutaSonido;rutaPortada

Formato para podcasts:

    podcast;tituloEpisodio;nombrePodcast;numeroEpisodio;rutaSonido;rutaPortada

Para incorporar nuevos audios se deben agregar los archivos en las carpetas correspondientes y actualizar biblioteca.txt.

Los archivos de audio deben ser propios o de dominio público, según las condiciones del taller.

Los episodios de podcast requieren sus respectivos archivos WAV para poder reproducirse.

## Documentación

El código se encuentra documentado mediante Javadoc.

El diagrama de clases UML se encuentra en el archivo Diagrama_Clases_SPOOtify.pdf, ubicado en la raíz del repositorio.

## Asignatura

Programación Orientada a Objetos.

## Aclaración.
Debido a que tuve problemas con la descarga de musica y podcast , en lo posible añadir mas musica y podcast modificando el txt para que funcione con normalidad.

Taller 4 - Segundo semestre 2026.
