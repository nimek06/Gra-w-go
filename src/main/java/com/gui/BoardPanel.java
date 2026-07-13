package com.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent; 
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import com.klient.WarcabyKlientManager;

/**
 * Panel rysujący planszę gry.
 *
 * <p>Wyświetla aktualny stan planszy oraz mapuje kliknięcia myszy na komendy
 * wysyłane do serwera (np. "RUCH x y").
 */
public class BoardPanel extends JPanel {
    private int BOARD_SIZE;
    private char[][] board; 
    private WarcabyKlientManager manager;

    /**
     * Tworzy panel planszy o podanym rozmiarze.
     *
     * @param n rozmiar planszy (n x n)
     * @param manager manager klienta, do którego delegowane są akcje
     */
    public BoardPanel(int n, WarcabyKlientManager manager) {
        this.BOARD_SIZE = n;
        this.manager = manager;
        
        // Inicjalizacja pustej planszy
        board = new char[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = 'o'; 
            }
        }
        
        setPreferredSize(new Dimension(600, 650));
        initListener();
    }

    @Override
    /**
     * Rysuje planszę i kamienie na podstawie wewnętrznego bufora {@code board}.
     */
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int dim = Math.min(getWidth(), getHeight());
        int offsetX = (getWidth() - dim) / 2;
        int offsetY = (getHeight() - dim) / 2;

        int margin = dim / 15;
        int playableSize = dim - 2 * margin;
        double cellSize = (double) playableSize / (BOARD_SIZE - 1);

        
        g2d.setColor(new Color(220, 179, 92));
        g2d.fillRect(offsetX, offsetY, dim, dim);

        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1.0f));
        for (int i = 0; i < BOARD_SIZE; i++) {
            double pos = margin + i * cellSize;
            
            g2d.draw(new Line2D.Double(offsetX + margin, offsetY + pos, offsetX + margin + playableSize, offsetY + pos));
       
            g2d.draw(new Line2D.Double(offsetX + pos, offsetY + margin, offsetX + pos, offsetY + margin + playableSize));
        }


        
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                char stone = board[i][j];
                if (stone != 'o') { 
                    Color c = (stone == 'C') ? Color.BLACK : Color.WHITE;
                    drawStone(g2d, i, j, c, offsetX, offsetY, margin, cellSize);
                }
            }
        }
    }


    private void drawStone(Graphics2D g2d, int gridX, int gridY, Color color, int offX, int offY, int margin, double cell) {
        double diameter = cell * 0.95;
        double centerX = offX + margin + gridX * cell;
        double centerY = offY + margin + gridY * cell;
        double x = centerX - diameter / 2.0;
        double y = centerY - diameter / 2.0;

        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.fill(new Ellipse2D.Double(x + diameter * 0.05, y + diameter * 0.05, diameter, diameter));


        g2d.setColor(color);
        g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));

        if (color == Color.WHITE) {
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.draw(new Ellipse2D.Double(x, y, diameter, diameter));
        }
    }

    
    public void setBoard(String brd) {
        String cleanBoard = brd.replace(" ", ""); 
        
        int index = 0;
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (index < cleanBoard.length()) {
                    board[i][j] = cleanBoard.charAt(index++);
                }
            }
        }
        repaint(); 
    }

    private void initListener() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int dim = Math.min(getWidth(), getHeight());
                int margin = dim / 15;
                double playableSize = dim - 2 * margin;
                double cellSize = playableSize / (BOARD_SIZE - 1);
                
                int offsetX = (getWidth() - dim) / 2;
                int offsetY = (getHeight() - dim) / 2;

                int x = e.getX();
                int y = e.getY();

                double rawX = (x - offsetX - margin) / cellSize;
                double rawY = (y - offsetY - margin) / cellSize;

                int gridX = (int) Math.round(rawX);
                int gridY = (int) Math.round(rawY);

                if (gridX >= 0 && gridX < BOARD_SIZE && gridY >= 0 && gridY < BOARD_SIZE) {
                    System.out.println("klik pole: " + gridX + ", " + gridY);//debu
                    
                    manager.processAction("RUCH " + (gridX+1) + " " + (gridY+1));
                }
            }
        });
    }
}