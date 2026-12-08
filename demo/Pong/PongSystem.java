package demo.Pong;

import src.Draw;
import src.Systems.GameSystem;
import src.World.World;

import java.util.Random;

public class PongSystem implements GameSystem {

    private static final long BALL_INTERVAL = 100; // ms per ball step
    private static final int WIN_SCORE = 5;

    private final Ball ball;
    private final Paddle player1;
    private final Paddle player2;
    private final Draw draw;
    private final Random random = new Random();

    private long lastBallMove = 0;
    private int score1 = 0;
    private int score2 = 0;
    private boolean finished = false;

    public PongSystem(Ball ball, Paddle player1, Paddle player2, Draw draw) {
        this.ball = ball;
        this.player1 = player1;
        this.player2 = player2;
        this.draw = draw;
    }

    @Override
    public void update(World world) {
        System.out.println("ball=(" + ball.getX() + "," + ball.getY() + ")"
                + " canRight=" + world.canMove(ball, 1, 0)
                + " canLeft=" + world.canMove(ball, -1, 0)
                + " canDown=" + world.canMove(ball, 0, 1)
                + " canUp=" + world.canMove(ball, 0, -1));
        if (finished) return;

        long now = System.currentTimeMillis();
        if (now - lastBallMove < BALL_INTERVAL) return;
        lastBallMove = now;

        // Vertical: a blocked move means top/bottom wall, so bounce.
        if (!world.move(ball, 0, ball.getVy())) {
            ball.flipY();
            world.move(ball, 0, ball.getVy());
        }

        // Horizontal: paddle ahead means bounce; wall ahead means a point.
        int vx = ball.getVx();
        int nextX = ball.getX() + vx;
        int y = ball.getY();

        if (player1.occupies(nextX, y) || player2.occupies(nextX, y)) {
            ball.flipX();
        } else if (!world.move(ball, vx, 0)) {
            if (vx < 0) score(2, world); else score(1, world);
        }
    }

    private void score(int player, World world) {
        if (player == 1) score1++; else score2++;
        System.out.println("Player 1: " + score1 + "  |  Player 2: " + score2);

        if (score1 >= WIN_SCORE || score2 >= WIN_SCORE) {
            finished = true;
            draw.showMessage("¡Gana el jugador " + player + "!");
            return;
        }

        // Back to the center; keep the direction (towards the player who conceded).
        world.move(ball, ball.getStartX() - ball.getX(), ball.getStartY() - ball.getY());
        ball.setVy(random.nextBoolean() ? 1 : -1);
    }
}