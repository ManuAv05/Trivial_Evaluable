import java.io.BufferedReader;
import java.io.IOException;
import javax.swing.SwingUtilities;

public class HiloClienteRed extends Thread {
    private BufferedReader in;
    private ClienteSwing gui;

    public HiloClienteRed(BufferedReader in, ClienteSwing gui) {
        this.in = in;
        this.gui = gui;
    }

    @Override
    public void run() {
        try {
            String mensaje;
            while ((mensaje = in.readLine()) != null) {
                // Pasamos el mensaje a la interfaz grafica con SwingUtilities
                ActualizadorGUI actualizador = new ActualizadorGUI(gui, mensaje);
                SwingUtilities.invokeLater(actualizador);
            }
        } catch (IOException e) {
            ActualizadorGUI actualizadorError = new ActualizadorGUI(gui, "ERROR_DESCONEXION");
            SwingUtilities.invokeLater(actualizadorError);
        }
    }
}
