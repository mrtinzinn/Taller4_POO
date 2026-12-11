package gui;

import javax.swing.*;
import java.awt.*;

import logica.Sistema;

public class VentanaPrincipal extends JFrame {

    private Sistema sistema;
    private JTabbedPane pestanas;

    public VentanaPrincipal(Sistema sistema) {

        this.sistema = sistema;

        setTitle("SPOOtify");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel principal = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("SPOOtify");

        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);

        pestanas = new JTabbedPane();

        PanelBiblioteca panelBiblioteca =
                new PanelBiblioteca(sistema);

        PanelPlaylists panelPlaylists =
                new PanelPlaylists(sistema);

        PanelReproductor panelReproductor =
                new PanelReproductor(sistema);

        pestanas.addTab("Biblioteca", panelBiblioteca);
        pestanas.addTab("Playlists", panelPlaylists);
        pestanas.addTab("Ecualizador", new JPanel());
        pestanas.addTab("Wrapped", new JPanel());

        pestanas.addChangeListener(e -> {

            panelPlaylists.cargarPlaylists();

        });

        principal.add(titulo, BorderLayout.NORTH);
        principal.add(pestanas, BorderLayout.CENTER);
        principal.add(panelReproductor, BorderLayout.SOUTH);

        add(principal);

        setVisible(true);
    }
}