
package src.Actions;

import src.Controller.Action;
import src.Physical.Physical;
import src.Systems.PlatformerPhysicsSystem;
import src.World.World;

/**
 * Action that requests a jump for a Physical object through the
 * PlatformerPhysicsSystem.
 *
 * The actual jump is handled by the physics system and only occurs
 * if the actor meets the required conditions, such as being grounded.
 *
 * @author fabriziocasillas
 * @version 0.31
 */
public class Jump extends Action {

    /**
     * Physics system responsible for handling jump requests.
     */
    private final PlatformerPhysicsSystem physics;

    /**
     * Creates a Jump action using the specified platformer physics system.
     *
     * @param physics the physics system that processes jump requests
     */
    public Jump(PlatformerPhysicsSystem physics) {
        this.physics = physics;
    }

    /**
     * Requests a jump for the specified actor.
     *
     * @param actor the Physical object attempting to jump
     * @param world the World in which the action is executed
     */
    @Override
    public void execute(Physical actor, World world) {
        physics.requestJump(actor);
    }
}
