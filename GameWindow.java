/**
 * GameWindow.java
 * Sets up the main game window (JFrame) and embeds the GamePanel
 * Starts the game loop by calling GamePanel.start()
 */

import javax.swing.*;

public class GameWindow extends JFrame {
    private GamePanel gamePanel;

    public GameWindow() {
        setTitle("Bird Hunter");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);
        setVisible(true);
    }

    public void startGame() {
        gamePanel.start();
    }
}
