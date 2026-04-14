import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class HiloAceptador extends Thread {
    ServerSocket server;

    public HiloAceptador(ServerSocket server) {
        this.server = server;
    }

    @Override
    public void run() {
        try {
            while (!ServidorSwing.juegoIniciado && ServidorSwing.jugadores.size() < 10) {
                Socket socket = server.accept();
                if (ServidorSwing.juegoIniciado) {
                    socket.close();
                    break;
                }
                ClientHandler handler = new ClientHandler(socket);
                ServidorSwing.jugadores.add(handler);
                handler.start();
            }
        } catch (IOException e) {
            // El ServerSocket se cerrará forzosamente al escribir START y saltará aquí
        }
    }
}
