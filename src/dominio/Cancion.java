package dominio;

public class Cancion extends Audio{

	private String artista;
	private String genero;
	
	public Cancion(String titulo, String rutaSonido, String rutaPortada, String artista, String genero) {
		super(titulo, rutaSonido, rutaPortada);
		this.artista = artista;
		this.genero = genero;
	}

	public String getArtista() {
		return artista;
	}

	public String getGenero() {
		return genero;
	}
	
	

	

}
