import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;

public class ServidorSwing extends JFrame implements ActionListener {
    
    // Variables globales (igual que en tu Servidor original de 8 puntos)
    static ArrayList<ClientHandler> jugadores = new ArrayList<>();
    static boolean juegoIniciado = false;
    static ServerSocket server;

    // UI
    private static JTextArea txtLog;
    private JButton btnStart;
    private JPanel panelPrincipal;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new ServidorSwing().setVisible(true);
            }
        });
    }

    public ServidorSwing() {
        super("Trivial en Red - Consola Servidor (Admin)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);

        // Estilo Hacker
        Color fondo = new Color(0, 0, 0); // Negro puro
        Color textoVerde = new Color(0, 255, 0); // Verde fosforo
        Font fuenteHacker = new Font("Monospaced", Font.BOLD, 14);

        panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBackground(fondo);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Letrero
        JLabel lblTitulo = new JLabel("=== CONSOLA DEL SERVIDOR ===", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 18));
        lblTitulo.setForeground(textoVerde);
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        // Zona de Log
        txtLog = new JTextArea();
        txtLog.setBackground(fondo);
        txtLog.setForeground(textoVerde);
        txtLog.setFont(fuenteHacker);
        txtLog.setEditable(false);
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBorder(BorderFactory.createLineBorder(textoVerde, 2));
        panelPrincipal.add(scroll, BorderLayout.CENTER);

        // Boton START
        btnStart = new JButton("> INIT SYSTEM (START)");
        btnStart.setFont(new Font("Monospaced", Font.BOLD, 18));
        btnStart.setBackground(new Color(0, 50, 0));
        btnStart.setForeground(textoVerde);
        btnStart.addActionListener(this); 
        panelPrincipal.add(btnStart, BorderLayout.SOUTH);

        add(panelPrincipal);

        arrancarServidorRed();
    }

    private void arrancarServidorRed() {
        try {
            server = new ServerSocket(1234);
            anadirLog("Servidor TRIVIAL iniciado en puerto 1234...");
            anadirLog("Esperando conexiones. Maximo 10 jugadores.");
            anadirLog("Presiona INIT SYSTEM cuando todos esten unidos.");
            anadirLog("---------------------------------------------");

            // Lanzamos al HiloAceptador a trabajar (como teniamos antes)
            HiloAceptador aceptador = new HiloAceptador(server);
            aceptador.start();

        } catch (IOException e) {
            anadirLog("ERROR: Fallo al arrancar en el puerto 1234.");
        }
    }

    // Unico Handler de botones
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnStart) {
            if (jugadores.isEmpty()) {
                anadirLog("!!! ATENCION: No hay jugadores en la red !!!");
            } else {
                iniciarJuego();
            }
        }
    }

    private void iniciarJuego() {
        juegoIniciado = true;
        btnStart.setEnabled(false);
        btnStart.setText("> SYSTEM RUNNING...");
        
        try {
            // Cerramos el server para que el HiloAceptador muera y no entren mas
            server.close(); 
        } catch (IOException e) {}

        anadirLog(">>> INICIANDO PARTIDA PARA " + jugadores.size() + " JUGADORES <<<");
        anadirLog("---------------------------------------------");

        // Creamos y arrancamos un hilo entero para las 5 preguntas y 30 segundos
        // para NO bloquear esta ventana gráfica de Admin
        HiloJuego hiloJuego = new HiloJuego();
        hiloJuego.start();
    }

    // Metodo estático comodin para actualizar el texto visible desde otros hilos
    public static void anadirLog(String texto) {
        if (txtLog != null) {
            txtLog.append(texto + "\n");
            // Autoscroll hacia abajo
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        }
    }

    // Funciones copiadas exactas de tu Servidor original estáticas para HiloJuego
    public static void enviarATodos(String mensaje) {
        for (int i = 0; i < jugadores.size(); i++) {
            jugadores.get(i).enviar(mensaje);
        }
    }

    public static String construirRanking() {
        ArrayList<ClientHandler> ordenados = new ArrayList<>();
        for (int i = 0; i < jugadores.size(); i++) {
            ordenados.add(jugadores.get(i));
        }

        // Burbuja
        for (int i = 0; i < ordenados.size() - 1; i++) {
            for (int j = 0; j < ordenados.size() - 1 - i; j++) {
                if (ordenados.get(j).puntuacion < ordenados.get(j + 1).puntuacion) {
                    ClientHandler temp = ordenados.get(j);
                    ordenados.set(j, ordenados.get(j + 1));
                    ordenados.set(j + 1, temp);
                }
            }
        }

        String ranking = "";
        for (int i = 0; i < ordenados.size(); i++) {
            if (i > 0) ranking += ",";
            ranking += ordenados.get(i).nick + ":" + ordenados.get(i).puntuacion;
        }
        return ranking;
    }
}
