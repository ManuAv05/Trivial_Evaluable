public class ActualizadorGUI implements Runnable {
    private ClienteSwing gui;
    private String mensaje;

    public ActualizadorGUI(ClienteSwing gui, String mensaje) {
        this.gui = gui;
        this.mensaje = mensaje;
    }

    @Override
    public void run() {
        gui.procesarMensajeServidor(mensaje);
    }
}
