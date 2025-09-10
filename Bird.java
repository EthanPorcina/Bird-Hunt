/**
 * Bird.java
 * This class defines the behavior of birds in the game. Birds can:
 * - Move with either independent or flocking logic, depending on the type of bird it is
 * - Flee when the cursor gets too close
 * - Bounce off the screen edges
 * - Killed by mouse clicks
 */

import java.awt.*;
import java.util.List;

public class Bird {
    private double x, y;         // Position of the bird
    private double dx, dy;       // Direction/speed vector of the bird
    private static final int SIZE = 30;               // Size (diameter) of bird
    private static final double NORMAL_SPEED = 1.2;   // Normal cruising speed, have to reduce to give the player a chance
    private static final double FLEE_SPEED = 1.8;     // Increased speed when fleeing
    private static final double FLEE_RADIUS = 100.0;  // Distance to start fleeing
    private boolean isFlocking;                       // Determines if bird follows flocking behavior

    public Bird(double x, double y) {
        this(x, y, false);
    }

    public Bird(double x, double y, boolean isFlocking) {
        this.x = x;
        this.y = y;
        this.isFlocking = isFlocking;
        randomizeDirection(NORMAL_SPEED); // Pick a random direction
    }

    // Assigns a random initial direction
    private void randomizeDirection(double speed) {
        double angle = Math.random() * 2 * Math.PI;

        // convert angle into directional vector (unit circle)
        dx = Math.cos(angle) * speed;
        
        // convert angle into directional vector (unit circle)
        dy = Math.sin(angle) * speed;
    }

    /**
     * Called every game tick to update the bird's position and velocity
     * Applies fleeing behavior or flocking logic depending on proximity and type
     */
    public void update(int mouseX, int mouseY, List<Bird> allBirds) {
        double dist = Math.hypot(mouseX - x, mouseY - y);
        double speed = NORMAL_SPEED;

        if (dist < FLEE_RADIUS) {
            // If the mouse is near, flee from it
            // Compute angle between bird and mouse using arctangent
            double angle = Math.atan2(y - mouseY, x - mouseX);

            // convert angle into directional vector
            dx = Math.cos(angle);

            // convert angle into directional vector
            dy = Math.sin(angle);

            // have to set only once to avoid the crazy runaway speed
            speed = FLEE_SPEED;
        } 
        else if (isFlocking) {
            // Otherwise, apply flocking logic (alignment, cohesion, separation)
            applyFlocking(allBirds);
        }

        // Normalize and scale to desired speed
        double length = Math.hypot(dx, dy);

        if (length > 0) {
            // Normalize vectors to unit length before applying speed
            dx = (dx / length);
            dy = (dy / length);
        }

        x += dx * speed;
        y += dy * speed;

        // Bounce off edges of the window
        if (x < SIZE / 2) {
            x = SIZE / 2;
            // reverse velocity direction
            dx *= -1;
        } 
        else if (x > 800 - SIZE / 2) {
            x = 800 - SIZE / 2;
            // reverse velocity direction
            dx *= -1;
        }

        if (y < SIZE / 2) {
            y = SIZE / 2;
            // reverse velocity direction
            dy *= -1;
        } 
        else if (y > 600 - SIZE / 2) {
            y = 600 - SIZE / 2;
            // reverse velocity direction
            dy *= -1;
        }
    }

    /**
     * Adjusts direction based on flocking logic:
     * - Alignment: move in the average direction of neighbors
     * - Cohesion: steer toward the average position of neighbors
     * - Separation: avoid getting too close to others
     */
    private void applyFlocking(List<Bird> birds) {
        double alignmentX = 0, alignmentY = 0;
        double cohesionX = 0, cohesionY = 0;
        double separationX = 0, separationY = 0;
        int count = 0; // Number of neighbors considered

        // Iterate through all birds to calculate flocking behavior
        // Only consider birds that are flocking and not itself
        for (Bird b : birds) {
            if (b == this || !b.isFlocking) continue;
            double dist = Math.hypot(b.x - this.x, b.y - this.y);

            // If within 100 pixels, apply flocking logic
            if (dist < 100) {
                alignmentX += b.dx;
                alignmentY += b.dy;
                cohesionX += b.x;
                cohesionY += b.y;
                separationX += (this.x - b.x) / (dist * dist);
                separationY += (this.y - b.y) / (dist * dist);
                count++;
            }
        }

        // If there are neighbors, calculate average vectors
        if (count > 0) {
            alignmentX /= count;
            alignmentY /= count;
            cohesionX = (cohesionX / count - this.x) * 0.03;
            cohesionY = (cohesionY / count - this.y) * 0.03;

            // Have to cap dx updates to avoid runaway acceleration in flocking
            dx = (dx + alignmentX * 0.03 + cohesionX + separationX * 0.5) * 0.95;
            dy = (dy + alignmentY * 0.03 + cohesionY + separationY * 0.5) * 0.95;
        }
    }

    // Draw the bird as a circle (magenta = flocking, black = normal)
    public void draw(Graphics g) {
        g.setColor(isFlocking ? Color.MAGENTA : Color.BLACK);
        g.fillOval((int) x - SIZE / 2, (int) y - SIZE / 2, SIZE, SIZE);
    }

    // Check if a point is inside this bird's hitbox
    public boolean contains(int mx, int my) {
        double dx = mx - x;
        double dy = my - y;
        double distance = Math.sqrt(dx * dx + dy * dy);    // Calculate distance from mouse to bird center, has to be circle to fix square hitbox
        return distance <= (SIZE / 2) + 5; // 5 pixels tolerance for easier clicking
    }

    public boolean isFlocking() {
        return isFlocking;
    }
}
