
package src.Systems;

import src.Scenery;
import src.World.World;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Coordinates the execution of the systems that make up a game.
 * @author fabriziocasillas
 * @version 0.1
 */
public class GameLoop {


    private static final int TARGET_FPS = 60;
    private static final long FRAME_DURATION_NANOS =
            TimeUnit.SECONDS.toNanos(1) / TARGET_FPS;

    private final World world;
    private final Scenery scenery;
    private final List<GameSystem> systems;

    public GameLoop(World world, Scenery scenery) {
        this.world = world;
        this.scenery = scenery;
        this.systems = new ArrayList<>();
    }

    /**
     * Registers a system to be executed on each game tick.
     */
    public void addSystem(GameSystem system) {
        systems.add(system);
    }

    /**
     * Executes one game tick and refreshes the scenery.
     */
    public void update() {
        for (GameSystem system : systems) {
            system.update(world);
        }

        scenery.show();
    }

    /**
     * Runs the game loop on the current thread at up to TARGET_FPS updates
     * per second, until that thread is interrupted.
     */
    public void start() {
        // Moment when the next frame is due, based on the monotonic clock
        long nextFrameTime = System.nanoTime();

        while (!Thread.currentThread().isInterrupted()) {
            update();

            // Schedule from the previous deadline to avoid accumulating drift
            nextFrameTime += FRAME_DURATION_NANOS;

            // Time left after update(); negative if the frame took too long
            long remaining = nextFrameTime - System.nanoTime();

            if (remaining > 0) {
                try {
                    // Sleep only for the unused part of the frame
                    TimeUnit.NANOSECONDS.sleep(remaining);
                } catch (InterruptedException e) {
                    // sleep() clears the interrupt flag, so restore it to exit the loop
                    Thread.currentThread().interrupt();
                }
            } else {
                // Running late: reset the schedule instead of rushing to catch up
                nextFrameTime = System.nanoTime();
            }
        }
    }

}
