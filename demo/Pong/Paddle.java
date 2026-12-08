package demo.Pong;

import src.Physical.Physical;
import src.World.World;

import java.util.ArrayList;
import java.util.List;

/**
 * A vertical paddle made of several stacked cells that move together.
 * The paddle itself is the top segment (the one a controller drives).
 */
public class Paddle extends Physical {

    private static final long MOVE_INTERVAL = 30; // ms between moves

    private final List<Physical> segments = new ArrayList<>(); // index 0 = top (this)
    private long lastMove = 0;

    public Paddle(int x, int y, char symbol, int height) {
        super(x, y, symbol);
        segments.add(this);
        for (int i = 1; i < height; i++) {
            segments.add(new Physical(x, y + i, symbol));
        }
    }

    /** All cells of the paddle; every one must be added to the world. */
    public List<Physical> getSegments() {
        return segments;
    }

    public boolean occupies(int x, int y) {
        for (Physical s : segments) {
            if (s.getX() == x && s.getY() == y) return true;
        }
        return false;
    }

    /** Moves the whole paddle one cell vertically, if the leading cell is free. */
    public void move(World world, int dy) {
        long now = System.currentTimeMillis();
        if (now - lastMove < MOVE_INTERVAL) return;

        Physical leading = dy < 0 ? segments.get(0) : segments.get(segments.size() - 1);
        if (!world.canMove(leading, 0, dy)) return;
        lastMove = now;

        // Move the leading cell first so cells never collide with each other.
        if (dy < 0) {
            for (int i = 0; i < segments.size(); i++) world.move(segments.get(i), 0, dy);
        } else {
            for (int i = segments.size() - 1; i >= 0; i--) world.move(segments.get(i), 0, dy);
        }
    }
}