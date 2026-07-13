package com.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.klient.WarcabyKlientManager;

/**
 * Menu startowe wyboru planszy.
 *
 * <p>Udostępnia przyciski wyboru rozmiaru, które wysyłają do serwera komendę START.
 */
public class WarcabyMenu extends JPanel {
    private WarcabyKlientManager manager;

    private final Color BACKGROUND_COLOR = new Color(50, 50, 50); 
    private final Color TEXT_COLOR = new Color(230, 230, 230);    
    private final Color BUTTON_COLOR = new Color(70, 70, 70);     

    /**
     * Tworzy menu wyboru rozmiaru planszy.
     *
     * @param manager manager klienta odpowiedzialny za wysyłanie akcji
     */
    public WarcabyMenu(WarcabyKlientManager manager) {
        this.manager = manager;

        setLayout(new GridBagLayout()); 
        setBackground(BACKGROUND_COLOR);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false); 

        JLabel napis = new JLabel("Wybierz wielkość planszy");
        napis.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        napis.setForeground(TEXT_COLOR);
        napis.setAlignmentX(Component.CENTER_ALIGNMENT); 
        napis.setBorder(new EmptyBorder(0, 0, 30, 0)); 

        
        JPanel przyciskiPanel = new JPanel();
        przyciskiPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0)); 
        przyciskiPanel.setOpaque(false);

        
        przyciskiPanel.add(createStyledButton("9x9", "START 9"));
        przyciskiPanel.add(createStyledButton("13x13", "START 13"));
        przyciskiPanel.add(createStyledButton("19x19", "START 19"));

        
        contentPanel.add(napis);
        contentPanel.add(przyciskiPanel);

        add(contentPanel); 
    }

    private JButton createStyledButton(String text, String command) {
        JButton btn = new JButton(text);
        

        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(BUTTON_COLOR);
        btn.setForeground(TEXT_COLOR);
        btn.setFocusPainted(false); 
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100)), 
            BorderFactory.createEmptyBorder(10, 20, 10, 20) 
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); 

        btn.addActionListener(e -> manager.processAction(command));
        
        return btn;
    }
}