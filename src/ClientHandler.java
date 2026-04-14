import java.io.*;
import java.net.*;
import javax.swing.SwingUtilities;

public class ClientHandler extends Thread {
    Socket cliente;
    BufferedReader in;
    PrintWriter out;
    String nick;
    int puntuacion = 0;
    String respuesta = null;
    boolean respondido = false;
    boolean esperandoRespuesta = false;
    boolean conectado = true;

    public ClientHandler(Socket socket) {
        this.cliente = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            out = new PrintWriter(cliente.getOutputStream(), true);

            // Leer el nick del jugador
            nick = in.readLine();
            if (nick == null || nick.trim().isEmpty()) {
                nick = "Jugador";
            }
            nick = nick.trim();

            System.out.println("Jugador '" + nick + "' conectado (" + ServidorSwing.jugadores.size() + "/10)");
            
            // Actualizar LOG del Servidor visualmente saltando hilos limpios
            SwingUtilities.invokeLater(new ActualizadorLogServidor(" > OK: Jugador '" + nick + "' unificado a la Red. Huecos Ocupados: " + ServidorSwing.jugadores.size() + "/10"));

            out.println("BIENVENIDO|" + nick);
            out.println("ESPERA");

            // Bucle principal - leer respuestas del cliente
            String linea;
            while ((linea = in.readLine()) != null) {
                if (esperandoRespuesta && !respondido && linea.startsWith("RESPUESTA|")) {
                    respuesta = linea;
                    respondido = true;
                }
            }

        } catch (IOException e) {
            SwingUtilities.invokeLater(new ActualizadorLogServidor(" > WARNING: Jugador '" + nick + "' desconectado en plena partida."));
        } finally {
            conectado = false;
            try {
                if (cliente != null) cliente.close();
            } catch (IOException e) {
                System.err.println("Error al cerrar el socket del cliente");
            }
        }
    }

    public void enviar(String mensaje) {
        if (conectado && out != null) {
            out.println(mensaje);
        }
    }
}
