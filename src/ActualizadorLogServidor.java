import javax.swing.SwingUtilities;

public class ActualizadorLogServidor implements Runnable {
    private String mensaje;

    public ActualizadorLogServidor(String mensaje) {
        this.mensaje = mensaje;
    }

    @Override
    public void run() {
        ServidorSwing.anadirLog(mensaje);
    }
}
