package gui;

import javax.swing.*;
import java.awt.*;

import logica.Sistema;
import logica.Reproductor;

import dominio.Audio;
import dominio.Cancion;
import dominio.EpisodioPodcast;

import patrones.ModoNormal;
import patrones.ModoAleatorio;
import patrones.ModoDuracion;

public class PanelReproductor extends JPanel {

    private Sistema sistema;
    private Reproductor reproductor;

    private JLabel lblTitulo;
    private JLabel lblInformacion;
    private JLabel lblTiempo;

    private JButton btnAnterior;
    private JButton btnPausar;
    private JButton btnSiguiente;
    private JButton btnDetener;

    private JComboBox<String> selectorModo;

    private JProgressBar barraProgreso;

    private PanelPortada portada;

    private Audio ultimoAudio;

    private Timer timer;

    public PanelReproductor(Sistema sistema) {

        this.sistema = sistema;

        reproductor = sistema.getReproductor();

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createTitledBorder("Reproductor"));

        // Informacion del audio

        lblTitulo = new JLabel("Sin audio seleccionado");

        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));

        lblInformacion = new JLabel("");

        lblInformacion.setHorizontalAlignment(SwingConstants.CENTER);

        lblTiempo = new JLabel("00:00 / 00:00");

        // Portada

        portada = new PanelPortada();

        ultimoAudio = null;

        // Botones

        btnAnterior = new JButton("Anterior");
        btnPausar = new JButton("Reproducir");
        btnSiguiente = new JButton("Siguiente");
        btnDetener = new JButton("Detener");

        // Selector de modos

        String[] modos = {
                "Normal",
                "Aleatorio",
                "Duracion ascendente"
        };

        selectorModo = new JComboBox<String>(modos);

        // Barra de progreso

        barraProgreso = new JProgressBar(0, 1000);

        // Panel de informacion

        JPanel panelInformacion = new JPanel(new GridLayout(2, 1));

        panelInformacion.add(lblTitulo);
        panelInformacion.add(lblInformacion);

        // Panel de botones

        JPanel panelBotones = new JPanel(new FlowLayout());

        panelBotones.add(btnAnterior);
        panelBotones.add(btnPausar);
        panelBotones.add(btnDetener);
        panelBotones.add(btnSiguiente);

        panelBotones.add(new JLabel("Modo:"));
        panelBotones.add(selectorModo);

        // Panel de progreso

        JPanel panelProgreso = new JPanel(new BorderLayout(10, 10));

        panelProgreso.add(barraProgreso, BorderLayout.CENTER);
        panelProgreso.add(lblTiempo, BorderLayout.EAST);

        // Panel central

        JPanel panelCentral = new JPanel(new BorderLayout(5, 5));

        panelCentral.add(panelInformacion, BorderLayout.NORTH);
        panelCentral.add(panelBotones, BorderLayout.CENTER);
        panelCentral.add(panelProgreso, BorderLayout.SOUTH);

        // Distribucion del reproductor

        add(portada, BorderLayout.WEST);
        add(panelCentral, BorderLayout.CENTER);

        // Evento pausar y reanudar

        btnPausar.addActionListener(e -> {

            if (reproductor.estaReproduciendo()) {

                reproductor.pausar();

            } else {

                reproductor.reanudar();
            }
        });

        // Evento detener

        btnDetener.addActionListener(e -> {

            reproductor.detener();
        });

        // Evento anterior

        btnAnterior.addActionListener(e -> {

            reproductor.anterior();
        });

        // Evento siguiente

        btnSiguiente.addActionListener(e -> {

            reproductor.siguiente();
        });

        // Evento cambiar modo de reproduccion

        selectorModo.addActionListener(e -> {

            String seleccionado =
                    (String) selectorModo.getSelectedItem();

            switch (seleccionado) {

                case "Normal":

                    reproductor.cambiarModo(new ModoNormal());

                    break;

                case "Aleatorio":

                    reproductor.cambiarModo(new ModoAleatorio());

                    break;

                case "Duracion ascendente":

                    reproductor.cambiarModo(new ModoDuracion());

                    break;
            }
        });

        // Estado inicial de los botones

        btnAnterior.setEnabled(false);
        btnSiguiente.setEnabled(false);
        btnPausar.setEnabled(false);
        btnDetener.setEnabled(false);

        // Temporizador

        timer = new Timer(100, e -> actualizarProgreso());

        timer.start();
    }

    // Actualizar informacion y portada

    private void actualizarAudio() {

        Audio actual = reproductor.getAudioActual();

        if (actual == ultimoAudio) {

            return;
        }

        ultimoAudio = actual;

        if (actual == null) {

            lblTitulo.setText("Sin audio seleccionado");

            lblInformacion.setText("");

            portada.cargarPortada(null);

            return;
        }

        lblTitulo.setText(actual.getTitulo());

        portada.cargarPortada(actual.getRutaPortada());

        lblInformacion.setText("");

        if (actual instanceof Cancion) {

            Cancion cancion = (Cancion) actual;

            lblInformacion.setText(cancion.getArtista());

        } else if (actual instanceof EpisodioPodcast) {

            EpisodioPodcast episodio = (EpisodioPodcast) actual;

            lblInformacion.setText(episodio.getNombrePodcast());
        }
    }

    // Actualizar barra de progreso

    private void actualizarProgreso() {

        actualizarAudio();

        long duracion = reproductor.getDuracion();
        long posicion = reproductor.getPosicion();

        if (duracion > 0) {

            int progreso = (int) (posicion * 1000 / duracion);

            barraProgreso.setValue(progreso);

        } else {

            barraProgreso.setValue(0);
        }

        lblTiempo.setText(formatearTiempo(posicion)
                + " / " + formatearTiempo(duracion));

        if (reproductor.estaReproduciendo()) {

            btnPausar.setText("Pausar");

        } else {

            btnPausar.setText("Reproducir");
        }

        btnPausar.setEnabled(duracion > 0);

        btnDetener.setEnabled(duracion > 0);

        btnAnterior.setEnabled(reproductor.hayAnterior());

        btnSiguiente.setEnabled(reproductor.haySiguiente());
    }

    // Convertir microsegundos a minutos y segundos

    private String formatearTiempo(long microsegundos) {

        long segundos = microsegundos / 1000000;

        long minutos = segundos / 60;

        segundos = segundos % 60;

        return String.format("%02d:%02d", minutos, segundos);
    }

    public void setTitulo(String titulo) {

        lblTitulo.setText(titulo);
    }
}