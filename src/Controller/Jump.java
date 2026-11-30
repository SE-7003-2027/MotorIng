package src.Controller;

import src.Physical.Physical;
import src.Systems.PlatformerPhysicsSystem;
import src.World.World;

/**
 * Requests a jump from the platformer physics system.
 * The jump only happens if the actor is grounded; the system decides.
 *
 * @author fabriziocasillas
 * @version 0.3
 */
public class Jump extends Action {

    private final PlatformerPhysicsSystem physics;

    public Jump(PlatformerPhysicsSystem physics) {
        this.physics = physics;
    }

    @Override
    public void execute(Physical actor, World world) {
        physics.requestJump(actor);
    }
}