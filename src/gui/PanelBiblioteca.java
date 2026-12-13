package gui;

import javax.swing.*;
import java.awt.*;

import dominio.Audio;
import dominio.Cancion;
import logica.Sistema;

/**
 * Presenta los audios de la biblioteca y permite buscarlos, reproducirlos y agregar canciones a playlists.
 */

public class PanelBiblioteca extends JPanel {

    private Sistema sistema;

    private DefaultListModel<Audio> modelo;
    private JList<Audio> listaAudios;

    private JTextField buscador;

    private JButton btnBuscar;
    private JButton btnReproducir;
    private JButton btnAgregarPlaylist;

    /**
     * Construye la lista, los controles de búsqueda y sus eventos.
     *
     * @param sistema Sistema que proporciona los audios y operaciones.
     */
    
    public PanelBiblioteca(Sistema sistema) {

        this.sistema = sistema;

        setLayout(new BorderLayout(10, 10));

        modelo = new DefaultListModel<Audio>();

        listaAudios = new JList<Audio>(modelo);

        listaAudios.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        buscador = new JTextField();

        btnBuscar = new JButton("Buscar");

        btnReproducir = new JButton("Reproducir");

        btnAgregarPlaylist = new JButton("Agregar a playlist");

        // Panel superior

        JPanel panelSuperior = new JPanel(new BorderLayout());

        panelSuperior.add(new JLabel("Buscar: "), BorderLayout.WEST);

        panelSuperior.add(buscador, BorderLayout.CENTER);

        panelSuperior.add(btnBuscar, BorderLayout.EAST);

        // Panel inferior

        JPanel panelInferior = new JPanel();

        panelInferior.add(btnReproducir);

        panelInferior.add(btnAgregarPlaylist);

        // Distribucion de los componentes

        add(panelSuperior, BorderLayout.NORTH);

        add(new JScrollPane(listaAudios), BorderLayout.CENTER);

        add(panelInferior, BorderLayout.SOUTH);

        // Eventos del buscador

        btnBuscar.addActionListener(e -> cargarAudios());

        buscador.addActionListener(e -> cargarAudios());

        // Evento reproducir desde la biblioteca

        btnReproducir.addActionListener(e -> {

            Audio seleccionado = listaAudios.getSelectedValue();

            if (seleccionado != null) {

                sistema.getReproductor().reproducirDesdeBiblioteca(
                        seleccionado, sistema.getBiblioteca());

            } else {

                JOptionPane.showMessageDialog(this,
                        "Seleccione un audio");
            }
        });

        // Evento agregar a playlist

        btnAgregarPlaylist.addActionListener(e -> agregarAPlaylist());

        cargarAudios();
    }

    /**
     * Actualiza la lista visible con los resultados del texto de búsqueda.
     */

    private void cargarAudios() {

        modelo.clear();

        for (Audio audio : sistema.buscarAudios(buscador.getText())) {

            modelo.addElement(audio);
        }
    }

    /**
     * Comprueba la selección y permite incorporar una canción a una playlist existente.
     */

    private void agregarAPlaylist() {

        Audio seleccionado = listaAudios.getSelectedValue();

        if (seleccionado == null) {

            JOptionPane.showMessageDialog(this,
                    "Seleccione una cancion");

            return;
        }

        if (!(seleccionado instanceof Cancion)) {

            JOptionPane.showMessageDialog(this,
                    "No se pueden agregar podcasts");

            return;
        }

        if (sistema.getPlaylists().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Primero debe crear una playlist");

            return;
        }

        String[] nombres = new String[sistema.getPlaylists().size()];

        for (int i = 0; i < nombres.length; i++) {

            nombres[i] = sistema.getPlaylists().get(i).getNombre();
        }

        String nombre = (String) JOptionPane.showInputDialog(
                this,
                "Seleccione una playlist",
                "Agregar cancion",
                JOptionPane.QUESTION_MESSAGE,
                null,
                nombres,
                nombres[0]);

        if (nombre != null) {

            sistema.agregarCancionPlaylist(
                    nombre, (Cancion) seleccionado);

            JOptionPane.showMessageDialog(this,
                    "Cancion agregada correctamente");
        }
    }
}