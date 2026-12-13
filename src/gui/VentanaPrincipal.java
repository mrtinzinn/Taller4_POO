package gui;

import javax.swing.*;
import java.awt.*;

import logica.Sistema;

/**
 * Ventana principal que integra las pestañas de SPOOtify y mantiene visible el reproductor.
 */

public class VentanaPrincipal extends JFrame {

    private Sistema sistema;

    private JTabbedPane pestanas;

    /**
     * Construye la ventana, los paneles, los eventos de cambio de pestaña y el cierre del reproductor.
     *
     * @param sistema Sistema compartido por los paneles.
     */
    
    public VentanaPrincipal(Sistema sistema) {

        this.sistema = sistema;

        setTitle("SPOOtify");

        setSize(1100, 800);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel principal = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("SPOOtify");

        titulo.setFont(
                new Font("Arial", Font.BOLD, 26));

        titulo.setHorizontalAlignment(
                SwingConstants.CENTER);

        pestanas = new JTabbedPane();

        // Crear paneles

        PanelBiblioteca panelBiblioteca =
                new PanelBiblioteca(sistema);

        PanelPlaylists panelPlaylists =
                new PanelPlaylists(sistema);

        PanelReproductor panelReproductor =
                new PanelReproductor(sistema);

        PanelEcualizador panelEcualizador =
                new PanelEcualizador(
                        sistema.getReproductor());

        PanelWrapped panelWrapped =
                new PanelWrapped(sistema);

        // Agregar pestanas

        pestanas.addTab("Biblioteca", panelBiblioteca);

        pestanas.addTab("Playlists", panelPlaylists);

        pestanas.addTab("Ecualizador", panelEcualizador);

        pestanas.addTab("Wrapped", panelWrapped);

        // Actualizar contenido de las pestanas

        pestanas.addChangeListener(e -> {

            if (pestanas.getSelectedComponent()
                    == panelPlaylists) {

                panelPlaylists.cargarPlaylists();
            }

            if (pestanas.getSelectedComponent()
                    == panelWrapped) {

                panelWrapped.actualizarEstadisticas();
            }
        });

        // Cerrar reproductor al cerrar la ventana

        addWindowListener(new java.awt.event.WindowAdapter() {

        	/**
             * Libera los recursos del reproductor cuando se cierra la ventana.
             *
             * @param e Evento de cierre de la ventana.
             */
        	
            @Override
            public void windowClosing(
                    java.awt.event.WindowEvent e) {

                sistema.getReproductor().cerrar();
            }
        });

        // Distribucion principal

        principal.add(titulo, BorderLayout.NORTH);

        principal.add(pestanas, BorderLayout.CENTER);

        principal.add(
                panelReproductor, BorderLayout.SOUTH);

        add(principal);

        setVisible(true);
    }
}