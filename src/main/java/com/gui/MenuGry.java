package com.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.klient.WarcabyKlientManager;


public class MenuGry extends JPanel{
    private WarcabyKlientManager manager;
    private final Color BG_COLOR = new Color(50, 50, 50);
    private final Color TEXT_COLOR = new Color(230, 230, 230);
    private final Color BTN_COLOR = new Color(70, 70, 70);


    public MenuGry(WarcabyKlientManager manager){
        this.manager=manager;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG_COLOR);
        


        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 30));
        buttonsPanel.setBackground(BG_COLOR);

        JButton playButton = createStyledButton("ZAGRAJ", "PLAYPLAYER");
        JButton playBotButton = createStyledButton("ZAGRAJ Z BOTEM", "PLAYBOT");
        JButton rewatchGameButton = createStyledButton("ANALIZUJ GRĘ", "CONNECTDB");

        buttonsPanel.add(playButton);
        buttonsPanel.add(playBotButton);
        buttonsPanel.add(rewatchGameButton);

       

        JLabel title = new JLabel("GRA W GO");
        title.setFont(new Font("Segoe UI", Font.BOLD, 50));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(CENTER_ALIGNMENT); 
        title.setBorder(new EmptyBorder(30, 0, 30, 0)); 

        add(title);
        add(buttonsPanel);
    }



    private JButton createStyledButton(String text, String command) {
        JButton btn = new JButton(text);
        

        btn.setFont(new Font("Segoe UI", Font.BOLD, 30));
        btn.setBackground(BTN_COLOR);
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
