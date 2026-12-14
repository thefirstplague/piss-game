import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** One level: layout, target, hazards and difficulty numbers. */
public class Level {
    public static final int W = 900, H = 600, COUNT = 12;
    public static final double GRAVITY = 900;

    public enum Theme { BATHROOM, FOREST, DESERT, CITY }
    public enum Kind { TOILET, BUSH, CACTUS, HYDRANT }

    public final int index;
    public Theme theme;
    public Kind kind;
    public double figX, figY;                 // feet of the player
    public Rectangle2D.Double base, target;   // target rest position / current position
    public double moveAmpX, moveAmpY, moveSpeed;
    public final List<Rectangle2D.Double> solids = new ArrayList<>();
    public double speed;                      // stream launch speed (px/s)
    public double concentration;              // higher = steadier aim
    public double disposition;                // higher = shakier stream
    public double wind;                       // horizontal accel on droplets (px/s^2)
    public int goal;                          // droplets needed in the target
    public double bladder;                    // droplets you can make
    public double drain;                      // patience lost per second
    public double spill;                      // patience lost per missed droplet

    private Level(int index) { this.index = index; }

    public double pressure() { return speed / 240.0; }

    public static double originX(boolean female) { return female ? 26 : 30; }
    public static double originY(boolean female) { return female ? 40 : 80; }

    public String name() {
        return switch (theme) {
            case BATHROOM -> "Bathroom";
            case FOREST -> "Night Forest";
            case DESERT -> "Desert";
            case CITY -> "City Alley";
        };
    }

    public void update(double t) {
        target.x = base.x + moveAmpX * Math.sin(t * moveSpeed);
        target.y = base.y + moveAmpY * Math.sin(t * moveSpeed * 1.3);
    }

    // ---------- generation ----------

    public static Level make(int n) {
        Level fallback = null;
        for (int salt = 0; salt < 3000; salt++) {
            Level l = build(n, salt);
            fallback = l;
            int need = salt < 200 ? 5 : salt < 600 ? 3 : 1;
            if (minWindow(l) >= need) return l;
        }
        return fallback;
    }

    /** Fewest working aim angles over both characters and the target's whole motion range. */
    private static int minWindow(Level l) {
        int min = Integer.MAX_VALUE;
        for (boolean female : new boolean[]{false, true})
            for (int ix = -1; ix <= 1; ix++)
                for (int iy = -1; iy <= 1; iy++)
                    min = Math.min(min, hitAngles(l, female, ix * l.moveAmpX, iy * l.moveAmpY));
        return min;
    }

    private static int hitAngles(Level l, boolean female, double dx, double dy) {
        Rectangle2D.Double t = new Rectangle2D.Double(l.base.x + dx, l.base.y + dy, l.base.width, l.base.height);
        int count = 0;
        for (double ang = 0; ang <= 90; ang += 1) {
            double x = l.figX + originX(female), y = l.figY - originY(female), a = Math.toRadians(ang);
            double vx = Math.cos(a) * l.speed, vy = -Math.sin(a) * l.speed;
            for (double s = 0; s < 6; s += 0.004) {
                vx += l.wind * 0.004; vy += GRAVITY * 0.004;
                x += vx * 0.004; y += vy * 0.004;
                if (t.contains(x, y)) { count++; break; }
                boolean stop = x > W || y > H + 20;
                for (Rectangle2D.Double r : l.solids) if (r.contains(x, y)) stop = true;
                if (stop) break;
            }
        }
        return count;
    }

    private static Level build(int n, int salt) {
        Level l = new Level(n);
        Random r = new Random(n * 7919L + salt * 31L);
        l.theme = n == 0 ? Theme.BATHROOM : n <= 4 ? Theme.FOREST : n <= 8 ? Theme.DESERT : Theme.CITY;
        l.kind = switch (l.theme) {
            case BATHROOM -> Kind.TOILET;
            case FOREST -> Kind.BUSH;
            case DESERT -> Kind.CACTUS;
            case CITY -> Kind.HYDRANT;
        };
        double gy = l.theme == Theme.BATHROOM ? 500 : 540;
        l.solids.add(new Rectangle2D.Double(0, gy, W, H - gy));

        double w = Math.max(54, 116 - n * 5);
        double bw, bh;
        switch (l.kind) {
            case TOILET -> { bw = w * 0.95; bh = w * 0.95; }
            case BUSH -> { bw = w * 1.15; bh = w * 0.65; }
            case CACTUS -> { bw = w * 0.6; bh = w * 1.15; }
            default -> { bw = w * 0.62; bh = w * 0.85; }
        }

        l.moveAmpX = n >= 4 ? Math.min(110, 28 + (n - 4) * 10) : 0;
        l.moveAmpY = n >= 8 ? 14 + (n - 8) * 5 : 0;
        l.moveSpeed = 0.8 + n * 0.12;

        int layout = n == 0 ? 0 : (n + r.nextInt(2)) % 3;   // 0 flat, 1 cliff start, 2 plateau target
        double lo = 520 + l.moveAmpX, hi = 860 - bw - l.moveAmpX;
        double tx = n == 0 ? 700 : lo + r.nextDouble() * Math.max(0, hi - lo);
        double top = gy;
        l.figX = 100; l.figY = gy;

        if (layout == 1) {
            double h = 110 + r.nextInt(90);
            l.solids.add(new Rectangle2D.Double(0, gy - h, 250, h));
            l.figX = 120; l.figY = gy - h;
        } else if (layout == 2) {
            double h = 60 + r.nextInt(80);
            l.solids.add(new Rectangle2D.Double(tx - l.moveAmpX - 40, gy - h, bw + 2 * l.moveAmpX + 80, h));
            top = gy - h;
        }
        if (n >= 3) {
            double wh = Math.min(230, 90 + r.nextInt(80) + n * 4);
            l.solids.add(new Rectangle2D.Double(350 + r.nextInt(70), gy - wh, 36, wh));
        }

        l.base = new Rectangle2D.Double(tx, top - bh - l.moveAmpY, bw, bh);
        l.target = new Rectangle2D.Double(tx, l.base.y, bw, bh);

        l.speed = n == 0 ? 720 : 600 + r.nextInt(240) + n * 8;
        l.concentration = Math.max(0.4, 1.25 - n * 0.075);
        l.disposition = 1 + n * 0.5;
        l.wind = n >= 6 ? (r.nextBoolean() ? 1 : -1) * (35 + (n - 6) * 22) : 0;
        l.goal = 200 + 22 * n;
        l.bladder = l.goal * (2.4 - 0.06 * n);
        l.drain = Math.min(9, 3.5 + 0.5 * n);
        l.spill = 0.08 + 0.01 * n;
        return l;
    }
}
