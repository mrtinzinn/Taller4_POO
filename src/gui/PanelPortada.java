package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import java.io.File;
import java.io.IOException;

/**
 * Carga y dibuja la portada del audio, con una imagen alternativa cuando la principal no está disponible.
 */


public class PanelPortada extends JPanel {

    private BufferedImage imagen;

    /**
     * Inicializa el tamaño preferido y el fondo del panel.
     */

    
    public PanelPortada() {

        setPreferredSize(new Dimension(120, 120));

        setBackground(Color.DARK_GRAY);
    }

    /**
     * Intenta cargar la imagen indicada y, si no puede, busca la portada por defecto.
     *
     * @param ruta Ruta de la imagen, que puede ser nula.
     */
    
    public void cargarPortada(String ruta) {

        imagen = null;

        if (ruta != null && !ruta.isBlank()) {

            try {

                imagen = ImageIO.read(new File(ruta));

            } catch (IOException e) {

                imagen = null;
            }
        }

        // Portada alternativa

        if (imagen == null) {

            try {

                imagen = ImageIO.read(
                        new File("portadas/default.png"));

            } catch (IOException e) {

                imagen = null;
            }
        }

        repaint();
    }

    /**
     * Dibuja la portada centrada manteniendo su proporción, o muestra un aviso si no hay imagen.
     *
     * @param g Contexto gráfico proporcionado por Swing.
     */	
    
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (imagen != null) {

            double escala = Math.min(
                    (double) getWidth() / imagen.getWidth(),
                    (double) getHeight() / imagen.getHeight());

            int ancho = (int) (imagen.getWidth() * escala);
            int alto = (int) (imagen.getHeight() * escala);

            int x = (getWidth() - ancho) / 2;
            int y = (getHeight() - alto) / 2;

            g.drawImage(imagen, x, y, ancho, alto, this);

        } else {

            g.setColor(Color.WHITE);

            g.drawString("Sin portada", 20, getHeight() / 2);
        }
    }
}