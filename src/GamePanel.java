import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel {
    enum State { PLAY, WON, LOST, GAME_OVER }

    static final double GRAVITY = 900;
    static final double PATIENCE_DRAIN = 3.5;   // per second, always
    static final double SPILL_COST = 0.10;      // per missed droplet
    static final double EMIT_RATE = 130;        // droplets per second
    static final Ellipse2D.Double BUTTON = new Ellipse2D.Double(790, 40, 80, 80);

    static class Drop { double x, y, vx, vy; }

    final Random rng = new Random();
    final List<Drop> drops = new ArrayList<>();
    final List<double[]> stars = new ArrayList<>();
    final Timer timer;

    Level level;
    int levelIndex = 0, lives = 3;
    State state = State.PLAY;
    boolean streaming;
    double phase, patience, emitAcc, time;
    int hits;
    long last;
    double mouseAngle = 45;

    public GamePanel() {
        setPreferredSize(new Dimension(Level.W, Level.H));
        setFocusable(true);
        for (int i = 0; i < 70; i++) stars.add(new double[]{rng.nextInt(Level.W), rng.nextInt(300), 1 + rng.nextInt(2)});
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { click(e.getPoint()); }
        });
        MouseMotionAdapter mm = new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) { aimAt(e.getPoint()); }
            @Override public void mouseDragged(MouseEvent e) { aimAt(e.getPoint()); }
        };
        addMouseMotionListener(mm);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) click(null);
            }
        });
        timer = new Timer(16, e -> tick());
        loadLevel(0);
    }

    void start() { last = System.nanoTime(); timer.start(); }

    void loadLevel(int n) {
        levelIndex = n;
        level = Level.make(n);
        drops.clear();
        streaming = false;
        phase = 0; patience = 100; hits = 0; emitAcc = 0;
        state = State.PLAY;
    }

    void click(Point p) {
        switch (state) {
            case PLAY -> {
                if (p == null || BUTTON.contains(p)) streaming = !streaming;
            }
            case WON -> loadLevel(levelIndex + 1);
            case LOST -> loadLevel(levelIndex);
            case GAME_OVER -> { lives = 3; loadLevel(0); }
        }
    }

    // ---- simulation ----

    void aimAt(Point p) {
        Point2D.Double o = origin();
        double a = Math.toDegrees(Math.atan2(o.y - p.y, p.x - o.x));
        mouseAngle = Math.max(0, Math.min(90, a));
    }

    /** Mouse direction plus a small tremble; lower concentration trembles more. */
    double aimAngle() {
        double a = mouseAngle + 2.5 / level.concentration * Math.sin(phase * 3);
        return Math.max(0, Math.min(90, a));
    }

    Point2D.Double origin() {
        return new Point2D.Double(level.figX + 26, level.figY - 72);
    }

    void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - last) / 1e9);
        last = now;
        time += dt;

        if (state == State.PLAY) {
            phase += dt * (2.2 / level.concentration);
            patience -= PATIENCE_DRAIN * dt;
            if (streaming) {
                emitAcc += EMIT_RATE * dt;
                Point2D.Double o = origin();
                while (emitAcc >= 1) {
                    emitAcc -= 1;
                    double a = Math.toRadians(aimAngle() + (rng.nextDouble() - 0.5) * level.disposition * 0.8);
                    double v = level.speed * (0.97 + rng.nextDouble() * 0.06);
                    Drop d = new Drop();
                    d.x = o.x; d.y = o.y;
                    d.vx = Math.cos(a) * v; d.vy = -Math.sin(a) * v;
                    drops.add(d);
                }
            }
        }

        for (int i = drops.size() - 1; i >= 0; i--) {
            Drop d = drops.get(i);
            d.vy += GRAVITY * dt;
            d.x += d.vx * dt; d.y += d.vy * dt;
            if (level.target.contains(d.x, d.y)) {
                hits++; drops.remove(i);
            } else if (hitsSolid(d) || d.x < -20 || d.x > Level.W + 20 || d.y > Level.H + 20) {
                if (state == State.PLAY) patience -= SPILL_COST;
                drops.remove(i);
            }
        }

        if (state == State.PLAY) {
            if (hits >= level.goal) { state = State.WON; streaming = false; }
            else if (patience <= 0) {
                patience = 0; streaming = false;
                lives--;
                state = lives <= 0 ? State.GAME_OVER : State.LOST;
            }
        }
        repaint();
    }

    boolean hitsSolid(Drop d) {
        for (Rectangle2D.Double s : level.solids) if (s.contains(d.x, d.y)) return true;
        return false;
    }

    // ---- rendering ----

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (level.bathroom) drawBathroom(g); else drawNight(g);
        drawTarget(g);
        drawDrops(g);
        drawFigure(g);
        if (state == State.PLAY) drawArrow(g);
        drawHud(g);
        drawOverlay(g);
    }

    void drawBathroom(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(150, 185, 205), 0, 500, new Color(205, 225, 235)));
        g.fillRect(0, 0, Level.W, Level.H);
        g.setPaint(new GradientPaint(0, 500, new Color(170, 170, 170), 0, 600, new Color(110, 110, 110)));
        g.fillRect(0, 500, Level.W, 100);
        g.setColor(new Color(90, 90, 90, 140));
        for (int x = -400; x <= 1300; x += 90) g.drawLine(450 + (x - 450) / 3, 500, x, 600);
        for (int y = 520; y < 600; y += 24) g.drawLine(0, y, Level.W, y);
    }

    void drawNight(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(20, 24, 50), 0, 540, new Color(50, 60, 100)));
        g.fillRect(0, 0, Level.W, Level.H);
        g.setColor(new Color(255, 255, 255, 180));
        for (double[] s : stars) g.fillOval((int) s[0], (int) s[1], (int) s[2] + 1, (int) s[2] + 1);
        for (Rectangle2D.Double s : level.solids) {
            g.setColor(new Color(92, 58, 34));
            g.fill(s);
            g.setColor(new Color(36, 110, 40));
            g.fillRoundRect((int) s.x, (int) s.y - 4, (int) s.width, 16, 10, 10);
        }
    }

    void drawTarget(Graphics2D g) {
        Rectangle2D.Double t = level.target;
        double fill = Math.min(1.0, hits / (double) level.goal);
        if (level.bathroom) {
            g.setColor(Color.WHITE);
            g.fillRoundRect((int) t.x, (int) t.y + 14, 70, 56, 20, 20);          // base
            g.fillRoundRect((int) t.x + 40, (int) t.y - 6, 34, 40, 8, 8);        // tank
            g.setColor(new Color(235, 235, 235));
            g.fillRoundRect((int) t.x - 4, (int) t.y + 8, 62, 14, 10, 10);        // seat
            g.setColor(new Color(235, 215, 90, (int) (60 + 180 * fill)));
            g.fillOval((int) t.x + 2, (int) t.y + 10, 52, 8);
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect((int) t.x, (int) t.y + 14, 70, 56, 20, 20);
            g.drawRoundRect((int) t.x + 40, (int) t.y - 6, 34, 40, 8, 8);
        } else {
            Color c = blend(new Color(34, 120, 40), new Color(190, 190, 50), fill * 0.8);
            g.setColor(c);
            for (int i = 0; i < 14; i++) {
                double a = i * 0.9;
                g.fillOval((int) (t.x + t.width / 2 + Math.cos(a) * t.width * 0.32 - 22),
                        (int) (t.y + t.height / 2 + Math.sin(a) * t.height * 0.25 - 14), 44, 34);
            }
            g.fillOval((int) t.x, (int) t.y, (int) t.width, (int) t.height);
            g.setColor(c.darker());
            g.setStroke(new BasicStroke(2f));
            g.drawOval((int) t.x, (int) t.y, (int) t.width, (int) t.height);
        }
    }

    static Color blend(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    void drawDrops(Graphics2D g) {
        g.setColor(new Color(240, 230, 110));
        for (Drop d : drops) g.fillOval((int) d.x - 2, (int) d.y - 2, 5, 5);
    }

    void drawFigure(Graphics2D g) {
        double fx = level.figX, fy = level.figY;
        double hx = fx, hy = fy - 70;
        Path2D.Double body = new Path2D.Double();
        body.moveTo(fx + 6, fy);                    // foot
        body.lineTo(fx - 2, fy - 36);               // knee
        body.lineTo(hx, hy);                        // hip
        body.lineTo(hx - 50, hy - 12);              // shoulder (bent over)
        Stroke outline = new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke fillS = new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        g.setStroke(outline); g.setColor(Color.BLACK); g.draw(body);
        g.setStroke(fillS); g.setColor(new Color(215, 215, 215)); g.draw(body);
        // head
        g.setColor(Color.BLACK); g.fillOval((int) hx - 90, (int) hy - 36, 34, 34);
        g.setColor(new Color(215, 215, 215)); g.fillOval((int) hx - 87, (int) hy - 33, 28, 28);
        g.setColor(Color.BLACK); g.fillOval((int) hx - 81, (int) hy - 25, 8, 8);
        if (state == State.LOST || state == State.GAME_OVER) {
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.drawString("x_x", (int) hx - 92, (int) hy - 40);
        }
    }

    void drawArrow(Graphics2D g) {
        Point2D.Double o = origin();
        double a = Math.toRadians(aimAngle());
        double len = 30 + level.speed / 12.0;
        double dx = Math.cos(a), dy = -Math.sin(a);
        double ex = o.x + dx * len, ey = o.y + dy * len;
        double px = -dy, py = dx;
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(o.x + px * 7, o.y + py * 7);
        arrow.lineTo(ex - dx * 20 + px * 7, ey - dy * 20 + py * 7);
        arrow.lineTo(ex - dx * 20 + px * 18, ey - dy * 20 + py * 18);
        arrow.lineTo(ex, ey);
        arrow.lineTo(ex - dx * 20 - px * 18, ey - dy * 20 - py * 18);
        arrow.lineTo(ex - dx * 20 - px * 7, ey - dy * 20 - py * 7);
        arrow.lineTo(o.x - px * 7, o.y - py * 7);
        arrow.closePath();
        g.setColor(new Color(150, 150, 150, 200)); g.fill(arrow);
        g.setColor(new Color(40, 40, 40, 200)); g.setStroke(new BasicStroke(2f)); g.draw(arrow);
    }

    void drawHud(Graphics2D g) {
        Color txt = level.bathroom ? new Color(30, 30, 30) : new Color(220, 220, 230);
        g.setColor(txt);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g.drawString("Level: " + (levelIndex + 1), 20, 28);
        g.drawString(String.format("Concentration: %.1f", level.concentration), 20, 52);
        g.drawString(String.format("Disposition: %.0f", level.disposition), 20, 72);
        g.drawString(String.format("Pressure: %.0f", level.pressure()), 20, 92);
        g.drawString("Lives: " + lives, 20, 540);
        bar(g, 20, 550, 260, 22, patience / 100.0, "Patience", new Color(60, 200, 90), new Color(40, 40, 40));
        bar(g, 20, 510 - 4, 260, 8, Math.min(1, hits / (double) level.goal), null, new Color(235, 215, 70), new Color(40, 40, 40));
        // GO / STOP button
        boolean on = streaming;
        g.setColor(Color.BLACK); g.fillOval((int) BUTTON.x - 3, (int) BUTTON.y - 3, 86, 86);
        g.setColor(on ? new Color(215, 40, 40) : new Color(60, 200, 60));
        g.fill(BUTTON);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        String s = on ? "STOP!" : "GO!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (float) (BUTTON.x + 40 - fm.stringWidth(s) / 2.0), (float) (BUTTON.y + 49));
    }

    void bar(Graphics2D g, int x, int y, int w, int h, double frac, String label, Color fg, Color bg) {
        g.setColor(bg); g.fillRect(x, y, w, h);
        g.setColor(fg); g.fillRect(x, y, (int) (w * Math.max(0, frac)), h);
        g.setColor(Color.BLACK); g.drawRect(x, y, w, h);
        if (label != null) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.drawString(label, x + 6, y + h - 6);
        }
    }

    void drawOverlay(Graphics2D g) {
        if (state == State.PLAY) return;
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, Level.W, Level.H);
        g.setColor(Color.WHITE);
        String big, small;
        switch (state) {
            case WON -> { big = "YOU DID IT"; small = "Click for next level"; }
            case LOST -> { big = "OUT OF PATIENCE"; small = "Click to retry  (lives left: " + lives + ")"; }
            default -> { big = "GAME OVER"; small = "Click to restart"; }
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 54));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(big, (Level.W - fm.stringWidth(big)) / 2, 270);
        g.setFont(new Font("SansSerif", Font.PLAIN, 22));
        fm = g.getFontMetrics();
        g.drawString(small, (Level.W - fm.stringWidth(small)) / 2, 330);
    }
}
