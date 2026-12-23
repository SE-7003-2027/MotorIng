package src.Systems;

import src.Physical.Physical;
import src.World.World;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Handles vertical movement, gravity and jumping for registered bodies.
 *
 * @author fabriziocasillas
 * @version 0.2
 */
public class PlatformerPhysicsSystem implements GameSystem {

    private static class BodyState {
        double velocityY = 0.0;
        double remainderY = 0.0;
        boolean grounded = false;
        boolean jumpRequested = false;
    }

    // Tune these to change the jump (values are per tick).
    private static final double GRAVITY = 0.008;
    private static final double JUMP_VELOCITY = -0.40;
    private static final double MAX_FALL_SPEED = 0.9;

    // IdentityHashMap: safe even if Physical overrides hashCode with x/y.
    private final Map<Physical, BodyState> bodies = new IdentityHashMap<>();

    public PlatformerPhysicsSystem(Physical... physicals) {
        for (Physical p : physicals) {
            register(p);
        }
    }

    public record JumpSettings(double gravity, double jumpVelocity, double maxFallSpeed) {
        public static final JumpSettings DEFAULT = new JumpSettings(0.008, -0.40, 0.9);

        public JumpSettings {
            if (gravity <= 0 || jumpVelocity >= 0 || maxFallSpeed <= 0) {
                throw new IllegalArgumentException("Invalid jump settings");
            }
        }
    }

    public void register(Physical physical) {
        bodies.put(physical, new BodyState());
    }

    /** Called by the Jump action. Ignored for unregistered bodies. */
    public void requestJump(Physical physical) {
        BodyState body = bodies.get(physical);
        if (body != null) {
            body.jumpRequested = true;
        }
    }

    @Override
    public void update(World world) {
        for (Map.Entry<Physical, BodyState> entry : bodies.entrySet()) {
            Physical physical = entry.getKey();
            if (world.getPhysicals().contains(physical)) {
                step(world, physical, entry.getValue());
            }
        }
    }

    private void step(World world, Physical p, BodyState body) {
        refreshGrounded(world, p, body);

        // Jump only when grounded; the request is always consumed.
        if (body.jumpRequested && body.grounded) {
            body.velocityY = JUMP_VELOCITY;
            body.grounded = false;
        }
        body.jumpRequested = false;

        if (!body.grounded) {
            body.velocityY = Math.min(body.velocityY + GRAVITY, MAX_FALL_SPEED);
            body.remainderY += body.velocityY;
        }

        while (body.remainderY <= -1.0) {
            if (!world.move(p, 0, -1)) {
                body.velocityY = 0;
                body.remainderY = 0;
                break;
            }
            body.remainderY += 1.0;
        }

        while (body.remainderY >= 1.0) {
            if (!world.move(p, 0, 1)) {
                body.velocityY = 0;
                body.remainderY = 0;
                body.grounded = true;
                break;
            }
            body.remainderY -= 1.0;
        }

        refreshGrounded(world, p, body);
    }

    private void refreshGrounded(World world, Physical p, BodyState body) {
        if (body.velocityY >= 0) {
            body.grounded = !world.canMove(p, 0, 1);
            if (body.grounded) {
                body.velocityY = 0;
                body.remainderY = 0;
            }
        }
    }
}