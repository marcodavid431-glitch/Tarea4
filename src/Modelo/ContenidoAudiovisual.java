package Modelo;

public abstract class ContenidoAudiovisual {
    protected static int contar = 0;
    protected String titulo;
    protected double duracionEnMinutos;
    protected String genero;
    

    public ContenidoAudiovisual(String titulo, double duracionEnMinutos, String genero) {
        this.titulo = titulo;
        this.duracionEnMinutos = duracionEnMinutos;
        this.genero = genero;
    }

    // Getter y Setter para el campo 'titulo'
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    // Getter y Setter para el campo 'duracionEnMinutos'
    
    public double getDuracionMinutos() {
        return duracionEnMinutos;
    }

    public void setDuracionMinutos(int duracionEnMinutos) {
        this.duracionEnMinutos = duracionEnMinutos;
    }

    // Getter y Setter para el campo 'genero'
    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public static int getContar() {
        return contar;
    }

    public static void setContar(int contar) {
        ContenidoAudiovisual.contar = contar;
    }

    
    
    public abstract void mostrarDetalles();
    
}