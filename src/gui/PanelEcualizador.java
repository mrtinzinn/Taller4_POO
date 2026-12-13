package gui;

import javax.swing.*;
import java.awt.*;

import logica.Ecualizador;
import logica.Reproductor;

import patrones.PresetEcualizador;

/**
 * Permite elegir un preset y muestra los multiplicadores de sus tres bandas.
 */


public class PanelEcualizador extends JPanel {

    private Ecualizador ecualizador;
    private Reproductor reproductor;

    private JComboBox<PresetEcualizador> selectorPreset;

    private JProgressBar barraGraves;
    private JProgressBar barraMedios;
    private JProgressBar barraAgudos;

    private JLabel lblGraves;
    private JLabel lblMedios;
    private JLabel lblAgudos;

    private JLabel lblPresetActual;

    /**
     * Construye el selector, las barras y los eventos para cambiar de preset.
     *
     * @param reproductor Reproductor cuyo ecualizador se controla.
     */
    
    public PanelEcualizador(Reproductor reproductor) {

        this.reproductor = reproductor;

        this.ecualizador = reproductor.getEcualizador();

        setLayout(new BorderLayout(20, 20));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

      

        JLabel titulo = new JLabel("Ecualizador");

        titulo.setFont(new Font("Arial", Font.BOLD, 25));

        titulo.setHorizontalAlignment(SwingConstants.CENTER);


        selectorPreset = new JComboBox<PresetEcualizador>();

        for (PresetEcualizador preset :
                ecualizador.getPresets()) {

            selectorPreset.addItem(preset);
        }

        selectorPreset.setSelectedItem(
                ecualizador.getPresetActual());

        JPanel panelSelector = new JPanel(new FlowLayout());

        panelSelector.add(new JLabel("Preset:"));

        panelSelector.add(selectorPreset);

        JPanel panelSuperior = new JPanel(
                new GridLayout(2, 1));

        panelSuperior.add(titulo);

        panelSuperior.add(panelSelector);



        barraGraves = crearBarra();

        barraMedios = crearBarra();

        barraAgudos = crearBarra();

       

        lblGraves = new JLabel("1.0", SwingConstants.CENTER);

        lblMedios = new JLabel("1.0", SwingConstants.CENTER);

        lblAgudos = new JLabel("1.0", SwingConstants.CENTER);

    

        JPanel panelBandas = new JPanel(
                new GridLayout(1, 3, 30, 10));

        panelBandas.add(crearPanelBanda(
                "Graves", barraGraves, lblGraves));

        panelBandas.add(crearPanelBanda(
                "Medios", barraMedios, lblMedios));

        panelBandas.add(crearPanelBanda(
                "Agudos", barraAgudos, lblAgudos));


        lblPresetActual = new JLabel("Preset actual: Flat");

        lblPresetActual.setHorizontalAlignment(
                SwingConstants.CENTER);


        add(panelSuperior, BorderLayout.NORTH);

        add(panelBandas, BorderLayout.CENTER);

        add(lblPresetActual, BorderLayout.SOUTH);



        selectorPreset.addActionListener(e -> {

            PresetEcualizador seleccionado =
                    (PresetEcualizador)
                    selectorPreset.getSelectedItem();

            if (seleccionado != null) {

                reproductor.cambiarPreset(seleccionado);

                

                selectorPreset.setSelectedItem(
                        ecualizador.getPresetActual());

                actualizarBandas();
            }
        });

        actualizarBandas();
    }

    /**
     * Construye una barra vertical para representar un multiplicador de banda.
     *
     * @return Barra de progreso configurada.
     */ 

    private JProgressBar crearBarra() {

        JProgressBar barra = new JProgressBar(
                SwingConstants.VERTICAL, 0, 20);

        barra.setValue(10);

        barra.setPreferredSize(new Dimension(60, 180));

        barra.setForeground(new Color(30, 215, 96));

        return barra;
    }

    /**
     * Agrupa el nombre, la barra y el valor de una banda.
     *
     * @param nombre Nombre de la banda.
     * @param barra Barra que representa el factor.
     * @param valor Etiqueta del valor numérico.
     * @return Panel de la banda.
     */


    private JPanel crearPanelBanda(String nombre,
            JProgressBar barra, JLabel valor) {

        JPanel panel = new JPanel(
                new BorderLayout(10, 10));

        JLabel etiqueta = new JLabel(
                nombre, SwingConstants.CENTER);

        etiqueta.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel centro = new JPanel(new GridBagLayout());

        centro.add(barra);

        panel.add(etiqueta, BorderLayout.NORTH);

        panel.add(centro, BorderLayout.CENTER);

        panel.add(valor, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Actualiza las tres barras y sus etiquetas según el preset activo.
     */

    private void actualizarBandas() {

        PresetEcualizador preset =
                ecualizador.getPresetActual();

        barraGraves.setValue(
                (int) Math.round(preset.getGraves() * 10));

        barraMedios.setValue(
                (int) Math.round(preset.getMedios() * 10));

        barraAgudos.setValue(
                (int) Math.round(preset.getAgudos() * 10));

        lblGraves.setText(
                String.format("%.1f", preset.getGraves()));

        lblMedios.setText(
                String.format("%.1f", preset.getMedios()));

        lblAgudos.setText(
                String.format("%.1f", preset.getAgudos()));

        lblPresetActual.setText(
                "Preset actual: " + preset.getNombre());
    }
}