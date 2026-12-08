package demo.Pong;

import src.Controller.Action;
import src.Physical.Physical;
import src.World.World;

public class PaddleMove extends Action {
    private final int dy;

    public PaddleMove(int dy) { this.dy = dy; }

    @Override
    public void execute(Physical actor, World world) {
        if (actor instanceof Paddle paddle) {
            paddle.move(world, dy);
        }
    }
}