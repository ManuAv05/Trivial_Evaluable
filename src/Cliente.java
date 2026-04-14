import java.io.*;
import java.net.*;

public class Cliente {
    public static void main(String[] args) {
        System.out.println("=============================");
        System.out.println("    TRIVIAL - CLIENTE");
        System.out.println("=============================");

        try {
            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));

            // Conectar al servidor automáticamente en modo local
            String ip = "localhost";
            Socket socket = new Socket(ip, 1234);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("Conectado al servidor!");

            // Enviar nick
            System.out.print("Introduce tu nick: ");
            String nick = teclado.readLine();
            out.println(nick);

            // Esperar bienvenida e inicio del juego
            String mensaje;
            boolean juegoIniciado = false;
            while (!juegoIniciado && (mensaje = in.readLine()) != null) {
                if (mensaje.startsWith("BIENVENIDO")) {
                    String[] partes = mensaje.split("\\|");
                    System.out.println("Bienvenido al Trivia, " + partes[1] + "!");
                } else if (mensaje.equals("ESPERA")) {
                    System.out.println("Esperando a que el administrador inicie la partida...");
                } else if (mensaje.equals("INICIO")) {
                    System.out.println("\n=====================");
                    System.out.println(" LA PARTIDA COMIENZA!");
                    System.out.println("=====================");
                    juegoIniciado = true;
                }
            }

            // Bucle del juego
            boolean juegoTerminado = false;
            while (!juegoTerminado && (mensaje = in.readLine()) != null) {

                if (mensaje.startsWith("PREGUNTA|")) {
                    // Parsear la pregunta
                    String[] partes = mensaje.split("\\|");
                    int numPregunta = Integer.parseInt(partes[1]);
                    String enunciado = partes[2];
                    String opA = partes[3];
                    String opB = partes[4];
                    String opC = partes[5];
                    String opD = partes[6];

                    // Mostrar la pregunta
                    System.out.println("\n=========================================");
                    System.out.println("  PREGUNTA " + numPregunta);
                    System.out.println("=========================================");
                    System.out.println(enunciado);
                    System.out.println("  a) " + opA);
                    System.out.println("  b) " + opB);
                    System.out.println("  c) " + opC);
                    System.out.println("  d) " + opD);
                    System.out.println("-----------------------------------------");
                    System.out.print("Tu respuesta (a/b/c/d): ");

                    // Leer respuesta del teclado
                    String respuesta = teclado.readLine();
                    out.println("RESPUESTA|" + respuesta.trim().toLowerCase());

                } else if (mensaje.startsWith("RANKING|")) {
                    // Parsear y mostrar ranking
                    String datos = mensaje.split("\\|")[1];
                    System.out.println("\n--- Ranking ---");
                    String[] jugadores = datos.split(",");
                    for (int i = 0; i < jugadores.length; i++) {
                        String[] info = jugadores[i].split(":");
                        System.out.println("  " + (i + 1) + ". " + info[0] + " - " + info[1] + " puntos");
                    }

                } else if (mensaje.startsWith("FIN|")) {
                    // Ranking final
                    String datos = mensaje.split("\\|")[1];
                    System.out.println("\n=============================");
                    System.out.println("     RESULTADO FINAL");
                    System.out.println("=============================");
                    String[] jugadores = datos.split(",");
                    for (int i = 0; i < jugadores.length; i++) {
                        String[] info = jugadores[i].split(":");
                        System.out.println("  " + (i + 1) + ". " + info[0] + " - " + info[1] + " puntos");
                    }

                } else if (mensaje.startsWith("GANADOR|")) {
                    // Mostrar ganador
                    String ganador = mensaje.split("\\|")[1];
                    System.out.println("\nGANADOR: " + ganador + "!");
                    System.out.println("=============================");
                    juegoTerminado = true;
                }
            }

            System.out.println("\nJuego terminado. Gracias por jugar!");
            in.close();
            out.close();
            socket.close();

        } catch (IOException e) {
            System.out.println("Error de conexion: " + e.getMessage());
        }
    }
}
