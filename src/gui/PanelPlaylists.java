package gui;

import javax.swing.*;
import java.awt.*;

import dominio.Cancion;
import dominio.Playlist;
import logica.Sistema;

/**
 * Presenta las playlists y sus canciones y ofrece controles de creación y reproducción.
 */

public class PanelPlaylists extends JPanel {

    private Sistema sistema;

    private DefaultListModel<String> modeloPlaylists;
    private DefaultListModel<Cancion> modeloCanciones;

    private JList<String> listaPlaylists;
    private JList<Cancion> listaCanciones;

    private JButton btnCrear;
    private JButton btnActualizar;
    private JButton btnReproducir;

    /**
     * Construye las listas, botones y eventos de gestión de playlists.
     *
     * @param sistema Sistema que administra las playlists.
     */
    
    public PanelPlaylists(Sistema sistema) {

        this.sistema = sistema;

        setLayout(new BorderLayout(10, 10));

        modeloPlaylists = new DefaultListModel<>();
        modeloCanciones = new DefaultListModel<>();

        listaPlaylists = new JList<>(modeloPlaylists);
        listaCanciones = new JList<>(modeloCanciones);

        listaPlaylists.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        btnCrear = new JButton("Crear playlist");
        btnActualizar = new JButton("Actualizar");
        btnReproducir = new JButton("Reproducir playlist");

    

        JPanel panelListas = new JPanel(
                new GridLayout(1, 2, 10, 10));

        JScrollPane scrollPlaylists =
                new JScrollPane(listaPlaylists);

        JScrollPane scrollCanciones =
                new JScrollPane(listaCanciones);

        scrollPlaylists.setBorder(
                BorderFactory.createTitledBorder("Mis playlists"));

        scrollCanciones.setBorder(
                BorderFactory.createTitledBorder("Canciones"));

        panelListas.add(scrollPlaylists);
        panelListas.add(scrollCanciones);

       

        JPanel panelBotones = new JPanel();

        panelBotones.add(btnCrear);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnReproducir);

        add(panelListas, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

      

        btnCrear.addActionListener(e -> {

            String nombre = JOptionPane.showInputDialog(
                    this, "Ingrese el nombre de la playlist");

            if (nombre != null && !nombre.trim().isEmpty()) {

                sistema.crearPlaylist(nombre.trim());

                cargarPlaylists();

                listaPlaylists.setSelectedValue(
                        nombre.trim(), true);
            }
        });

     

        btnActualizar.addActionListener(e -> {
            cargarPlaylists();
        });

       

        listaPlaylists.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                cargarCanciones();

            }
        });

       

        btnReproducir.addActionListener(e -> {

            String nombre = listaPlaylists.getSelectedValue();

            if (nombre == null) {

                JOptionPane.showMessageDialog(this,
                        "Seleccione una playlist");

                return;
            }

            Playlist playlist = sistema.buscarPlaylist(nombre);

            if (playlist == null || playlist.getCanciones().isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "La playlist esta vacia");

                return;
            }

            sistema.getReproductor().reproducirPlaylist(
                    playlist.getCanciones());
        });

        cargarPlaylists();
    }

    /**
     * Actualiza los nombres visibles de las playlists y conserva la selección cuando corresponde.
     */
    
    public void cargarPlaylists() {

        String seleccion = listaPlaylists.getSelectedValue();

        modeloPlaylists.clear();

        for (Playlist playlist : sistema.getPlaylists()) {

            modeloPlaylists.addElement(playlist.getNombre());

        }

        if (seleccion != null) {

            listaPlaylists.setSelectedValue(seleccion, true);

        }

        cargarCanciones();
    }

    /**
     * Actualiza las canciones visibles de la playlist seleccionada.
     */
    
    private void cargarCanciones() {

        modeloCanciones.clear();

        String nombre = listaPlaylists.getSelectedValue();

        if (nombre != null) {

            Playlist playlist = sistema.buscarPlaylist(nombre);

            if (playlist != null) {

                for (Cancion cancion : playlist.getCanciones()) {

                    modeloCanciones.addElement(cancion);

                }
            }
        }
    }
}