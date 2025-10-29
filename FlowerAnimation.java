import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;

public class FlowerAnimation extends JFrame {

    public FlowerAnimation() {
        setTitle("🌸 Flower Opening Animation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        FlowerPanel panel = new FlowerPanel(900, 600);
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        panel.startAnimation();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FlowerAnimation::new);
    }
}

// -------------------------------------------------------

class FlowerPanel extends JPanel {
    private final int width, height;
    private final java.util.List<Flower> flowers = new ArrayList<>();
    private final java.util.List<Insect> insects = new ArrayList<>();
    private final java.util.List<Cloud> clouds = new ArrayList<>();
    private javax.swing.Timer timer;
    private float time = 0f;

    public FlowerPanel(int w, int h) {
        this.width = w;
        this.height = h;
        setPreferredSize(new Dimension(width, height));
        setBackground(new Color(25, 30, 50));

        // Create multiple flowers (centered and spaced evenly)
        flowers.add(new Flower(150, 480, 60, Color.PINK, Color.YELLOW, 8, 0.1));
        flowers.add(new Flower(330, 470, 70, new Color(255, 180, 120), Color.ORANGE, 7, 0.3));
        flowers.add(new Flower(510, 490, 65, new Color(200, 120, 255), Color.YELLOW, 6, 0.2));
        flowers.add(new Flower(690, 470, 75, new Color(120, 200, 255), Color.YELLOW, 9, 0.4));

        // Add bees
        insects.add(new Insect(-50, 120, 1.5, 1.1, true));
        insects.add(new Insect(width + 50, 250, -1.0, 0.9, false));

        // Add clouds
        clouds.add(new Cloud(100, 80, 100, 50));
        clouds.add(new Cloud(400, 60, 150, 60));
        clouds.add(new Cloud(700, 100, 120, 55));
    }

    public void startAnimation() {
        timer = new javax.swing.Timer(33, e -> {
            updateState();
            repaint();
        });
        timer.start();
    }

    private void updateState() {
        time += 0.03f;
        for (Flower f : flowers) f.update(time);
        for (Cloud c : clouds) c.update(width);
        for (Insect i : insects) i.update(width, height);
    }

    @Override
    protected void paintComponent(Graphics gOrig) {
        super.paintComponent(gOrig);
        Graphics2D g = (Graphics2D) gOrig.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Gradient sky
        GradientPaint gp = new GradientPaint(0, 0, new Color(50, 70, 120), 0, height, new Color(20, 30, 50));
        g.setPaint(gp);
        g.fillRect(0, 0, width, height);

        // Draw sun
        g.setColor(new Color(255, 240, 150));
        g.fillOval(width - 150, 60, 90, 90);

        // Draw clouds
        for (Cloud c : clouds) c.draw(g);

        // Ground
        g.setColor(new Color(20, 80, 40));
        g.fillRect(0, height - 100, width, 120);

        // Flowers
        for (Flower f : flowers) f.draw(g);

        // Insects
        for (Insect i : insects) i.draw(g);

        g.dispose();
    }
}

// -------------------------------------------------------

class Flower {
    private final int x, y, petals;
    private final Color petalColor, centerColor;
    private final double phase;
    private final double baseRadius;
    private double openAmount = 0;

    public Flower(int x, int y, double baseRadius, Color petalColor, Color centerColor, int petals, double phase) {
        this.x = x;
        this.y = y;
        this.baseRadius = baseRadius;
        this.petalColor = petalColor;
        this.centerColor = centerColor;
        this.petals = petals;
        this.phase = phase;
    }

    public void update(double t) {
        openAmount = Math.min(1.0, Math.max(0.0, Math.sin(t + phase) * 0.5 + 0.5));
    }

    public void draw(Graphics2D g) {
        double radius = baseRadius * 0.4 + openAmount * baseRadius * 0.6;
        double petalLength = radius * (1.2 + openAmount * 0.5);
        double petalWidth = radius * (0.6 + openAmount * 0.3);

        // Stem
        g.setColor(new Color(20, 120, 40));
        g.fillRect(x - 3, y - 100, 6, 100);

        // Leaves
        g.setColor(new Color(30, 150, 60));
        g.fillOval(x - 25, y - 60, 20, 20);
        g.fillOval(x + 5, y - 60, 20, 20);

        // Petals
        g.setColor(petalColor);
        for (int i = 0; i < petals; i++) {
            double angle = 2 * Math.PI * i / petals;
            double px = x + Math.cos(angle) * radius;
            double py = y - 100 + Math.sin(angle) * radius;

            AffineTransform old = g.getTransform();
            g.translate(px, py);
            g.rotate(angle);
            g.fill(new Ellipse2D.Double(-petalWidth / 2, -petalLength, petalWidth, petalLength));
            g.setTransform(old);
        }

        // Center
        g.setColor(centerColor);
        g.fill(new Ellipse2D.Double(x - radius * 0.4, y - 100 - radius * 0.4, radius * 0.8, radius * 0.8));
    }
}

// -------------------------------------------------------

class Insect {
    double x, y, vx, vy;
    boolean right;

    public Insect(double x, double y, double vx, double vy, boolean right) {
        this.x = x; this.y = y;
        this.vx = vx; this.vy = vy;
        this.right = right;
    }

    public void update(int width, int height) {
        x += vx;
        y += Math.sin(x * 0.03) * vy;

        // Respawn when offscreen
        if (x < -100) { x = width + 50; right = false; }
        if (x > width + 100) { x = -50; right = true; }
    }

    public void draw(Graphics2D g) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        if (!right) g.scale(-1, 1);

        g.setColor(Color.BLACK);
        g.fillOval(-5, -2, 10, 4);
        g.setColor(new Color(255, 255, 255, 180));
        g.fillOval(-10, -6, 10, 8);
        g.fillOval(0, -6, 10, 8);

        g.setTransform(old);
    }
}

// -------------------------------------------------------

class Cloud {
    double x, y, w, h;
    double speed;

    public Cloud(double x, double y, double w, double h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
        this.speed = 0.2 + Math.random() * 0.3;
    }

    public void update(int screenWidth) {
        x += speed;
        if (x > screenWidth + 100) x = -200;
    }

    public void draw(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 220));
        g.fillOval((int) x, (int) y, (int) w, (int) h);
        g.fillOval((int) (x + w * 0.3), (int) (y - h * 0.3), (int) (w * 0.9), (int) (h * 0.9));
        g.fillOval((int) (x + w * 0.6), (int) y, (int) (w * 0.8), (int) (h * 0.8));
    }
}
