package dominio;

public abstract class Audio {
	
	private String titulo;
	private String rutaSonido;
	private String rutaPortada;
	
	public Audio(String titulo, String rutaSonido, String rutaPortada) {
		this.titulo = titulo;
		this.rutaSonido = rutaSonido;
		this.rutaPortada = rutaPortada;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getRutaSonido() {
		return rutaSonido;
	}

	public String getRutaPortada() {
		return rutaPortada;
	}
	
	@Override
	public String toString() {
	    return titulo;
	}
	

}
