package reproductormusicamain;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class GestorPlaylist {
    private String rutaArchivo;

    public GestorPlaylist() {
        rutaArchivo = "playlist.dat";
    } 
    
    public void guardar(ArrayList<Cancion> lista) throws IOException {
        RandomAccessFile archivo = new RandomAccessFile(rutaArchivo, "rw");
        archivo.setLength(0);
        archivo.seek(0);

        archivo.writeInt(lista.size());

        for (int i = 0; i < lista.size(); i++) {
            Cancion c = lista.get(i);
            archivo.writeUTF(c.getNombre());
            archivo.writeUTF(c.getArtista());
            archivo.writeLong(c.getDuracion());
            archivo.writeUTF(c.getGenero().name());
            archivo.writeUTF(c.getRutaAudio());
            archivo.writeUTF(c.getRutaImagen());
        }

        archivo.close();
    }

    public ArrayList<Cancion> cargarM() throws IOException {
        ArrayList<Cancion> lista = new ArrayList<>();

        File archivo = new File(rutaArchivo);
        if (archivo.exists() == false) {
            return lista;
        }

        RandomAccessFile Archivo = new RandomAccessFile(rutaArchivo, "r");
        Archivo.seek(0);

        int cantidad = Archivo.readInt();

        for (int i = 0; i < cantidad; i++) {
            String nombre = Archivo.readUTF();
            String artista = Archivo.readUTF();
            long duracion = Archivo.readLong();
            GeneroCancion genero = GeneroCancion.valueOf(Archivo.readUTF());
            String rutaAudio = Archivo.readUTF();
            String rutaImagen = Archivo.readUTF();

            Cancion c = new Cancion(nombre, artista, duracion, genero, rutaAudio, rutaImagen);
            lista.add(c);
        }

        Archivo.close();
        return lista;
    }

    
}
