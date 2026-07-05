import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class BasketballGame extends JFrame {
    public BasketballGame() {
        setTitle("Basketball Game - 100 Levels");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        GamePanel gamePanel = new GamePanel();
        add(gamePanel);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BasketballGame());
    }
}

class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {
    private Ball ball;
    private Basket basket;
    private Player player;
    private int currentLevel;
    private int score;
    private int levelScore;
    private int totalPoints;
    private boolean gameRunning;
    private boolean levelComplete;
    private LevelDifficulty difficulty;

    public GamePanel() {
        setBackground(new Color(34, 139, 34));
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        setFocusable(true);
        
        currentLevel = 1;
        score = 0;
        totalPoints = 0;
        gameRunning = true;
        levelComplete = false;
        
        initializeLevel();
    }

    private void initializeLevel() {
        difficulty = new LevelDifficulty(currentLevel);
        player = new Player(100, 500);
        ball = new Ball(player.x + 20, player.y - 30);
        basket = new Basket(700 + (currentLevel % 3) * 50, 150 - (currentLevel / 3) * 20);
        levelScore = 0;
        levelComplete = false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw court markings
        drawCourt(g2d);

        // Draw difficulty wind/effects
        drawEnvironment(g2d);

        // Draw game objects
        basket.draw(g2d);
        ball.draw(g2d);
        player.draw(g2d);

        // Draw UI
        drawUI(g2d);

        if (levelComplete) {
            drawLevelComplete(g2d);
        }

        gameLoop();
    }

    private void drawCourt(Graphics2D g2d) {
        // Court lines
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(50, 600, 950, 600);
        g2d.drawLine(50, 100, 950, 100);
        
        // Free throw line
        g2d.drawLine(300, 300, 700, 300);
        
        // Three point line
        Arc2D arc = new Arc2D.Double(450, 200, 100, 150, 0, 180, Arc2D.OPEN);
        g2d.draw(arc);
    }

    private void drawEnvironment(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Wind indicator (increases with level)
        int windStrength = difficulty.windStrength;
        g2d.drawString("Wind: " + windStrength, 50, 50);
        
        // Draw wind arrows
        for (int i = 0; i < windStrength / 2; i++) {
            g2d.drawString("→", 120 + i * 15, 50);
        }
    }

    private void drawUI(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("Level: " + currentLevel + "/100", 50, 30);
        g2d.drawString("Score: " + score, 350, 30);
        g2d.drawString("Total: " + totalPoints, 650, 30);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.drawString("Press SPACE to shoot | Mouse to aim", 50, 670);
    }

    private void drawLevelComplete(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        g2d.setColor(new Color(255, 215, 0));
        g2d.setFont(new Font("Arial", Font.BOLD, 48));
        g2d.drawString("Level " + currentLevel + " Complete!", 150, 200);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 32));
        g2d.drawString("Points: " + levelScore, 350, 300);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 20));
        g2d.drawString("Press SPACE for next level", 300, 400);
        
        if (currentLevel >= 100) {
            g2d.setColor(new Color(255, 215, 0));
            g2d.setFont(new Font("Arial", Font.BOLD, 40));
            g2d.drawString("GAME COMPLETED!", 250, 500);
            g2d.drawString("Final Score: " + totalPoints, 250, 570);
        }
    }

    private void gameLoop() {
        if (!levelComplete && gameRunning) {
            // Update ball physics
            ball.update(difficulty.windStrength);
            
            // Check basket collision
            if (ball.checkBasketCollision(basket)) {
                levelScore += difficulty.basePoints;
                totalPoints += difficulty.basePoints;
                score = levelScore;
                levelComplete = true;
            }
            
            // Check if ball is out of bounds
            if (ball.isOutOfBounds()) {
                ball.reset(player.x + 20, player.y - 30);
            }
        }
        
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (levelComplete) {
                if (currentLevel < 100) {
                    currentLevel++;
                    initializeLevel();
                } else {
                    JOptionPane.showMessageDialog(this, "Congratulations! You completed all 100 levels!\nFinal Score: " + totalPoints);
                    currentLevel = 1;
                    totalPoints = 0;
                    initializeLevel();
                }
            } else {
                ball.shoot(player.shootAngle, player.shootPower);
            }
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        player.updateAim(e.getX(), e.getY());
    }

    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}
    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}
    @Override
    public void mouseDragged(MouseEvent e) {}
}

