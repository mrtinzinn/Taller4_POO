//Martin Alonso Hofer Ochoa - 22.368.055-0 - ICCI
package logica;

import gui.VentanaPrincipal;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de SPOOtify, responsable de iniciar el sistema y la interfaz gráfica.
 */

public class App {

	 /**
     * Carga la biblioteca y crea la ventana principal en el hilo de eventos de Swing.
     *
     * @param args Argumentos de línea de comandos, no utilizados.
     */
	
    public static void main(String[] args) {

        Sistema sistema = SistemaImp.getInstancia();

        sistema.cargarBiblioteca("sonidos/biblioteca.txt");

        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal(sistema);
        });
    }
}