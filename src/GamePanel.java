import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.prefs.Preferences;

public class GamePanel extends JPanel {
    enum State { TITLE, LEVELS, PLAY, PAUSED, WON, LOST, GAME_OVER }

    static final double EMIT_RATE = 130;   // droplets per second
    static final Rectangle PAUSE_BTN = new Rectangle(840, 16, 44, 44);

    static class Drop { double x, y, vx, vy; }
    static class Btn { Rectangle r; Runnable act; }

    final Random rng = new Random();
    final List<Drop> drops = new ArrayList<>();
    final List<double[]> splash = new ArrayList<>();   // x, y, vx, vy, life
    final List<Btn> btns = new ArrayList<>();
    final Preferences prefs = Preferences.userNodeForPackage(GamePanel.class);
    final Timer timer;

    Level level;
    State state = State.TITLE;
    int levelIndex, lives = 3, unlocked, hits;
    boolean female;
    boolean mouseDown, spaceDown, ignoreHold, streaming;
    double patience, bladder, emitAcc, time, anim, mouseAngle = 45;
    Point mouse = new Point(0, 0);
    long last;

    public GamePanel() {
        setPreferredSize(new Dimension(Level.W, Level.H));
        setFocusable(true);
        unlocked = Math.max(1, Math.min(Level.COUNT, prefs.getInt("unlocked", 1)));
        female = prefs.getBoolean("female", false);

        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) return;
                mouse = e.getPoint();
                if (handleButtons(e.getPoint())) { ignoreHold = true; return; }
                mouseDown = true;
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) return;
                mouseDown = false; ignoreHold = false;
            }
        });
        MouseMotionAdapter mm = new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) { mouse = e.getPoint(); aimAt(mouse); }
            @Override public void mouseDragged(MouseEvent e) { mouse = e.getPoint(); aimAt(mouse); }
        };
        addMouseMotionListener(mm);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ESCAPE -> escape();
                    case KeyEvent.VK_SPACE -> spaceDown = true;
                }
            }
            @Override public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) spaceDown = false;
            }
        });
        timer = new Timer(16, e -> tick());
    }

    void start() { last = System.nanoTime(); timer.start(); }

    // ---------- flow ----------

    void escape() {
        switch (state) {
            case PLAY -> state = State.PAUSED;
            case PAUSED -> { state = State.PLAY; ignoreHold = true; }
            case LEVELS -> state = State.TITLE;
            default -> { }
        }
    }

    void startLevel(int n) {
        levelIndex = n;
        level = Level.make(n);
        drops.clear(); splash.clear();
        patience = 100; bladder = level.bladder; hits = 0; emitAcc = 0; time = 0;
        lives = 3;
        level.update(0);
        state = State.PLAY;
    }

    void retryLevel() {
        level = Level.make(levelIndex);
        drops.clear(); splash.clear();
        patience = 100; bladder = level.bladder; hits = 0; emitAcc = 0; time = 0;
        level.update(0);
        state = State.PLAY;
    }

    boolean handleButtons(Point p) {
        for (int i = btns.size() - 1; i >= 0; i--) {
            Btn b = btns.get(i);
            if (b.r.contains(p)) { b.act.run(); return true; }
        }
        return false;
    }

    void lose() {
        streaming = false;
        lives--;
        state = lives <= 0 ? State.GAME_OVER : State.LOST;
    }

    // ---------- simulation ----------

    Point2D.Double origin() {
        return new Point2D.Double(level.figX + Level.originX(female), level.figY - Level.originY(female));
    }

    void aimAt(Point p) {
        if (level == null) return;
        Point2D.Double o = origin();
        double a = Math.toDegrees(Math.atan2(o.y - p.y, p.x - o.x));
        mouseAngle = Math.max(0, Math.min(90, a));
    }

    double aimAngle() {
        double a = mouseAngle + 1.5 / level.concentration * Math.sin(time * 7.3) * Math.cos(time * 3.1);
        return Math.max(0, Math.min(90, a));
    }

    void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - last) / 1e9);
        last = now;
        anim += dt;

        boolean inGame = state == State.PLAY || state == State.WON || state == State.LOST || state == State.GAME_OVER;
        if (inGame) {
            streaming = state == State.PLAY && !ignoreHold && (mouseDown || spaceDown) && bladder >= 1;
            if (state == State.PLAY) {
                time += dt;
                level.update(time);
                patience -= level.drain * dt;
                if (streaming) emit(dt);
            }
            moveDrops(dt);
            moveSplash(dt);
            if (state == State.PLAY) {
                if (hits >= level.goal) win();
                else if (patience <= 0) { patience = 0; lose(); }
                else if (bladder < 1 && drops.isEmpty()) lose();
            }
        }
        repaint();
    }

    void emit(double dt) {
        emitAcc += EMIT_RATE * dt;
        Point2D.Double o = origin();
        while (emitAcc >= 1 && bladder >= 1) {
            emitAcc -= 1; bladder -= 1;
            double a = Math.toRadians(aimAngle() + (rng.nextDouble() - 0.5) * level.disposition * 0.8);
            double v = level.speed * (0.97 + rng.nextDouble() * 0.06);
            Drop d = new Drop();
            d.x = o.x; d.y = o.y; d.vx = Math.cos(a) * v; d.vy = -Math.sin(a) * v;
            drops.add(d);
        }
        if (emitAcc > 3) emitAcc = 3;
    }

    void moveDrops(double dt) {
        for (int i = drops.size() - 1; i >= 0; i--) {
            Drop d = drops.get(i);
            d.vx += level.wind * dt;
            d.vy += Level.GRAVITY * dt;
            d.x += d.vx * dt; d.y += d.vy * dt;
            if (level.target.contains(d.x, d.y)) {
                hits++; drops.remove(i);
                if (rng.nextInt(4) == 0) spawnSplash(d.x, d.y, 1);
            } else if (hitsSolid(d)) {
                if (state == State.PLAY) patience -= level.spill;
                if (rng.nextInt(3) == 0) spawnSplash(d.x, d.y, 2);
                drops.remove(i);
            } else if (d.x < -20 || d.x > Level.W + 20 || d.y > Level.H + 20) {
                if (state == State.PLAY) patience -= level.spill;
                drops.remove(i);
            }
        }
    }

    void spawnSplash(double x, double y, int n) {
        for (int i = 0; i < n; i++)
            splash.add(new double[]{x, y, (rng.nextDouble() - 0.5) * 120, -60 - rng.nextDouble() * 120, 0.35});
    }

    void moveSplash(double dt) {
        for (int i = splash.size() - 1; i >= 0; i--) {
            double[] s = splash.get(i);
            s[3] += 600 * dt; s[0] += s[2] * dt; s[1] += s[3] * dt; s[4] -= dt;
            if (s[4] <= 0) splash.remove(i);
        }
    }

    boolean hitsSolid(Drop d) {
        for (Rectangle2D.Double s : level.solids) if (s.contains(d.x, d.y)) return true;
        return false;
    }

    void win() {
        streaming = false;
        state = State.WON;
        if (levelIndex + 1 >= unlocked && unlocked < Level.COUNT) {
            unlocked = levelIndex + 2;
            prefs.putInt("unlocked", unlocked);
        }
    }

    // ---------- rendering ----------

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        btns.clear();
        switch (state) {
            case TITLE -> drawTitle(g);
            case LEVELS -> drawLevelSelect(g);
            default -> {
                drawScene(g);
                drawHud(g);
                switch (state) {
                    case PAUSED -> drawPause(g);
                    case WON -> drawWon(g);
                    case LOST -> drawLost(g);
                    case GAME_OVER -> drawGameOver(g);
                    default -> { }
                }
            }
        }
    }

    void drawScene(Graphics2D g) {
        Painter.background(g, level, anim);
        for (Rectangle2D.Double s : level.solids) Painter.solid(g, level, s);
        Painter.target(g, level, Math.min(1.0, hits / (double) level.goal));
        // droplets
        for (Drop d : drops) {
            double sp = Math.hypot(d.vx, d.vy);
            double tx = d.vx / sp * 7, ty = d.vy / sp * 7;
            g.setColor(new Color(244, 232, 90, 120));
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(d.x - tx, d.y - ty, d.x, d.y));
            g.setColor(new Color(255, 244, 120));
            g.fillOval((int) d.x - 2, (int) d.y - 2, 5, 5);
        }
        g.setColor(new Color(244, 232, 100, 200));
        for (double[] s : splash) g.fillOval((int) s[0] - 1, (int) s[1] - 1, 3, 3);
        int mood = state == State.PLAY ? (streaming ? 1 : 0) : state == State.WON ? 1 : 2;
        Painter.person(g, level.figX, level.figY, female, mood, anim);
        if (state == State.PLAY) {
            Point2D.Double o = origin();
            Painter.arrow(g, o.x, o.y, aimAngle(), 36 + level.speed / 14.0);
        }
        if (level.theme == Level.Theme.BATHROOM) {
            g.setPaint(new RadialGradientPaint(new Point2D.Double(450, 300), 620f, new float[]{0.6f, 1f},
                    new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 90)}));
            g.fillRect(0, 0, Level.W, Level.H);
        }
    }

    // ----- HUD -----

    void drawHud(Graphics2D g) {
        // stats panel
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(12, 12, 200, level.wind != 0 ? 118 : 98, 14, 14);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Level " + (levelIndex + 1) + " - " + level.name(), 24, 32);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString(String.format("Concentration: %.1f", level.concentration), 24, 52);
        g.drawString(String.format("Disposition: %.1f", level.disposition), 24, 70);
        g.drawString(String.format("Pressure: %.1f", level.pressure()), 24, 88);
        if (level.wind != 0) g.drawString("Wind: " + (level.wind > 0 ? "→ " : "← ") + (int) Math.abs(level.wind / 10), 24, 108);

        // lives
        for (int i = 0; i < 3; i++) heart(g, 700 + i * 28, 20, i < lives);
        // bars
        bar(g, 300, 38, 300, 18, patience / 100.0, "Patience", new Color(70, 200, 100));
        bar(g, 300, 62, 300, 18, bladder / level.bladder, "Bladder", new Color(230, 190, 60));
        // goal bar
        bar(g, 300, 14, 300, 16, hits / (double) level.goal, null, new Color(236, 214, 70));
        g.setColor(Color.WHITE); g.setFont(new Font("SansSerif", Font.BOLD, 12));
        String s = Math.min(100, (int) (100.0 * hits / level.goal)) + "%";
        g.drawString(s, 300 + 150 - g.getFontMetrics().stringWidth(s) / 2, 27);
        // pause button
        boolean hov = PAUSE_BTN.contains(mouse);
        g.setColor(new Color(0, 0, 0, hov ? 180 : 120));
        g.fillRoundRect(PAUSE_BTN.x, PAUSE_BTN.y, 44, 44, 12, 12);
        g.setColor(Color.WHITE);
        g.fillRect(PAUSE_BTN.x + 14, PAUSE_BTN.y + 12, 6, 20);
        g.fillRect(PAUSE_BTN.x + 25, PAUSE_BTN.y + 12, 6, 20);
        if (state == State.PLAY) reg(PAUSE_BTN, () -> { state = State.PAUSED; });
        // hint
        if (state == State.PLAY && time < 6) {
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.setColor(new Color(255, 255, 255, (int) (230 * Math.min(1, (6 - time)))));
            String h = "Aim with the mouse - hold LEFT CLICK to go";
            g.drawString(h, (Level.W - g.getFontMetrics().stringWidth(h)) / 2, 580);
        }
    }

    void heart(Graphics2D g, int x, int y, boolean full) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(x + 10, y + 18);
        p.curveTo(x - 6, y + 6, x + 2, y - 4, x + 10, y + 4);
        p.curveTo(x + 18, y - 4, x + 26, y + 6, x + 10, y + 18);
        g.setColor(full ? new Color(224, 50, 70) : new Color(60, 60, 70, 160));
        g.fill(p);
        g.setColor(new Color(0, 0, 0, 160)); g.setStroke(new BasicStroke(1.5f)); g.draw(p);
    }

    void bar(Graphics2D g, int x, int y, int w, int h, double frac, String label, Color fg) {
        frac = Math.max(0, Math.min(1, frac));
        g.setColor(new Color(0, 0, 0, 150)); g.fillRoundRect(x, y, w, h, h, h);
        g.setPaint(new GradientPaint(0, y, fg.brighter(), 0, y + h, fg.darker()));
        if (frac > 0) g.fillRoundRect(x, y, Math.max(h, (int) (w * frac)), h, h, h);
        g.setColor(new Color(255, 255, 255, 160)); g.setStroke(new BasicStroke(1.5f)); g.drawRoundRect(x, y, w, h, h, h);
        if (label != null) {
            g.setColor(Color.WHITE); g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString(label, x + 10, y + h - 6);
        }
    }

    // ----- overlays -----

    void dim(Graphics2D g, int a) {
        g.setColor(new Color(0, 0, 0, a)); g.fillRect(0, 0, Level.W, Level.H);
    }

    void centered(Graphics2D g, String s, int y, Font f, Color c) {
        g.setFont(f);
        int x = (Level.W - g.getFontMetrics().stringWidth(s)) / 2;
        g.setColor(new Color(0, 0, 0, 160)); g.drawString(s, x + 3, y + 3);
        g.setColor(c); g.drawString(s, x, y);
    }

    void reg(Rectangle r, Runnable act) { Btn b = new Btn(); b.r = r; b.act = act; btns.add(b); }

    void button(Graphics2D g, int cx, int y, int w, String label, Runnable act) {
        Rectangle r = new Rectangle(cx - w / 2, y, w, 46);
        boolean hov = r.contains(mouse);
        g.setPaint(new GradientPaint(0, y, hov ? new Color(110, 190, 120) : new Color(70, 150, 90),
                0, y + 46, hov ? new Color(50, 130, 70) : new Color(34, 96, 56)));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);
        g.setColor(new Color(255, 255, 255, 170)); g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 16, 16);
        g.setFont(new Font("SansSerif", Font.BOLD, 20)); g.setColor(Color.WHITE);
        g.drawString(label, cx - g.getFontMetrics().stringWidth(label) / 2, y + 31);
        reg(r, act);
    }

    void drawPause(Graphics2D g) {
        dim(g, 170);
        centered(g, "PAUSED", 200, new Font("SansSerif", Font.BOLD, 58), Color.WHITE);
        button(g, 450, 240, 260, "Resume", () -> state = State.PLAY);
        button(g, 450, 298, 260, "Restart Level", this::retryLevel);
        button(g, 450, 356, 260, "Level Select", () -> state = State.LEVELS);
        button(g, 450, 414, 260, "Main Menu", () -> state = State.TITLE);
    }

    void drawWon(Graphics2D g) {
        dim(g, 160);
        boolean last = levelIndex + 1 >= Level.COUNT;
        centered(g, last ? "YOU BEAT THEM ALL!" : "YOU DID IT", 230, new Font("SansSerif", Font.BOLD, 54), new Color(255, 240, 140));
        if (!last) button(g, 450, 280, 280, "Next Level", () -> startLevel(levelIndex + 1));
        button(g, 450, last ? 280 : 338, 280, "Level Select", () -> state = State.LEVELS);
    }

    void drawLost(Graphics2D g) {
        dim(g, 160);
        centered(g, bladder < 1 ? "OUT OF BLADDER" : "OUT OF PATIENCE", 230, new Font("SansSerif", Font.BOLD, 50), new Color(255, 140, 130));
        centered(g, "Lives left: " + lives, 272, new Font("SansSerif", Font.PLAIN, 22), Color.WHITE);
        button(g, 450, 305, 280, "Try Again", this::retryLevel);
        button(g, 450, 363, 280, "Level Select", () -> state = State.LEVELS);
    }

    void drawGameOver(Graphics2D g) {
        dim(g, 190);
        centered(g, "GAME OVER", 230, new Font("SansSerif", Font.BOLD, 62), new Color(255, 110, 110));
        button(g, 450, 280, 280, "Restart Level", () -> startLevel(levelIndex));
        button(g, 450, 338, 280, "Level Select", () -> state = State.LEVELS);
    }

    // ----- title / level select -----

    void drawTitle(Graphics2D g) {
        Painter.forest(g, anim);
        grassStrip(g);
        centered(g, "PISS GAME", 130, new Font("SansSerif", Font.BOLD, 84), new Color(255, 236, 120));
        centered(g, "Choose your character", 175, new Font("SansSerif", Font.PLAIN, 22), Color.WHITE);
        charCard(g, 250, false);
        charCard(g, 650, true);
        button(g, 450, 450, 280, "PLAY", () -> state = State.LEVELS);
        button(g, 450, 506, 280, "Quit", () -> System.exit(0));
        g.setFont(new Font("SansSerif", Font.PLAIN, 13)); g.setColor(new Color(255, 255, 255, 190));
        String h = "Mouse: aim   |   Hold left click: go   |   Esc: pause";
        g.drawString(h, (Level.W - g.getFontMetrics().stringWidth(h)) / 2, 580);
    }

    void grassStrip(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 520, new Color(52, 34, 24), 0, 600, new Color(30, 20, 16)));
        g.fillRect(0, 520, Level.W, 80);
        Painter.grassTop(g, 0, 520, Level.W, new Color(34, 120, 44), new Color(22, 84, 34));
    }

    void charCard(Graphics2D g, int cx, boolean isFemale) {
        Rectangle r = new Rectangle(cx - 110, 200, 220, 230);
        boolean sel = female == isFemale, hov = r.contains(mouse);
        g.setColor(new Color(0, 0, 0, sel ? 150 : 90));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 22, 22);
        g.setColor(sel ? new Color(255, 236, 120) : new Color(255, 255, 255, hov ? 160 : 70));
        g.setStroke(new BasicStroke(sel ? 4f : 2f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 22, 22);
        Graphics2D gg = (Graphics2D) g.create();
        gg.translate(cx, 392); gg.scale(1.15, 1.15);
        Painter.person(gg, 0, 0, isFemale, sel ? 1 : 0, anim);
        gg.dispose();
        g.setFont(new Font("SansSerif", Font.BOLD, 18)); g.setColor(Color.WHITE);
        String n = isFemale ? "Female" : "Male";
        g.drawString(n, cx - g.getFontMetrics().stringWidth(n) / 2, 424);
        reg(r, () -> { female = isFemale; prefs.putBoolean("female", female); });
    }

    void drawLevelSelect(Graphics2D g) {
        Painter.forest(g, anim);
        grassStrip(g);
        dim(g, 90);
        centered(g, "SELECT LEVEL", 80, new Font("SansSerif", Font.BOLD, 52), Color.WHITE);
        int cw = 190, ch = 104, gap = 20, x0 = (Level.W - (4 * cw + 3 * gap)) / 2;
        for (int i = 0; i < Level.COUNT; i++) {
            int x = x0 + (i % 4) * (cw + gap), y = 120 + (i / 4) * (ch + gap);
            Rectangle r = new Rectangle(x, y, cw, ch);
            boolean open = i < unlocked, hov = r.contains(mouse) && open;
            Level.Theme th = i == 0 ? Level.Theme.BATHROOM : i <= 4 ? Level.Theme.FOREST : i <= 8 ? Level.Theme.DESERT : Level.Theme.CITY;
            Color c = switch (th) {
                case BATHROOM -> new Color(110, 160, 190);
                case FOREST -> new Color(50, 110, 80);
                case DESERT -> new Color(200, 120, 70);
                case CITY -> new Color(100, 80, 140);
            };
            g.setPaint(new GradientPaint(0, y, open ? c.brighter() : Color.DARK_GRAY, 0, y + ch, open ? c.darker() : Color.BLACK));
            g.fillRoundRect(x, y, cw, ch, 18, 18);
            g.setColor(hov ? Color.WHITE : new Color(255, 255, 255, 110)); g.setStroke(new BasicStroke(hov ? 4f : 2f));
            g.drawRoundRect(x, y, cw, ch, 18, 18);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 40));
            String num = String.valueOf(i + 1);
            g.drawString(num, x + 18, y + 58);
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            String nm = switch (th) { case BATHROOM -> "Bathroom"; case FOREST -> "Night Forest"; case DESERT -> "Desert"; case CITY -> "City Alley"; };
            g.drawString(open ? nm : "Locked", x + 18, y + 86);
            if (!open) {   // padlock
                g.setColor(new Color(220, 220, 230));
                g.fillRoundRect(x + cw - 56, y + 40, 30, 24, 6, 6);
                g.setStroke(new BasicStroke(4f)); g.drawArc(x + cw - 52, y + 24, 22, 28, 0, 180);
            } else {
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                String d = i < 4 ? "Easy" : i < 8 ? "Medium" : "Hard";
                g.drawString(d, x + cw - 18 - g.getFontMetrics().stringWidth(d), y + 24);
            }
            final int lv = i;
            if (open) reg(r, () -> startLevel(lv));
        }
        button(g, 450, 510, 220, "Back", () -> state = State.TITLE);
    }
}
