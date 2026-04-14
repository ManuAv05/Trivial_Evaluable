import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class HiloJuego extends Thread {

    @Override
    public void run() {
        try {
            // Pausa previa
            Thread.sleep(2000);

            // Obtener preguntas
            ArrayList<Pregunta> preguntas = Pregunta.getPreguntas();

            for (int i = 0; i < preguntas.size(); i++) {
                Pregunta p = preguntas.get(i);

                // Resetear de todos
                for (int j = 0; j < ServidorSwing.jugadores.size(); j++) {
                    ClientHandler ch = ServidorSwing.jugadores.get(j);
                    ch.respuesta = null;
                    ch.respondido = false;
                    ch.esperandoRespuesta = true;
                }

                // Enviar la pregunta
                String msgPregunta = "PREGUNTA|" + (i + 1) + "|" + p.enunciado + "|"
                        + p.opcionA + "|" + p.opcionB + "|" + p.opcionC + "|" + p.opcionD;
                ServidorSwing.enviarATodos(msgPregunta);

                SwingUtilities.invokeLater(new ActualizadorLogServidor(" > [ROBOT] ENVIANDO PREGUNTA " + (i + 1) + "/" + preguntas.size() + "..."));
                SwingUtilities.invokeLater(new ActualizadorLogServidor(" > " + p.enunciado + " (Correcta: " + p.respuestaCorrecta.toUpperCase() + ")"));

                // Timer 30 segundos
                long inicio = System.currentTimeMillis();
                int tiempoLimite = 30000;
                while (System.currentTimeMillis() - inicio < tiempoLimite) {
                    boolean todosRespondieron = true;
                    for (int j = 0; j < ServidorSwing.jugadores.size(); j++) {
                        ClientHandler ch = ServidorSwing.jugadores.get(j);
                        if (ch.conectado && !ch.respondido) {
                            todosRespondieron = false;
                            break;
                        }
                    }
                    if (todosRespondieron) {
                        SwingUtilities.invokeLater(new ActualizadorLogServidor(" > [ROBOT] Todos han respondido a tiempo."));
                        break;
                    }
                    Thread.sleep(500);
                }

                // Fin de espera
                for (int j = 0; j < ServidorSwing.jugadores.size(); j++) {
                    ServidorSwing.jugadores.get(j).esperandoRespuesta = false;
                }

                // Validar
                SwingUtilities.invokeLater(new ActualizadorLogServidor(" > === RESULTADOS P" + (i + 1) + " ==="));
                for (int j = 0; j < ServidorSwing.jugadores.size(); j++) {
                    ClientHandler ch = ServidorSwing.jugadores.get(j);
                    if (!ch.conectado) {
                        SwingUtilities.invokeLater(new ActualizadorLogServidor("   - " + ch.nick + " : DESCONECTADO"));
                        continue;
                    }

                    if (ch.respondido && ch.respuesta != null) {
                        String[] partes = ch.respuesta.split("\\|");
                        if (partes.length >= 2) {
                            String letra = partes[1].trim().toLowerCase();
                            if (letra.equals(p.respuestaCorrecta.toLowerCase())) {
                                ch.puntuacion++;
                                SwingUtilities.invokeLater(new ActualizadorLogServidor("   - " + ch.nick + " : CORRECTO (" + letra + ")"));
                            } else {
                                SwingUtilities.invokeLater(new ActualizadorLogServidor("   - " + ch.nick + " : ERROR (" + letra + ")"));
                            }
                        }
                    } else {
                        SwingUtilities.invokeLater(new ActualizadorLogServidor("   - " + ch.nick + " : SIN RESPUESTA / TIMEOUT"));
                    }
                }

                // Ranking Parcial
                String ranking = ServidorSwing.construirRanking();
                ServidorSwing.enviarATodos("RANKING|" + ranking);

                SwingUtilities.invokeLater(new ActualizadorLogServidor(" > === RANKING ACTUALIZADO ==="));
                String[] pts = ranking.split(",");
                for (int z = 0; z < pts.length; z++) {
                    String finalPt = pts[z];
                    SwingUtilities.invokeLater(new ActualizadorLogServidor("   " + (z + 1) + ". " + finalPt));
                }

                if (i < preguntas.size() - 1) {
                    Thread.sleep(3000); // Pausa entre rondas
                }
            }

            // Fin partida
            String rankingFinal = ServidorSwing.construirRanking();
            ServidorSwing.enviarATodos("FIN|" + rankingFinal);

            // Ganador
            if (!ServidorSwing.jugadores.isEmpty()) {
                ClientHandler ganador = ServidorSwing.jugadores.get(0);
                for (int j = 1; j < ServidorSwing.jugadores.size(); j++) {
                    if (ServidorSwing.jugadores.get(j).puntuacion > ganador.puntuacion) {
                        ganador = ServidorSwing.jugadores.get(j);
                    }
                }
                ServidorSwing.enviarATodos("GANADOR|" + ganador.nick);

                // --- MEJORA: GUARDADO EN ARCHIVO ---
                try {
                    java.io.FileWriter fw = new java.io.FileWriter("registro_partidas.txt", true); // true = append
                    java.io.BufferedWriter bw = new java.io.BufferedWriter(fw);
                    java.io.PrintWriter pw = new java.io.PrintWriter(bw);
                    pw.println("=== NUEVA PARTIDA TERMINADA ===");
                    pw.println("Ganador Oficial: " + ganador.nick.toUpperCase() + " con " + ganador.puntuacion + " puntos.");
                    pw.println("RANKING TOTAL:");
                    String[] ptsFile = rankingFinal.split(",");
                    for (int z = 0; z < ptsFile.length; z++) {
                        pw.println( (z + 1) + ". " + ptsFile[z]);
                    }
                    pw.println("===============================\n");
                    pw.close();
                    SwingUtilities.invokeLater(new ActualizadorLogServidor(" > [MEJORA] LOG EXPORTADO A: registro_partidas.txt"));
                } catch (Exception e) {
                    SwingUtilities.invokeLater(new ActualizadorLogServidor(" > ERROR GUARDANDO REGISTRO: " + e.getMessage()));
                }

                SwingUtilities.invokeLater(new ActualizadorLogServidor("---------------------------------------------"));
                SwingUtilities.invokeLater(new ActualizadorLogServidor(" > GANADOR FINAL: " + ganador.nick.toUpperCase() + " (" + ganador.puntuacion + " pts)"));
                SwingUtilities.invokeLater(new ActualizadorLogServidor(" > SYSTEM SHUTDOWN. FIN DE PARTIDA."));
            }

        } catch (InterruptedException e) {
            SwingUtilities.invokeLater(new ActualizadorLogServidor(" > FATAL ERROR: Hilo del juego interrumpido."));
        }
    }
}
