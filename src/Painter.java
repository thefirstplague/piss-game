import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/** All the drawing: scenes, targets and the two playable characters. */
public final class Painter {
    private Painter() {}

    static final Color OUTLINE = new Color(30, 22, 24);

    static Color mix(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    // ================= scenes =================

    static void background(Graphics2D g, Level l, double t) {
        switch (l.theme) {
            case BATHROOM -> bathroom(g);
            case FOREST -> forest(g, t);
            case DESERT -> desert(g);
            case CITY -> city(g);
        }
    }

    static void bathroom(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(160, 195, 212), 0, 500, new Color(214, 231, 238)));
        g.fillRect(0, 0, Level.W, 500);
        g.setColor(new Color(255, 255, 255, 60));
        for (int x = 0; x < Level.W; x += 60) g.drawLine(x, 0, x, 500);
        for (int y = 0; y < 500; y += 60) g.drawLine(0, y, Level.W, y);
        // window with light
        g.setColor(new Color(255, 255, 230, 120));
        g.fillRect(380, 70, 140, 130);
        g.setPaint(new GradientPaint(0, 80, new Color(190, 225, 250), 0, 190, new Color(240, 250, 255)));
        g.fillRect(390, 80, 120, 110);
        g.setColor(new Color(240, 240, 240)); g.setStroke(new BasicStroke(5f));
        g.drawRect(390, 80, 120, 110); g.drawLine(450, 80, 450, 190); g.drawLine(390, 135, 510, 135);
        // baseboard
        g.setColor(new Color(235, 238, 240)); g.fillRect(0, 485, Level.W, 15);
        // floor
        g.setPaint(new GradientPaint(0, 500, new Color(176, 176, 182), 0, 600, new Color(98, 98, 106)));
        g.fillRect(0, 500, Level.W, 100);
        g.setColor(new Color(70, 70, 78, 150)); g.setStroke(new BasicStroke(1.2f));
        for (int x = -500; x <= 1400; x += 100) g.drawLine(450 + (x - 450) / 3, 500, x, 600);
        for (int y = 520; y < 600; y += 22) g.drawLine(0, y, Level.W, y);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(450, 300), 620f, new float[]{0.55f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 110)}));
        g.fillRect(0, 0, Level.W, Level.H);
    }

    static void forest(Graphics2D g, double t) {
        g.setPaint(new GradientPaint(0, 0, new Color(8, 12, 34), 0, 540, new Color(40, 60, 100)));
        g.fillRect(0, 0, Level.W, Level.H);
        Random r = new Random(5);
        for (int i = 0; i < 90; i++) {
            int a = 90 + r.nextInt(160);
            g.setColor(new Color(255, 255, 255, a));
            int s = 1 + r.nextInt(2);
            g.fillOval(r.nextInt(Level.W), r.nextInt(300), s, s);
        }
        g.setPaint(new RadialGradientPaint(new Point2D.Double(730, 100), 120f, new float[]{0f, 1f},
                new Color[]{new Color(235, 240, 255, 130), new Color(235, 240, 255, 0)}));
        g.fillOval(610, -20, 240, 240);
        g.setColor(new Color(240, 244, 255)); g.fillOval(710, 80, 40, 40);
        g.setColor(new Color(210, 218, 240)); g.fillOval(722, 92, 10, 10);
        // tree rows
        for (int row = 0; row < 2; row++) {
            g.setColor(row == 0 ? new Color(14, 34, 40) : new Color(10, 24, 28));
            double yb = row == 0 ? 470 : 500;
            for (int x = -20 + row * 30; x < Level.W + 40; x += 70) {
                int h = 120 + ((x * 31 + row * 17) % 60);
                Path2D.Double p = new Path2D.Double();
                p.moveTo(x - 36, yb); p.lineTo(x, yb - h); p.lineTo(x + 36, yb); p.closePath();
                g.fill(p);
            }
        }
        // fireflies
        for (int i = 0; i < 14; i++) {
            double fx = (i * 137 + Math.sin(t * 0.6 + i) * 30) % Level.W;
            double fy = 250 + (i * 53) % 220 + Math.cos(t * 0.8 + i * 1.7) * 18;
            int a = (int) (110 + 100 * Math.sin(t * 2 + i));
            g.setColor(new Color(220, 255, 120, Math.max(30, a)));
            g.fillOval((int) fx, (int) fy, 4, 4);
            g.setColor(new Color(220, 255, 120, 30)); g.fillOval((int) fx - 4, (int) fy - 4, 12, 12);
        }
    }

    static void desert(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(86, 52, 110), 0, 420, new Color(244, 150, 80)));
        g.fillRect(0, 0, Level.W, Level.H);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(620, 400), 200f, new float[]{0f, 1f},
                new Color[]{new Color(255, 230, 150, 170), new Color(255, 200, 100, 0)}));
        g.fillOval(420, 200, 400, 400);
        g.setColor(new Color(255, 236, 170)); g.fillOval(585, 365, 70, 70);
        g.setColor(new Color(92, 48, 70));
        Path2D.Double m = new Path2D.Double();
        m.moveTo(0, 470); m.lineTo(110, 380); m.lineTo(190, 430); m.lineTo(320, 340); m.lineTo(430, 440);
        m.lineTo(560, 400); m.lineTo(700, 450); m.lineTo(820, 370); m.lineTo(900, 430); m.lineTo(900, 540); m.lineTo(0, 540);
        m.closePath(); g.fill(m);
        g.setColor(new Color(176, 98, 60));
        Path2D.Double d = new Path2D.Double();
        d.moveTo(0, 500);
        for (int x = 0; x <= Level.W; x += 20) d.lineTo(x, 490 + Math.sin(x / 90.0) * 18);
        d.lineTo(Level.W, 560); d.lineTo(0, 560); d.closePath(); g.fill(d);
    }

    static void city(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(10, 12, 28), 0, 540, new Color(58, 44, 80)));
        g.fillRect(0, 0, Level.W, Level.H);
        Random r = new Random(9);
        g.setColor(new Color(255, 255, 255, 150));
        for (int i = 0; i < 40; i++) g.fillOval(r.nextInt(Level.W), r.nextInt(180), 2, 2);
        int x = -10;
        while (x < Level.W) {
            int w = 60 + r.nextInt(70), h = 160 + r.nextInt(240);
            g.setColor(new Color(18 + r.nextInt(14), 18 + r.nextInt(14), 34 + r.nextInt(18)));
            g.fillRect(x, 540 - h, w, h);
            for (int wy = 540 - h + 14; wy < 520; wy += 22)
                for (int wx = x + 8; wx < x + w - 10; wx += 16) {
                    if (r.nextInt(3) == 0) { g.setColor(new Color(255, 214, 120, 190)); g.fillRect(wx, wy, 8, 11); }
                }
            x += w + 4;
        }
        // street lamp glow
        g.setPaint(new RadialGradientPaint(new Point2D.Double(700, 330), 160f, new float[]{0f, 1f},
                new Color[]{new Color(255, 210, 120, 90), new Color(255, 210, 120, 0)}));
        g.fillOval(540, 170, 320, 320);
    }

    static void solid(Graphics2D g, Level l, Rectangle2D.Double s) {
        int x = (int) s.x, y = (int) s.y, w = (int) s.width, h = (int) s.height;
        switch (l.theme) {
            case BATHROOM -> { }   // floor drawn by the scene
            case FOREST -> {
                g.setPaint(new GradientPaint(0, y, new Color(110, 72, 42), 0, y + Math.min(h, 200), new Color(52, 34, 24)));
                g.fillRect(x, y, w, h);
                g.setColor(new Color(0, 0, 0, 40));
                for (int yy = y + 24; yy < y + h; yy += 26) g.drawLine(x, yy, x + w, yy + 6);
                grassTop(g, x, y, w, new Color(34, 120, 44), new Color(22, 84, 34));
            }
            case DESERT -> {
                g.setPaint(new GradientPaint(0, y, new Color(206, 130, 82), 0, y + Math.min(h, 200), new Color(122, 66, 48)));
                g.fillRect(x, y, w, h);
                g.setColor(new Color(90, 40, 30, 70));
                for (int yy = y + 20; yy < y + h; yy += 22) g.drawLine(x, yy, x + w, yy - 4);
                g.setColor(new Color(236, 196, 130)); g.fillRoundRect(x, y - 3, w, 14, 8, 8);
            }
            case CITY -> {
                boolean ground = s.width >= Level.W - 1;
                if (ground) {
                    g.setPaint(new GradientPaint(0, y, new Color(72, 72, 82), 0, y + h, new Color(36, 36, 44)));
                    g.fillRect(x, y, w, h);
                    g.setColor(new Color(110, 110, 120)); g.fillRect(x, y, w, 8);
                    g.setColor(new Color(255, 255, 255, 40)); g.drawLine(x, y + 8, x + w, y + 8);
                } else {
                    g.setColor(new Color(120, 52, 44)); g.fillRect(x, y, w, h);
                    g.setColor(new Color(60, 24, 22));
                    for (int yy = y; yy < y + h; yy += 12) {
                        g.drawLine(x, yy, x + w, yy);
                        for (int xx = x + ((yy - y) / 12 % 2) * 9; xx < x + w; xx += 18) g.drawLine(xx, yy, xx, yy + 12);
                    }
                    g.setColor(new Color(150, 150, 156)); g.fillRect(x - 3, y - 6, w + 6, 8);
                }
            }
        }
    }

    static void grassTop(Graphics2D g, int x, int y, int w, Color light, Color dark) {
        g.setColor(dark); g.fillRect(x, y - 2, w, 14);
        g.setColor(light);
        for (int xx = x; xx < x + w; xx += 6) {
            int hh = 6 + (xx * 7) % 7;
            Path2D.Double p = new Path2D.Double();
            p.moveTo(xx, y + 6); p.lineTo(xx + 3, y - hh); p.lineTo(xx + 6, y + 6); p.closePath();
            g.fill(p);
        }
    }

    // ================= targets =================

    static void target(Graphics2D g, Level l, double fill) {
        Rectangle2D.Double t = l.target;
        double x = t.x, y = t.y, w = t.width, h = t.height;
        switch (l.kind) {
            case TOILET -> toilet(g, x, y, w, h, fill);
            case BUSH -> bush(g, x, y, w, h, fill);
            case CACTUS -> cactus(g, x, y, w, h, fill);
            case HYDRANT -> hydrant(g, x, y, w, h, fill);
        }
    }

    static void toilet(Graphics2D g, double x, double y, double w, double h, double fill) {
        g.setColor(new Color(0, 0, 0, 40)); g.fillOval((int) x - 4, (int) (y + h - 5), (int) w + 14, 10);
        RoundRectangle2D tank = new RoundRectangle2D.Double(x + w * 0.52, y - h * 0.08, w * 0.5, h * 0.55, 8, 8);
        g.setPaint(new GradientPaint((float) tank.getX(), 0, Color.WHITE, (float) (tank.getX() + tank.getWidth()), 0, new Color(205, 215, 222)));
        g.fill(tank); g.setColor(OUTLINE); g.setStroke(new BasicStroke(2f)); g.draw(tank);
        RoundRectangle2D lid = new RoundRectangle2D.Double(x + w * 0.5, y - h * 0.14, w * 0.54, h * 0.1, 6, 6);
        g.setColor(new Color(236, 240, 244)); g.fill(lid); g.setColor(OUTLINE); g.draw(lid);
        Path2D.Double bowl = new Path2D.Double();
        bowl.moveTo(x, y + h * 0.2);
        bowl.lineTo(x + w * 0.8, y + h * 0.2);
        bowl.curveTo(x + w * 0.8, y + h * 0.62, x + w * 0.6, y + h * 0.7, x + w * 0.55, y + h * 0.78);
        bowl.lineTo(x + w * 0.7, y + h);
        bowl.lineTo(x + w * 0.22, y + h);
        bowl.lineTo(x + w * 0.3, y + h * 0.78);
        bowl.curveTo(x + w * 0.1, y + h * 0.66, x, y + h * 0.5, x, y + h * 0.2);
        bowl.closePath();
        g.setPaint(new GradientPaint((float) x, 0, Color.WHITE, (float) (x + w), 0, new Color(200, 210, 218)));
        g.fill(bowl); g.setColor(OUTLINE); g.draw(bowl);
        g.setColor(new Color(236, 240, 244)); g.fillOval((int) (x - 4), (int) (y + h * 0.1), (int) (w * 0.9), (int) (h * 0.2));
        g.setColor(OUTLINE); g.drawOval((int) (x - 4), (int) (y + h * 0.1), (int) (w * 0.9), (int) (h * 0.2));
        g.setColor(mix(new Color(150, 205, 235, 200), new Color(236, 214, 70, 230), fill));
        g.fillOval((int) (x + 4), (int) (y + h * 0.16), (int) (w * 0.74), (int) (h * 0.12));
    }

    static void bush(Graphics2D g, double x, double y, double w, double h, double fill) {
        Color dark = mix(new Color(16, 70, 28), new Color(110, 120, 30), fill * 0.8);
        Color mid = mix(new Color(30, 112, 40), new Color(160, 170, 44), fill * 0.8);
        Color light = mix(new Color(70, 160, 58), new Color(205, 205, 70), fill * 0.8);
        Random r = new Random(3);
        for (int layer = 0; layer < 3; layer++) {
            g.setColor(layer == 0 ? dark : layer == 1 ? mid : light);
            for (int i = 0; i < 16; i++) {
                double a = r.nextDouble() * Math.PI * 2, d = r.nextDouble();
                double bx = x + w / 2 + Math.cos(a) * w * 0.34 * d - w * 0.2;
                double by = y + h / 2 + Math.sin(a) * h * 0.3 * d - h * 0.2 - layer * h * 0.07;
                g.fillOval((int) bx, (int) by, (int) (w * 0.4), (int) (h * 0.55));
            }
        }
    }

    static void cactus(Graphics2D g, double x, double y, double w, double h, double fill) {
        Color a = mix(new Color(46, 140, 70), new Color(170, 175, 60), fill * 0.8);
        Color b = mix(new Color(24, 96, 50), new Color(120, 120, 40), fill * 0.8);
        g.setColor(new Color(0, 0, 0, 40)); g.fillOval((int) (x - 8), (int) (y + h - 5), (int) w + 16, 10);
        // arms
        g.setStroke(new BasicStroke((float) (w * 0.28), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double left = new Path2D.Double();
        left.moveTo(x + w * 0.5, y + h * 0.7); left.lineTo(x - w * 0.15, y + h * 0.7); left.lineTo(x - w * 0.15, y + h * 0.38);
        g.setColor(b); g.draw(left);
        Path2D.Double right = new Path2D.Double();
        right.moveTo(x + w * 0.5, y + h * 0.55); right.lineTo(x + w * 1.15, y + h * 0.55); right.lineTo(x + w * 1.15, y + h * 0.22);
        g.draw(right);
        RoundRectangle2D body = new RoundRectangle2D.Double(x + w * 0.18, y, w * 0.64, h, w * 0.6, w * 0.6);
        g.setPaint(new GradientPaint((float) body.getX(), 0, a, (float) (body.getX() + body.getWidth()), 0, b));
        g.fill(body);
        g.setColor(new Color(240, 240, 200, 200)); g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < 9; i++) {
            double sx = x + w * 0.3 + (i % 3) * w * 0.2, sy = y + h * 0.1 + (i / 3) * h * 0.28;
            g.drawLine((int) sx, (int) sy, (int) sx + 2, (int) sy - 3);
        }
    }

    static void hydrant(Graphics2D g, double x, double y, double w, double h, double fill) {
        Color red = mix(new Color(206, 34, 36), new Color(214, 150, 40), fill * 0.6);
        Color dark = red.darker().darker();
        g.setColor(new Color(0, 0, 0, 60)); g.fillOval((int) (x - 6), (int) (y + h - 5), (int) w + 12, 10);
        g.setPaint(new GradientPaint((float) x, 0, red.brighter(), (float) (x + w), 0, dark));
        g.fillRoundRect((int) (x + w * 0.1), (int) (y + h * 0.25), (int) (w * 0.8), (int) (h * 0.75), 8, 8);
        g.fillRoundRect((int) (x + w * 0.2), (int) (y + h * 0.08), (int) (w * 0.6), (int) (h * 0.22), 10, 10);
        g.setColor(dark); g.fillRoundRect((int) (x + w * 0.05), (int) (y + h * 0.78), (int) (w * 0.9), (int) (h * 0.22), 6, 6);
        g.setColor(mix(new Color(200, 200, 205), new Color(230, 200, 90), fill));
        g.fillOval((int) (x - w * 0.12), (int) (y + h * 0.45), (int) (w * 0.3), (int) (h * 0.22));
        g.fillOval((int) (x + w * 0.82), (int) (y + h * 0.45), (int) (w * 0.3), (int) (h * 0.22));
        g.fillOval((int) (x + w * 0.38), (int) (y + h * 0.0), (int) (w * 0.24), (int) (h * 0.14));
        g.setColor(OUTLINE); g.setStroke(new BasicStroke(1.6f));
        g.drawRoundRect((int) (x + w * 0.1), (int) (y + h * 0.25), (int) (w * 0.8), (int) (h * 0.75), 8, 8);
    }

    // ================= characters =================

    private static void limb(Graphics2D g, Color c, float width, double... p) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) path.lineTo(p[i], p[i + 1]);
        g.setStroke(new BasicStroke(width + 3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(OUTLINE); g.draw(path);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(c); g.draw(path);
        g.setStroke(new BasicStroke(Math.max(2f, width * 0.28f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(255, 255, 255, 40)); g.draw(path);
    }

    /** mood: 0 normal, 1 relieved (peeing), 2 defeated. (x, y) = point between the feet on the ground. */
    static void person(Graphics2D g, double x, double y, boolean female, int mood, double t) {
        g.setColor(new Color(0, 0, 0, 70)); g.fillOval((int) x - 44, (int) y - 5, 90, 12);

        Color skin = female ? new Color(240, 200, 172) : new Color(226, 180, 146);
        Color skinD = skin.darker();
        Color hair = female ? new Color(110, 52, 28) : new Color(38, 28, 24);
        Color top = female ? new Color(34, 150, 160) : new Color(196, 44, 48);
        Color bottom = female ? new Color(76, 80, 132) : new Color(54, 76, 122);
        Color shoe = female ? new Color(240, 240, 244) : new Color(235, 235, 235);
        double breathe = Math.sin(t * 2.4) * 0.8;
        double hx, hy;      // head centre

        if (!female) {
            // back leg, front leg
            limb(g, bottom.darker(), 18, x - 4, y - 80, x - 12, y - 42, x - 16, y - 8);
            g.setColor(OUTLINE); g.fillRoundRect((int) x - 30, (int) y - 10, 26, 11, 8, 8);
            g.setColor(shoe.darker()); g.fillRoundRect((int) x - 29, (int) y - 9, 24, 9, 8, 8);
            limb(g, bottom, 19, x + 2, y - 80, x + 8, y - 42, x + 6, y - 8);
            g.setColor(OUTLINE); g.fillRoundRect((int) x - 8, (int) y - 11, 30, 12, 8, 8);
            g.setColor(shoe); g.fillRoundRect((int) x - 7, (int) y - 10, 28, 10, 8, 8);
            // torso leaning back
            limb(g, top, 38, x - 2, y - 88, x - 16, y - 132 + breathe);
            g.setColor(new Color(0, 0, 0, 40)); g.fillRect((int) x - 18, (int) y - 92, 38, 5);
            // belt
            limb(g, new Color(60, 40, 30), 6, x - 12, y - 84, x + 8, y - 88);
            // neck + head
            limb(g, skin, 9, x - 17, y - 134, x - 20, y - 148);
            hx = x - 22; hy = y - 164 + breathe;
            // arm: hand on hip
            limb(g, top.darker(), 12, x - 16, y - 126, x - 36, y - 104, x - 12, y - 86);
            g.setColor(skin); g.fillOval((int) x - 18, (int) y - 92, 11, 11);
        } else {
            // squatting pose
            limb(g, skin.darker(), 14, x - 4, y - 36, x + 20, y - 40, x + 16, y - 8);
            limb(g, skin, 15, x - 4, y - 34, x + 24, y - 44, x + 20, y - 8);
            g.setColor(OUTLINE); g.fillRoundRect((int) x + 4, (int) y - 11, 30, 12, 8, 8);
            g.setColor(shoe); g.fillRoundRect((int) x + 5, (int) y - 10, 28, 10, 8, 8);
            // skirt
            Path2D.Double skirt = new Path2D.Double();
            skirt.moveTo(x - 20, y - 50); skirt.lineTo(x + 14, y - 50); skirt.lineTo(x + 24, y - 30); skirt.lineTo(x - 28, y - 28); skirt.closePath();
            g.setPaint(new GradientPaint((float) x, (float) (y - 50), bottom.brighter(), (float) x, (float) (y - 28), bottom.darker()));
            g.fill(skirt); g.setColor(OUTLINE); g.setStroke(new BasicStroke(2f)); g.draw(skirt);
            // torso
            limb(g, top, 32, x - 6, y - 52, x - 8, y - 98 + breathe);
            g.setColor(new Color(255, 255, 255, 60)); g.fillRect((int) x - 20, (int) y - 100, 28, 4);
            limb(g, skin, 8, x - 8, y - 100, x - 8, y - 110);
            hx = x - 8; hy = y - 128 + breathe;
            // arm resting on knee
            limb(g, top.darker(), 11, x - 8, y - 94, x + 6, y - 72, x + 22, y - 52);
            g.setColor(skin); g.fillOval((int) x + 17, (int) y - 57, 10, 10);
        }

        // ----- head -----
        double r = 17;
        if (female) {   // long hair behind the head
            limb(g, hair, 20, hx - 6, hy - 6, hx - 20, hy + 12, hx - 22, hy + 38);
        }
        Ellipse2D.Double head = new Ellipse2D.Double(hx - r, hy - r, r * 2, r * 2);
        g.setPaint(new GradientPaint((float) (hx - r), (float) (hy - r), skin.brighter(), (float) (hx + r), (float) (hy + r), skinD));
        g.fill(head);
        g.setColor(hair);
        g.fill(new Arc2D.Double(hx - r - 1, hy - r - 2, r * 2 + 2, r * 2 + 2, 25, 185, Arc2D.CHORD));
        if (female) g.fill(new Ellipse2D.Double(hx - r - 4, hy - 8, 14, 26));
        else g.fill(new Rectangle2D.Double(hx - r, hy - 4, 7, 10));
        g.setColor(OUTLINE); g.setStroke(new BasicStroke(2f)); g.draw(head);
        // ear
        g.setColor(skinD); g.fillOval((int) (hx - 6), (int) (hy - 2), 7, 9);
        // nose
        g.setColor(skin); g.fillOval((int) (hx + r - 3), (int) (hy + 1), 6, 6);
        g.setColor(OUTLINE); g.setStroke(new BasicStroke(1.2f)); g.drawArc((int) (hx + r - 3), (int) (hy + 1), 6, 6, 270, 180);
        // eye + brow + mouth by mood
        double ex = hx + 8, ey = hy - 2;
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (mood == 1) {                         // relieved: closed happy eye
            g.setColor(OUTLINE); g.drawArc((int) ex - 4, (int) ey - 2, 9, 7, 0, 180);
            g.drawArc((int) (hx + 6), (int) (hy + 7), 11, 7, 180, 180);
        } else if (mood == 2) {                  // defeated: x eye, frown
            g.setColor(OUTLINE);
            g.drawLine((int) ex - 3, (int) ey - 3, (int) ex + 3, (int) ey + 3);
            g.drawLine((int) ex - 3, (int) ey + 3, (int) ex + 3, (int) ey - 3);
            g.drawArc((int) (hx + 6), (int) (hy + 9), 11, 7, 0, 180);
        } else {
            g.setColor(Color.WHITE); g.fillOval((int) ex - 4, (int) ey - 4, 9, 8);
            g.setColor(new Color(40, 90, 150)); g.fillOval((int) ex - 1, (int) ey - 3, 5, 6);
            g.setColor(OUTLINE); g.fillOval((int) ex, (int) ey - 2, 3, 4);
            g.drawLine((int) hx + 11, (int) hy + 10, (int) hx + 16, (int) hy + 10);
        }
        g.setColor(OUTLINE); g.drawLine((int) ex - 5, (int) ey - 7, (int) ex + 5, (int) ey - (mood == 2 ? 5 : 8));
        if (female) {
            g.drawLine((int) ex + 4, (int) ey - 3, (int) ex + 7, (int) ey - 5);   // lashes
            if (mood != 2) { g.setColor(new Color(200, 70, 90)); g.fillOval((int) hx + 11, (int) hy + 8, 6, 3); }
        }
    }

    // ================= aim arrow =================

    static void arrow(Graphics2D g, double ox, double oy, double deg, double len) {
        double a = Math.toRadians(deg);
        double dx = Math.cos(a), dy = -Math.sin(a), px = -dy, py = dx;
        double ex = ox + dx * len, ey = oy + dy * len;
        Path2D.Double p = new Path2D.Double();
        p.moveTo(ox + px * 5, oy + py * 5);
        p.lineTo(ex - dx * 20 + px * 5, ey - dy * 20 + py * 5);
        p.lineTo(ex - dx * 20 + px * 14, ey - dy * 20 + py * 14);
        p.lineTo(ex, ey);
        p.lineTo(ex - dx * 20 - px * 14, ey - dy * 20 - py * 14);
        p.lineTo(ex - dx * 20 - px * 5, ey - dy * 20 - py * 5);
        p.lineTo(ox - px * 5, oy - py * 5);
        p.closePath();
        g.setPaint(new GradientPaint((float) ox, (float) oy, new Color(255, 255, 255, 40), (float) ex, (float) ey, new Color(255, 245, 170, 200)));
        g.fill(p);
        g.setColor(new Color(255, 255, 255, 190)); g.setStroke(new BasicStroke(1.6f)); g.draw(p);
    }
}
