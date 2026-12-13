package gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Dibuja un historial de niveles digitales del audio y el estado del visualizador.
 */


public class PanelVisualizador extends JPanel {

    private ArrayList<Double> historial;

    private final int MAX_VALORES = 50;

    private double nivelActual;

    private String estado;

    /**
     * Inicializa el historial, el estado y la apariencia del gráfico.
     */
    
    public PanelVisualizador() {

        historial = new ArrayList<Double>();

        nivelActual = Double.NaN;

        estado = "Sin audio";

        setPreferredSize(new Dimension(300, 150));

        setBackground(new Color(24, 24, 24));
    }

    /**
     * Añade un nivel finito, lo limita entre -60 y 0 dBFS y mantiene hasta 50 valores.
     *
     * @param db Nivel digital en dBFS.
     */

    public void agregarNivel(double db) {

        if (!Double.isFinite(db)) {

            return;
        }

        db = Math.max(-60.0, Math.min(0.0, db));

        historial.add(db);

        nivelActual = db;

        estado = "";

        if (historial.size() > MAX_VALORES) {

            historial.remove(0);
        }

        repaint();
    }

    /**
     * Vacía el historial y restablece el nivel actual y el estado.
     */


    public void reiniciar() {

        historial.clear();

        nivelActual = Double.NaN;

        estado = "";

        repaint();
    }

    /**
     * Actualiza el mensaje de estado y solicita redibujar el gráfico.
     *
     * @param estado Mensaje que se mostrará.
     */

    public void setEstado(String estado) {

        this.estado = estado;

        repaint();
    }

    /**
     * Dibuja los ejes, las etiquetas, el nivel actual y la línea del historial.
     *
     * @param g Contexto gráfico proporcionado por Swing.
     */
    
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int ancho = getWidth();

        int alto = getHeight();

        int margenIzquierdo = 45;
        int margenDerecho = 20;
        int margenSuperior = 35;
        int margenInferior = 25;

        int anchoGrafico = ancho
                - margenIzquierdo - margenDerecho;

        int altoGrafico = alto
                - margenSuperior - margenInferior;

        if (anchoGrafico <= 0 || altoGrafico <= 0) {

            g2.dispose();

            return;
        }

        // Titulo

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Arial", Font.BOLD, 13));

        g2.drawString("Visualizador de audio", 15, 20);

        // Nivel actual

        String textoNivel;

        if (Double.isNaN(nivelActual)) {

            textoNivel = "-- dBFS";

        } else {

            textoNivel = String.format(
                    "%.1f dBFS", nivelActual);
        }

        g2.setColor(new Color(30, 215, 96));

        int anchoTexto = g2.getFontMetrics()
                .stringWidth(textoNivel);

        g2.drawString(textoNivel,
                ancho - anchoTexto - 20, 20);

        // Dibujar lineas horizontales

        g2.setFont(new Font("Arial", Font.PLAIN, 10));

        for (int db = 0; db >= -60; db -= 15) {

            int y = margenSuperior
                    + (int) ((-db / 60.0) * altoGrafico);

            g2.setColor(new Color(60, 60, 60));

            g2.drawLine(
                    margenIzquierdo, y,
                    ancho - margenDerecho, y);

            g2.setColor(Color.LIGHT_GRAY);

            g2.drawString(
                    String.valueOf(db), 10, y + 4);
        }

        // Eje vertical

        g2.setColor(Color.GRAY);

        g2.drawLine(
                margenIzquierdo,
                margenSuperior,
                margenIzquierdo,
                margenSuperior + altoGrafico);

        // Eje horizontal

        g2.drawLine(
                margenIzquierdo,
                margenSuperior + altoGrafico,
                ancho - margenDerecho,
                margenSuperior + altoGrafico);

        // Etiquetas de tiempo

        g2.setColor(Color.LIGHT_GRAY);

        g2.drawString("-5 s",
                margenIzquierdo, alto - 7);

        g2.drawString("Ahora",
                ancho - margenDerecho - 30, alto - 7);

        // Dibujar historial

        g2.setColor(new Color(30, 215, 96));

        g2.setStroke(new BasicStroke(2.0f));

        double paso = (double) anchoGrafico
                / (MAX_VALORES - 1);

        int desplazamiento =
                MAX_VALORES - historial.size();

        for (int i = 1; i < historial.size(); i++) {

            double dbAnterior = historial.get(i - 1);

            double dbActual = historial.get(i);

            int x1 = margenIzquierdo
                    + (int) ((desplazamiento + i - 1) * paso);

            int x2 = margenIzquierdo
                    + (int) ((desplazamiento + i) * paso);

            int y1 = margenSuperior
                    + (int) ((-dbAnterior / 60.0) * altoGrafico);

            int y2 = margenSuperior
                    + (int) ((-dbActual / 60.0) * altoGrafico);

            g2.drawLine(x1, y1, x2, y2);
        }

        // Dibujar mensaje de estado

        if (!estado.isEmpty()) {

            g2.setColor(Color.LIGHT_GRAY);

            g2.setFont(new Font("Arial", Font.PLAIN, 12));

            int anchoEstado = g2.getFontMetrics()
                    .stringWidth(estado);

            g2.drawString(estado,
                    (ancho - anchoEstado) / 2,
                    margenSuperior + altoGrafico / 2);
        }

        g2.dispose();
    }
}