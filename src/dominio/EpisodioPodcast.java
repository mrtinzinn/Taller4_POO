package dominio;

public class EpisodioPodcast extends Audio{

	private String nombrePodcast;
	private int numeroEpisodio;
	
	
	public EpisodioPodcast(String titulo, String rutaSonido, String rutaPortada, String nombrePodcast,
			int numeroEpisodio) {
		super(titulo, rutaSonido, rutaPortada);
		this.nombrePodcast = nombrePodcast;
		this.numeroEpisodio = numeroEpisodio;
	}


	public String getNombrePodcast() {
		return nombrePodcast;
	}


	public int getNumeroEpisodio() {
		return numeroEpisodio;
	}
	
	
	

}
