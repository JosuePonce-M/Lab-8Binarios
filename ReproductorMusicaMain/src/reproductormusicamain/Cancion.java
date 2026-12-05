package reproductormusicamain;

public class Cancion {
      private String nombre;
    private String Nartista;
    private long duracion;
    private GeneroCancion genero;
    private String rutaAudio;
    private String rutaImagen; 
    
     public Cancion(String nombre, String artista, long duracion, GeneroCancion genero,
                   String rutaAudio, String rutaImagen) {
        this.nombre = nombre;
        this.Nartista = artista;
        this.duracion = duracion;
        this.genero = genero;
        this.rutaAudio = rutaAudio;
        this.rutaImagen = rutaImagen;
    }
       public String getNombre() {
        return nombre;
    }

    public String getArtista() {
        return Nartista;
    }

    public long getDuracion() {
        return duracion;
    }

    public GeneroCancion getGenero() {
        return genero;
    }

    public String getRutaAudio() {
        return rutaAudio;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    @Override
    public String toString() {
        return nombre + " - " + Nartista;
    }

}