class Player {
    int x, y;
    double shootAngle = 45;
    double shootPower = 15;

    Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    void updateAim(int mouseX, int mouseY) {
        double dx = mouseX - (x + 20);
        double dy = (y - 30) - mouseY;
        shootAngle = Math.toDegrees(Math.atan2(dy, dx));
        shootPower = Math.min(20, Math.sqrt(dx * dx + dy * dy) / 30);
    }

    void draw(Graphics2D g2d) {
        // Draw player body
        g2d.setColor(new Color(200, 100, 50));
        g2d.fillOval(x, y, 40, 50);
        
        // Draw head
        g2d.fillOval(x + 5, y - 20, 30, 30);
        
        // Draw aiming line
        g2d.setColor(new Color(255, 255, 0, 150));
        g2d.setStroke(new BasicStroke(2));
        double radians = Math.toRadians(shootAngle);
        int endX = (int)(x + 20 + shootPower * 15 * Math.cos(radians));
        int endY = (int)(y - 30 - shootPower * 15 * Math.sin(radians));
        g2d.drawLine(x + 20, y - 30, endX, endY);
    }
}

class Ball {
    double x, y;
    double vx, vy;
    int radius = 8;
    boolean isShot = false;

    Ball(double x, double y) {
        this.x = x;
        this.y = y;
        this.vx = 0;
        this.vy = 0;
    }

    void shoot(double angle, double power) {
        double radians = Math.toRadians(angle);
        vx = power * Math.cos(radians);
        vy = -power * Math.sin(radians);
        isShot = true;
    }

    void update(int windStrength) {
        if (isShot) {
            vy += 0.3; // Gravity
            x += vx;
            y += vy;
            
            // Wind effect
            vx += windStrength * 0.01;
            
            // Air resistance
            vx *= 0.99;
            vy *= 0.99;
        }
    }

    boolean checkBasketCollision(Basket basket) {
        double distance = Math.sqrt((x - basket.x) * (x - basket.x) + (y - basket.y) * (y - basket.y));
        return distance < basket.radius + radius && vy > 0;
    }

    boolean isOutOfBounds() {
        return x < 0 || x > 1000 || y > 700;
    }

    void reset(double x, double y) {
        this.x = x;
        this.y = y;
        this.vx = 0;
        this.vy = 0;
        this.isShot = false;
    }

    void draw(Graphics2D g2d) {
        g2d.setColor(new Color(255, 140, 0));
        g2d.fillOval((int)(x - radius), (int)(y - radius), radius * 2, radius * 2);
        
        // Draw lines on ball
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine((int)x, (int)(y - radius), (int)x, (int)(y + radius));
        g2d.drawOval((int)(x - radius), (int)(y - radius), radius * 2, radius * 2);
    }
}

class Basket {
    int x, y;
    int radius = 20;

    Basket(int x, int y) {
        this.x = x;
        this.y = y;
    }

    void draw(Graphics2D g2d) {
        // Draw hoop
        g2d.setColor(new Color(200, 50, 50));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(x - radius, y - radius, radius * 2, radius * 2);
        
        // Draw pole
        g2d.setColor(new Color(100, 100, 100));
        g2d.fillRect(x - 3, y + radius, 6, 200);
        
        // Draw backboard
        g2d.setColor(new Color(200, 200, 200, 150));
        g2d.fillRect(x - 40, y - 80, 80, 100);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x - 40, y - 80, 80, 100);
    }
}

class LevelDifficulty {
    int windStrength;
    int basePoints;
    double basketDistance;

    LevelDifficulty(int level) {
        // Wind increases gradually
        windStrength = Math.min(20, level / 5);
        
        // Points decrease as levels progress
        basePoints = Math.max(10, 100 - level);
        
        // Basket moves farther
        basketDistance = 300 + (level * 2);
    }
}
