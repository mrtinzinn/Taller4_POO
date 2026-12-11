//Martin Hofer Ochoa - 22.368.055-0 - ICCI
package logica;

import gui.VentanaPrincipal;
import javax.swing.SwingUtilities;

public class App {

    public static void main(String[] args) {

        Sistema sistema = SistemaImp.getInstancia();

        sistema.cargarBiblioteca("sonidos/biblioteca.txt");

        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal(sistema);
        });
    }
}