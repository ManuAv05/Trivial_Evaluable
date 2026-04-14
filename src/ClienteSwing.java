import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClienteSwing extends JFrame implements ActionListener {

    // Componentes principales
    private JPanel panelPrincipal;
    private JLabel lblTitulo;
    private JTextArea txtEstado;

    // Login
    private JTextField txtNick;
    private JButton btnConectar;
    private JPanel panelLogin;

    // Juego
    private JPanel panelBotones;
    private JButton btnA, btnB, btnC, btnD;

    // Red
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public static void main(String[] args) {
        // Iniciar Swing correctamente
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new ClienteSwing().setVisible(true);
            }
        });
    }

    public ClienteSwing() {
        super("Trivial en Red - Nivel Java");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);

        // Estilo general (Hacker / Consola)
        Color fondo = new Color(0, 0, 0); // Negro puro
        Color textoVerde = new Color(0, 255, 0); // Verde fosforo
        Font fuenteHacker = new Font("Monospaced", Font.BOLD, 14);
        Font fuenteTitulo = new Font("Monospaced", Font.BOLD, 22);

        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBackground(fondo);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblTitulo = new JLabel("TRIVIAL MULTIJUGADOR");
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(textoVerde);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtEstado = new JTextArea("Introduce tu nick para conectar");
        txtEstado.setFont(fuenteHacker);
        txtEstado.setForeground(textoVerde);
        txtEstado.setBackground(fondo);
        txtEstado.setWrapStyleWord(true);
        txtEstado.setLineWrap(true);
        txtEstado.setEditable(false);
        txtEstado.setMargin(new Insets(10, 10, 10, 10));

        // Panel Login
        panelLogin = new JPanel();
        panelLogin.setBackground(fondo);
        txtNick = new JTextField(15);
        txtNick.setFont(fuenteHacker);
        txtNick.setBackground(new Color(20, 20, 20));
        txtNick.setForeground(textoVerde);
        txtNick.setCaretColor(textoVerde);
        
        btnConectar = new JButton("Conectar");
        btnConectar.addActionListener(this); // EventHandler = this (sin lambdas)
        btnConectar.setFont(fuenteHacker);
        btnConectar.setBackground(new Color(0, 100, 0)); // Verde oscuro fondo
        btnConectar.setForeground(textoVerde);
        panelLogin.add(txtNick);
        panelLogin.add(btnConectar);

        // Panel Botones de Respuesta (oculto inicio)
        panelBotones = new JPanel(new GridLayout(4, 1, 5, 5));
        panelBotones.setBackground(fondo);
        btnA = crearBotonUI("A");
        btnB = crearBotonUI("B");
        btnC = crearBotonUI("C");
        btnD = crearBotonUI("D");
        panelBotones.add(btnA);
        panelBotones.add(btnB);
        panelBotones.add(btnC);
        panelBotones.add(btnD);
        panelBotones.setVisible(false);

        // Espaciadores
        panelPrincipal.add(lblTitulo);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 20)));
        panelPrincipal.add(txtEstado);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 20)));
        panelPrincipal.add(panelLogin);
        panelPrincipal.add(panelBotones);

        add(panelPrincipal);
    }

    private JButton crearBotonUI(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Monospaced", Font.BOLD, 14));
        btn.addActionListener(this);
        btn.setBackground(new Color(0, 0, 0));
        btn.setForeground(new Color(0, 255, 0));
        return btn;
    }

    // Centraliza todos los clicks de botones sin usar clases anidadas
    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();

        if (origen == btnConectar) {
            conectarAlServidor();
        } else if (origen == btnA) {
            enviarRespuesta("a");
        } else if (origen == btnB) {
            enviarRespuesta("b");
        } else if (origen == btnC) {
            enviarRespuesta("c");
        } else if (origen == btnD) {
            enviarRespuesta("d");
        }
    }

    private void conectarAlServidor() {
        String nick = txtNick.getText().trim();
        if (nick.isEmpty()) return;

        try {
            socket = new Socket("localhost", 1234);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(nick);

            panelLogin.setVisible(false);
            txtEstado.setText("Conectado.\nEsperando a que el administrador escriba START...");

            HiloClienteRed hiloRed = new HiloClienteRed(in, this);
            hiloRed.start();

        } catch (IOException e) {
            txtEstado.setText("Error: Servidor no encontrado (localhost:1234)");
        }
    }

    private void enviarRespuesta(String letra) {
        if (out != null) {
            out.println("RESPUESTA|" + letra);
            txtEstado.setText("Respuesta '" + letra.toUpperCase() + "' enviada.\nEsperando resultados...");
            bloquearBotones();
        }
    }

    private void bloquearBotones() {
        btnA.setEnabled(false);
        btnB.setEnabled(false);
        btnC.setEnabled(false);
        btnD.setEnabled(false);
    }

    // Llamado por ActualizadorGUI usando SwingUtilities.invokeLater
    public void procesarMensajeServidor(String mensaje) {
        if (mensaje.equals("ERROR_DESCONEXION")) {
            txtEstado.setText("Conexion con el servidor perdida.");
            return;
        }

        if (mensaje.startsWith("BIENVENIDO|")) {
            // Confirmacion
        } else if (mensaje.equals("ESPERA")) {
            txtEstado.setText("Conectado.\nEsperando al comando START del servidor...");
        } else if (mensaje.equals("INICIO")) {
            txtEstado.setText("¡LA PARTIDA COMIENZA!");
        } else if (mensaje.startsWith("PREGUNTA|")) {
            mostrarPregunta(mensaje);
        } else if (mensaje.startsWith("RANKING|")) {
            mostrarRanking(mensaje, "--- RANKING PARCIAL ---");
        } else if (mensaje.startsWith("FIN|")) {
            mostrarRanking(mensaje, "=== RANKING FINAL ===");
            panelBotones.setVisible(false);
        } else if (mensaje.startsWith("GANADOR|")) {
            String ganador = mensaje.split("\\|")[1];
            txtEstado.setText(txtEstado.getText() + "\n\nGANADOR: " + ganador);
            txtEstado.setBackground(new Color(46, 204, 113));
            txtEstado.setForeground(Color.BLACK);
        }
    }

    private void mostrarPregunta(String mensaje) {
        String[] partes = mensaje.split("\\|");
        txtEstado.setText("PREGUNTA " + partes[1] + ":\n\n" + partes[2]);
        
        btnA.setText("A) " + partes[3]);
        btnB.setText("B) " + partes[4]);
        btnC.setText("C) " + partes[5]);
        btnD.setText("D) " + partes[6]);

        panelBotones.setVisible(true);
        btnA.setEnabled(true);
        btnB.setEnabled(true);
        btnC.setEnabled(true);
        btnD.setEnabled(true);
    }

    private void mostrarRanking(String mensaje, String titulo) {
        panelBotones.setVisible(false);
        String datos = mensaje.split("\\|")[1];
        String texto = titulo + "\n\n";
        
        String[] jugadores = datos.split(",");
        for (int i = 0; i < jugadores.length; i++) {
            String[] info = jugadores[i].split(":");
            texto += (i + 1) + ". " + info[0] + " - " + info[1] + " pts\n";
        }
        
        txtEstado.setText(texto);
    }
}
