package gui;

import javax.swing.*;
import java.awt.*;

import dominio.Cancion;

import logica.Sistema;

import patrones.WrappedVisitor;

/**
 * Muestra las cinco estadísticas de escucha obtenidas mediante el sistema.
 */

public class PanelWrapped extends JPanel {

    private Sistema sistema;

    private JLabel lblMinutos;

    private JLabel lblMasReproducida;
    private JLabel lblCantidadReproducciones;

    private JLabel lblMasSaltada;
    private JLabel lblCantidadSaltos;

    private JLabel lblArtista;
    private JLabel lblReproduccionesArtista;

    private JLabel lblGenero;
    private JLabel lblReproduccionesGenero;

    private JButton btnActualizar;

    // Colores

    private final Color FONDO = new Color(18, 18, 18);

    private final Color TARJETA = new Color(36, 36, 36);

    private final Color VERDE = new Color(30, 215, 96);

    private final Color GRIS = new Color(180, 180, 180);

    /**
     * Construye las tarjetas, las etiquetas y el botón de actualización de estadísticas.
     *
     * @param sistema Sistema que calcula Wrapped.
     */
    
    public PanelWrapped(Sistema sistema) {

        this.sistema = sistema;

        setLayout(new BorderLayout(15, 15));

        setBackground(FONDO);

        setBorder(BorderFactory.createEmptyBorder(
                15, 20, 15, 20));

        // Titulo

        JLabel titulo = new JLabel("Tu SPOOtify Wrapped");

        titulo.setFont(new Font("Arial", Font.BOLD, 26));

        titulo.setForeground(VERDE);

        titulo.setHorizontalAlignment(
                SwingConstants.CENTER);

        // Crear etiquetas

        lblMinutos = crearEtiquetaValor("0.00 minutos");

        lblMinutos.setFont(
                new Font("Arial", Font.BOLD, 30));

        lblMinutos.setForeground(VERDE);

        lblMasReproducida = crearEtiquetaValor("Sin datos");

        lblCantidadReproducciones =
                crearEtiquetaDetalle("0 reproducciones");

        lblMasSaltada = crearEtiquetaValor("Sin datos");

        lblCantidadSaltos =
                crearEtiquetaDetalle("0 saltos");

        lblArtista = crearEtiquetaValor("Sin datos");

        lblReproduccionesArtista =
                crearEtiquetaDetalle("0 reproducciones");

        lblGenero = crearEtiquetaValor("Sin datos");

        lblReproduccionesGenero =
                crearEtiquetaDetalle("0 reproducciones");

        // Tarjeta de minutos

        JPanel tarjetaMinutos = crearTarjeta(
                "Tiempo total escuchado",
                lblMinutos,
                crearEtiquetaDetalle("Canciones y podcasts"));

        // Tarjetas de estadisticas

        JPanel tarjetaCancion = crearTarjeta(
                "Cancion mas escuchada",
                lblMasReproducida,
                lblCantidadReproducciones);

        JPanel tarjetaSaltada = crearTarjeta(
                "Cancion mas saltada",
                lblMasSaltada,
                lblCantidadSaltos);

        JPanel tarjetaArtista = crearTarjeta(
                "Artista favorito",
                lblArtista,
                lblReproduccionesArtista);

        JPanel tarjetaGenero = crearTarjeta(
                "Genero favorito",
                lblGenero,
                lblReproduccionesGenero);

        // Cuadricula de tarjetas

        JPanel panelEstadisticas = new JPanel(
                new GridLayout(2, 2, 12, 12));

        panelEstadisticas.setBackground(FONDO);

        panelEstadisticas.add(tarjetaCancion);

        panelEstadisticas.add(tarjetaSaltada);

        panelEstadisticas.add(tarjetaArtista);

        panelEstadisticas.add(tarjetaGenero);

        // Panel superior

        JPanel panelSuperior = new JPanel(
                new BorderLayout(10, 10));

        panelSuperior.setBackground(FONDO);

        panelSuperior.add(titulo, BorderLayout.NORTH);

        panelSuperior.add(
                tarjetaMinutos, BorderLayout.CENTER);

        // Boton actualizar

        btnActualizar = new JButton(
                "Actualizar estadisticas");

        btnActualizar.setBackground(VERDE);

        btnActualizar.setForeground(Color.BLACK);

        btnActualizar.setFont(
                new Font("Arial", Font.BOLD, 14));

        btnActualizar.setFocusPainted(false);

        btnActualizar.setOpaque(true);

        btnActualizar.setContentAreaFilled(true);

        btnActualizar.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 20, 10, 20));

        btnActualizar.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        // Panel inferior

        JPanel panelInferior = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        panelInferior.setBackground(FONDO);

        panelInferior.add(btnActualizar);

        // Distribucion general

        add(panelSuperior, BorderLayout.NORTH);

        add(panelEstadisticas, BorderLayout.CENTER);

        add(panelInferior, BorderLayout.SOUTH);

        // Evento del boton

        btnActualizar.addActionListener(e -> {

            actualizarEstadisticas();
        });

        actualizarEstadisticas();
    }

    /**
     * Construye una etiqueta centrada para el valor principal.
     *
     * @param texto Texto inicial de la etiqueta.
     * @return Etiqueta de valor configurada.
     */

    private JLabel crearEtiquetaValor(String texto) {

        JLabel etiqueta = new JLabel(
                texto, SwingConstants.CENTER);

        etiqueta.setFont(
                new Font("Arial", Font.BOLD, 20));

        etiqueta.setForeground(Color.WHITE);

        return etiqueta;
    }

    /**
     * Construye una etiqueta centrada para información secundaria.
     *
     * @param texto Texto inicial de la etiqueta.
     * @return Etiqueta de detalle configurada.
     */

    private JLabel crearEtiquetaDetalle(String texto) {

        JLabel etiqueta = new JLabel(
                texto, SwingConstants.CENTER);

        etiqueta.setFont(
                new Font("Arial", Font.PLAIN, 13));

        etiqueta.setForeground(GRIS);

        return etiqueta;
    }

    /**
     * Organiza el título, valor y detalle de una estadística en un panel.
     *
     * @param titulo Título de la estadística.
     * @param valor Etiqueta del valor principal.
     * @param detalle Etiqueta del detalle.
     * @return Panel de la tarjeta.
     */

    private JPanel crearTarjeta(String titulo,
            JLabel valor, JLabel detalle) {

        JPanel tarjeta = new JPanel(
                new GridLayout(3, 1, 5, 5));

        tarjeta.setBackground(TARJETA);

        tarjeta.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 10, 10, 10));

        JLabel etiquetaTitulo = new JLabel(
                titulo, SwingConstants.CENTER);

        etiquetaTitulo.setFont(
                new Font("Arial", Font.BOLD, 14));

        etiquetaTitulo.setForeground(VERDE);

        tarjeta.add(etiquetaTitulo);

        tarjeta.add(valor);

        tarjeta.add(detalle);

        return tarjeta;
    }

    /**
     * Solicita las estadísticas del sistema y actualiza las tarjetas, considerando la ausencia de datos.
     */

    public void actualizarEstadisticas() {

        WrappedVisitor wrapped = sistema.obtenerWrapped();

        // Minutos totales

        lblMinutos.setText(String.format(
                "%.2f minutos",
                wrapped.getMinutosTotales()));

        // Cancion mas reproducida

        Cancion masReproducida =
                wrapped.getMasReproducida();

        if (masReproducida != null) {

            lblMasReproducida.setText(
                    masReproducida.getTitulo());

            lblCantidadReproducciones.setText(
                    masReproducida.getReproducciones()
                    + " reproducciones");

        } else {

            lblMasReproducida.setText("Sin datos");

            lblCantidadReproducciones.setText(
                    "0 reproducciones");
        }

        // Cancion mas saltada

        Cancion masSaltada = wrapped.getMasSaltada();

        if (masSaltada != null) {

            lblMasSaltada.setText(
                    masSaltada.getTitulo());

            lblCantidadSaltos.setText(
                    masSaltada.getSaltos() + " saltos");

        } else {

            lblMasSaltada.setText("Sin datos");

            lblCantidadSaltos.setText("0 saltos");
        }

        // Artista favorito

        lblArtista.setText(
                wrapped.getArtistaFavorito());

        lblReproduccionesArtista.setText(
                wrapped.getReproduccionesArtistaFavorito()
                + " reproducciones");

        // Genero favorito

        lblGenero.setText(
                wrapped.getGeneroFavorito());

        lblReproduccionesGenero.setText(
                wrapped.getReproduccionesGeneroFavorito()
                + " reproducciones");
    }
}