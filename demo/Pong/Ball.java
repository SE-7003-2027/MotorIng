package demo.Pong;

import src.Physical.Physical;

public class Ball extends Physical {
    private final int startX, startY;
    private int vx, vy;

    public Ball(int x, int y, char symbol, int vx, int vy) {
        super(x, y, symbol);
        this.startX = x;
        this.startY = y;
        this.vx = vx;
        this.vy = vy;
    }

    public int getVx() { return vx; }
    public int getVy() { return vy; }
    public void setVy(int vy) { this.vy = vy; }
    public void flipX() { vx = -vx; }
    public void flipY() { vy = -vy; }
    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
}