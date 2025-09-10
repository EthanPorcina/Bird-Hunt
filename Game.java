/**
 * Game.java
 * Initializes and launches the game window using Swing's event dispatch thread.
 */

public class Game {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            window.startGame();
        });
    }
}
