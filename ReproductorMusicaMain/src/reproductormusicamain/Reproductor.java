
package reproductormusicamain;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class Reproductor {

    private Clip cancionActual;

    public Reproductor() {
        cancionActual = null;
    }

    public void cargarcancion(String rutaAudio) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        cerrar();

        AudioInputStream audio = AudioSystem.getAudioInputStream(new File(rutaAudio));
        cancionActual = AudioSystem.getClip();
        cancionActual.open(audio);
    }

    public void play() {
        if (cancionActual == null) {
            return;
        }
        cancionActual.start();
    }

    public void pause() {
        if (cancionActual == null) {
            return;
        }
        cancionActual.stop();
    }

    public void stop() {
        if (cancionActual == null) {
            return;
        }
        cancionActual.stop();
        cancionActual.setMicrosecondPosition(0);
    }

    public void cerrar() {
        if (cancionActual == null) {
            return;
        }
        cancionActual.stop();
        cancionActual.close();
        cancionActual = null;
    }

    public long calcularDuracion(String rutaAudio) throws UnsupportedAudioFileException, IOException {
        AudioInputStream audio = AudioSystem.getAudioInputStream(new File(rutaAudio));
        AudioFormat formato = audio.getFormat();

        long frames = audio.getFrameLength();
        float framesPorSegundo = formato.getFrameRate();
        long segundos = (long) (frames / framesPorSegundo);

        audio.close();
        return segundos;
    }

    public long getSegundoActual() {
        if (cancionActual == null) {
            return 0;
        }
        return cancionActual.getMicrosecondPosition() / 1000000;
    }

    public boolean estaSonando() {
        if (cancionActual == null) {
            return false;
        }
        return cancionActual.isRunning();
    }
}
