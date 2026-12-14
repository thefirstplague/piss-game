import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Static description of one level: where things are and how the stream behaves. */
public class Level {
    public static final int W = 900, H = 600;

    public final int index;
    public boolean bathroom;
    public double figX, figY;            // feet position of the player
    public Rectangle2D.Double target;    // toilet bowl or bush
    public final List<Rectangle2D.Double> solids = new ArrayList<>();
    public double speed;                 // stream launch speed (px/s)
    public double concentration;         // higher = slower, easier aim sway
    public double disposition;           // higher = shakier stream
    public double centerAngle, amp;      // aim sway, degrees
    public int goal;                     // droplets needed in target

    public Level(int index) { this.index = index; }

    public double pressure() { return speed / 240.0; }

    /** True if some aim angle inside the sway range lands in the target. */
    public boolean reachable() {
        for (double ang = centerAngle - amp; ang <= centerAngle + amp; ang += 1) {
            double x = figX + 26, y = figY - 72, a = Math.toRadians(ang);
            double vx = Math.cos(a) * speed, vy = -Math.sin(a) * speed;
            for (double t = 0; t < 5; t += 0.002) {
                vy += 900 * 0.002; x += vx * 0.002; y += vy * 0.002;
                if (target.contains(x, y)) return true;
                boolean hit = x > W || y > H + 20;
                for (Rectangle2D.Double s : solids) if (s.contains(x, y)) hit = true;
                if (hit) break;
            }
        }
        return false;
    }

    public static Level make(int n) {
        for (int salt = 0; ; salt++) {
            Level l = build(n, salt);
            if (l.reachable()) return l;
        }
    }

    private static Level build(int n, int salt) {
        Level l = new Level(n);
        Random r = new Random(n * 7919L + salt);
        switch (n) {
            case 0 -> {
                l.bathroom = true;
                l.figX = 140; l.figY = 500;
                l.solids.add(new Rectangle2D.Double(0, 500, W, 100));
                l.target = new Rectangle2D.Double(700, 430, 70, 70);
                l.speed = 720; l.concentration = 0.7; l.disposition = 5;
                l.centerAngle = 45; l.amp = 30; l.goal = 220;
            }
            case 1 -> {
                l.figX = 120; l.figY = 330;
                l.solids.add(new Rectangle2D.Double(0, 540, W, 60));
                l.solids.add(new Rectangle2D.Double(0, 330, 240, 270));
                l.target = new Rectangle2D.Double(690, 480, 110, 60);
                l.speed = 600; l.concentration = 1.5; l.disposition = 1;
                l.centerAngle = 35; l.amp = 35; l.goal = 260;
            }
            case 2 -> {
                l.figX = 90; l.figY = 540;
                l.solids.add(new Rectangle2D.Double(0, 540, W, 60));
                l.solids.add(new Rectangle2D.Double(520, 330, 220, 270));
                l.target = new Rectangle2D.Double(570, 270, 110, 60);
                l.speed = 760; l.concentration = 1.0; l.disposition = 1;
                l.centerAngle = 55; l.amp = 30; l.goal = 260;
            }
            default -> {
                int gy = 540;
                l.figX = 90; l.figY = gy;
                l.solids.add(new Rectangle2D.Double(0, gy, W, 60));
                double wallH = 110 + r.nextInt(80);
                l.solids.add(new Rectangle2D.Double(380, gy - wallH, 40, wallH));
                double tx = 600 + r.nextInt(190);
                double pillar = r.nextInt(3) == 0 ? 90 + r.nextInt(80) : 0;
                if (pillar > 0) l.solids.add(new Rectangle2D.Double(tx - 20, gy - pillar, 150, pillar));
                l.target = new Rectangle2D.Double(tx, gy - pillar - 60, 110, 60);
                l.speed = 760 + Math.min(n, 6) * 10;
                l.concentration = Math.max(0.5, 1.0 - n * 0.06);
                l.disposition = Math.min(12, 1 + n);
                l.centerAngle = 50; l.amp = 30;
                l.goal = 260 + n * 20;
            }
        }
        return l;
    }
}
