package com.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import com.klient.WarcabyKlientManager;

/**
 * Główny panel GUI gry.
 *
 * <p>Zawiera:
 * <ul>
 *   <li>panel planszy,</li>
 *   <li>panel boczny z czatem i przyciskami akcji,</li>
 *   <li>prezentację punktów przekazywanych z serwera.</li>
 * </ul>
 */
public class GameGUI extends JPanel {
    private WarcabyKlientManager manager;
    private BoardPanel boardPanel;
    
    private JTextArea chatArea;
    private JTextField chatInput;
    private JLabel pktCzarny;
    private JLabel pktBialy;

    private final Color BG_COLOR = new Color(50, 50, 50);
    private final Color SIDEBAR_COLOR = new Color(60, 60, 60);
    private final Color TEXT_COLOR = new Color(230, 230, 230);
    private final Color BTN_COLOR = new Color(70, 70, 70);

    /**
     * Tworzy GUI gry.
     *
     * @param n rozmiar planszy (n x n)
     * @param manager manager klienta odpowiedzialny za wysyłanie akcji
     */
    public GameGUI(int n, WarcabyKlientManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);

        JPanel boardbg = new JPanel();
        boardbg.setLayout(new BorderLayout());
        boardbg.setBackground(BG_COLOR);
        
        
        this.boardPanel = new BoardPanel(n, manager);
        this.boardPanel.setPreferredSize(new Dimension(600, 650));
        boardbg.add(boardPanel,BorderLayout.CENTER); 

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout());
        bottomPanel.setBackground(BG_COLOR);
        
        JPanel pktPanel = new JPanel();
        pktPanel.setBackground(BG_COLOR);
        pktPanel.setLayout(new BorderLayout());
        pktCzarny = createStyledLabel("Punkty czarny: 0");
        pktBialy = createStyledLabel("Punkty biały: 0");
        pktPanel.add(pktCzarny,BorderLayout.WEST);
        pktPanel.add(pktBialy,BorderLayout.EAST);

        JPanel arrowButtons = new JPanel();
        JButton nextButton = createStyledButton("->");
        nextButton.addActionListener(e -> manager.processCommand("NEXT"));
        JButton prevButton = createStyledButton("<-");
        prevButton.addActionListener(e -> manager.processCommand("PREV"));

        arrowButtons.add(prevButton);
        arrowButtons.add(nextButton);

        if (manager.isDbAnalysisMode()) {
            JButton backToMenuButton = createStyledButton("Wróć do menu");
            backToMenuButton.addActionListener(e -> manager.processAction("RECONNECT"));
            arrowButtons.add(backToMenuButton);
        }
        arrowButtons.setBackground(BG_COLOR);

        bottomPanel.add(arrowButtons,BorderLayout.EAST);
        bottomPanel.add(pktPanel,BorderLayout.WEST);
        boardbg.add(bottomPanel,BorderLayout.SOUTH);

        
        add(boardbg, BorderLayout.CENTER);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(300, 0));  
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setBorder(new EmptyBorder(10, 10, 10, 10)); 

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2, 10, 0)); 
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(new EmptyBorder(0, 0, 10, 0)); 

        JButton btnPas = createStyledButton("PAS");
        btnPas.addActionListener(e -> manager.processAction("PAS"));

        JButton btnPoddaj = createStyledButton("PODDAJ SIĘ");
        btnPoddaj.addActionListener(e -> manager.processAction("PODDANIE"));

        buttonsPanel.add(btnPas);
        buttonsPanel.add(btnPoddaj);

        sidebar.add(buttonsPanel, BorderLayout.NORTH);

        JPanel chatPanel = new JPanel(new BorderLayout(0, 5));
        chatPanel.setOpaque(false);
        
        
        JLabel chatLabel = new JLabel("Czat gry");
        chatLabel.setForeground(TEXT_COLOR);
        chatPanel.add(chatLabel, BorderLayout.NORTH);

       
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(new Color(40, 40, 40));
        chatArea.setForeground(TEXT_COLOR);
        chatArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        chatPanel.add(scrollPane, BorderLayout.CENTER);

        
        chatInput = new JTextField();
        chatInput.setBackground(new Color(40, 40, 40));
        chatInput.setForeground(TEXT_COLOR);
        chatInput.setCaretColor(TEXT_COLOR);
        chatInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        chatInput.addActionListener(e -> {
            String text = chatInput.getText();
            if (!text.isEmpty()) {
                this.manager.processAction("CZAT "+text);
                chatArea.append("Ja: " + text + "\n"); 
                chatInput.setText("");
            }
        });

        chatPanel.add(chatInput, BorderLayout.SOUTH);
        sidebar.add(chatPanel, BorderLayout.CENTER);

        add(sidebar, BorderLayout.EAST);
    }

    public BoardPanel getBoardPanel() {
        return this.boardPanel;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(BTN_COLOR);
        btn.setForeground(TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel createStyledLabel(String text){
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setBackground(BTN_COLOR);
        label.setForeground(TEXT_COLOR);
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        return label;
    }

    /**
     * Dopisuje wiadomość do okna czatu.
     *
     * @param message wiadomość
     */
    public void receiveMessage(String message){
        chatArea.append(message+"\n");
    }

    /**
     * Aktualizuje prezentację punktów po komunikacie serwera w formacie "C x B".
     *
     * @param message treść w formacie "<czarny>x<bialy>"
     */
    public void refreshPoints(String message){
        String[] pkt = message.split("x");
        pktCzarny.setText("Punkty czarny: "+pkt[0]);
        pktBialy.setText("Punkty biały: "+pkt[1]);
    }
}
